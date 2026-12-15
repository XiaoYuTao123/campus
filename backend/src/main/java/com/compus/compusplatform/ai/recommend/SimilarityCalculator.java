package com.compus.compusplatform.ai.recommend;

import java.util.Map;

public class SimilarityCalculator {
    public static double cosine(Map<Long, Double> r1, Map<Long, Double> r2) {
        double dot = 0, norm1 = 0, norm2 = 0;
        for (Map.Entry<Long, Double> e : r1.entrySet()) {
            Double v2 = r2.get(e.getKey());
            if (v2 != null) dot += e.getValue() * v2;
            norm1 += e.getValue() * e.getValue();
        }
        for (double v : r2.values()) norm2 += v * v;
        if (norm1 == 0 || norm2 == 0) return 0;
        return dot / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }
}

