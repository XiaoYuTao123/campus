package com.compus.compusplatform.module10_qa.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.compus.compusplatform.ai.qa.LLMClient;
import com.compus.compusplatform.ai.qa.SemanticParser;
import com.compus.compusplatform.common.PageResult;
import com.compus.compusplatform.module10_qa.dao.AnswerDAO;
import com.compus.compusplatform.module10_qa.dao.KnowledgeBaseDAO;
import com.compus.compusplatform.module10_qa.dao.QuestionDAO;
import com.compus.compusplatform.module10_qa.entity.KnowledgeBase;
import com.compus.compusplatform.module10_qa.entity.QaAnswer;
import com.compus.compusplatform.module10_qa.entity.QaQuestion;
import com.compus.compusplatform.module10_qa.service.QAService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class QAServiceImpl implements QAService {
    private final QuestionDAO questionDAO;
    private final AnswerDAO answerDAO;
    private final KnowledgeBaseDAO kbDAO;
    private final SemanticParser semanticParser;
    private final LLMClient llmClient;

    public QAServiceImpl(QuestionDAO q, AnswerDAO a, KnowledgeBaseDAO k, SemanticParser sp, LLMClient llm) {
        this.questionDAO = q;
        this.answerDAO = a;
        this.kbDAO = k;
        this.semanticParser = sp;
        this.llmClient = llm;
    }

    public QaAnswer ask(Long userId, String question) {
        // 1. 保存问题
        QaQuestion q = new QaQuestion();
        q.setUserId(userId);
        q.setContent(question);
        q.setIntent(semanticParser.detectIntent(question));
        q.setEntities(String.join(",", semanticParser.extractKeywords(question)));
        q.setStatus("pending");
        q.setCreateTime(LocalDateTime.now());
        questionDAO.insert(q);

        // 2. 多关键词检索知识库
        List<String> keywords = semanticParser.extractKeywords(question);
        List<KnowledgeBase> kbs;
        if (!keywords.isEmpty()) {
            var qw = new LambdaQueryWrapper<KnowledgeBase>();
            qw.and(w -> {
                for (int i = 0; i < keywords.size(); i++) {
                    String kw = keywords.get(i);
                    if (i == 0) w.like(KnowledgeBase::getKeywords, kw).or().like(KnowledgeBase::getTitle, kw);
                    else w.or().like(KnowledgeBase::getKeywords, kw).or().like(KnowledgeBase::getTitle, kw);
                }
            });
            qw.orderByDesc(KnowledgeBase::getPriority).last("LIMIT 3");
            kbs = kbDAO.selectList(qw);
        } else {
            kbs = List.of();
        }

        // 3. 生成回答
        String answer;
        String source;
        double confidence;
        if (!kbs.isEmpty()) {
            KnowledgeBase best = kbs.get(0);
            StringBuilder sb = new StringBuilder(best.getContent());
            if (kbs.size() > 1) {
                sb.append("\n\n相关条目：");
                for (int i = 1; i < kbs.size(); i++) sb.append("\n- ").append(kbs.get(i).getTitle());
            }
            sb.append("\n\n（来源：知识库「").append(best.getTitle()).append("」）");
            answer = sb.toString();
            source = "kb";
            confidence = 0.9;
            best.setViewCount((best.getViewCount() == null ? 0 : best.getViewCount()) + 1);
            kbDAO.updateById(best);
        } else {
            // LLM：注入全部知识库作为上下文
            List<KnowledgeBase> allKb = kbDAO.selectList(null);
            StringBuilder ctx = new StringBuilder();
            for (KnowledgeBase kb : allKb)
                ctx.append("【").append(kb.getTitle()).append("】").append(kb.getContent()).append("\n");
            String kbContext = ctx.length() > 0 ? ctx.toString() : "暂无相关知识库条目";
            answer = llmClient.ask(question, kbContext);
            source = "llm";
            confidence = 0.7;
        }

        // 4. 保存回答
        QaAnswer a = new QaAnswer();
        a.setQuestionId(q.getId());
        a.setContent(answer);
        a.setSource(source);
        a.setConfidence(confidence);
        a.setStatus("published");
        a.setCreateTime(LocalDateTime.now());
        if (!kbs.isEmpty()) a.setKbEntryId(kbs.get(0).getId());
        answerDAO.insert(a);
        q.setStatus("answered");
        questionDAO.updateById(q);

        a.setQuestion(question);
        return a;
    }

    public PageResult<QaAnswer> getHistory(Long userId, int page) {
        var qIds = questionDAO.selectList(new LambdaQueryWrapper<QaQuestion>()
                .eq(QaQuestion::getUserId, userId).orderByDesc(QaQuestion::getCreateTime));
        List<QaAnswer> all = new ArrayList<>();
        for (QaQuestion q : qIds) {
            var answers = answerDAO.selectList(new LambdaQueryWrapper<QaAnswer>()
                    .eq(QaAnswer::getQuestionId, q.getId()).orderByDesc(QaAnswer::getCreateTime));
            for (QaAnswer a : answers) {
                a.setQuestion(q.getContent());
                all.add(a);
            }
        }
        int total = all.size();
        int start = (page - 1) * 10, end = Math.min(start + 10, total);
        List<QaAnswer> pageList = start < total ? all.subList(start, end) : List.of();
        return new PageResult<>((long) total, page, 10, pageList);
    }

    public PageResult<KnowledgeBase> listKB(int page, String keyword) {
        var qw = new LambdaQueryWrapper<KnowledgeBase>();
        if (keyword != null && !keyword.isEmpty()) qw.like(KnowledgeBase::getTitle, keyword);
        var p = kbDAO.selectPage(new Page<>(page, 10), qw.orderByDesc(KnowledgeBase::getPriority));
        return new PageResult<>(p.getTotal(), page, 10, p.getRecords());
    }

    public KnowledgeBase addKB(KnowledgeBase kb) {
        kb.setCreateTime(LocalDateTime.now());
        if (kb.getViewCount() == null) kb.setViewCount(0);
        kbDAO.insert(kb);
        return kb;
    }

    public void updateKB(Long id, KnowledgeBase updated) {
        KnowledgeBase kb = kbDAO.selectById(id);
        if (kb == null) throw new RuntimeException("知识库条目不存在");
        if (updated.getTitle() != null) kb.setTitle(updated.getTitle());
        if (updated.getContent() != null) kb.setContent(updated.getContent());
        if (updated.getCategory() != null) kb.setCategory(updated.getCategory());
        if (updated.getKeywords() != null) kb.setKeywords(updated.getKeywords());
        if (updated.getPriority() != null) kb.setPriority(updated.getPriority());
        kbDAO.updateById(kb);
    }

    public void deleteKB(Long id) {
        kbDAO.deleteById(id);
    }

    public void clearHistory(Long userId) {
        var questions = questionDAO.selectList(new LambdaQueryWrapper<QaQuestion>()
                .eq(QaQuestion::getUserId, userId));
        for (QaQuestion q : questions) {
            answerDAO.delete(new LambdaQueryWrapper<QaAnswer>().eq(QaAnswer::getQuestionId, q.getId()));
        }
        questionDAO.delete(new LambdaQueryWrapper<QaQuestion>().eq(QaQuestion::getUserId, userId));
    }

    public void rateAnswer(Long answerId, Integer rating) {
        QaAnswer a = answerDAO.selectById(answerId);
        if (a == null) throw new RuntimeException("回答不存在");
        a.setRating(rating);
        answerDAO.updateById(a);
    }
}

