package com.compus.compusplatform.module10_qa.service;

import com.compus.compusplatform.common.PageResult;
import com.compus.compusplatform.module10_qa.entity.KnowledgeBase;
import com.compus.compusplatform.module10_qa.entity.QaAnswer;

public interface QAService {
    QaAnswer ask(Long uid, String question);

    PageResult<KnowledgeBase> listKB(int p, String k);

    KnowledgeBase addKB(KnowledgeBase kb);

    void updateKB(Long id, KnowledgeBase kb);

    void deleteKB(Long id);

    PageResult<QaAnswer> getHistory(Long uid, int p);

    void rateAnswer(Long id, Integer rating);

    void clearHistory(Long uid);
}
