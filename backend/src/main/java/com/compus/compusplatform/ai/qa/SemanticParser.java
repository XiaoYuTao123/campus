package com.compus.compusplatform.ai.qa;


import org.springframework.stereotype.Component;
import java.util.Arrays;
import java.util.List;

@Component
public class SemanticParser {
    public List<String> extractKeywords(String question) {
        String cleaned = question.replaceAll("[^\\u4e00-\\u9fa5a-zA-Z0-9]", " ");
        return Arrays.stream(cleaned.split("\\s+"))
                .filter(w -> w.length() >= 2).distinct().limit(5).toList();
    }
    public String detectIntent(String question) {
        if (question.contains("选课") || question.contains("课程")) return "course_query";
        if (question.contains("宿舍") || question.contains("寝室")) return "dormitory_query";
        if (question.contains("缴费") || question.contains("费用")) return "payment_query";
        if (question.contains("图书馆") || question.contains("借书")) return "library_query";
        return "general_query";
    }
}

