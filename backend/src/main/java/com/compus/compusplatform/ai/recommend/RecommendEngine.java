package com.compus.compusplatform.ai.recommend;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.compus.compusplatform.module2_food.dao.MenuDAO;
import com.compus.compusplatform.module2_food.dao.UserPreferenceDAO;
import com.compus.compusplatform.module2_food.entity.MenuItem;
import com.compus.compusplatform.module2_food.entity.UserPreference;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class RecommendEngine {

    private final MenuDAO menuDAO;
    private final UserPreferenceDAO prefDAO;

    public RecommendEngine(MenuDAO menuDAO, UserPreferenceDAO prefDAO) {
        this.menuDAO = menuDAO; this.prefDAO = prefDAO;
    }

    public List<MenuItem> recommend(Long userId, int topK) {
        List<UserPreference> allPrefs = prefDAO.selectList(null);
        Map<Long, Map<Long, Double>> matrix = new HashMap<>();
        for (UserPreference p : allPrefs) {
            matrix.computeIfAbsent(p.getUserId(), k -> new HashMap<>()).put(p.getMenuItemId(), p.getRating());
        }
        Map<Long, Double> userRatings = matrix.getOrDefault(userId, new HashMap<>());
        // Calc cosine similarity
        Map<Long, Double> similarities = new HashMap<>();
        for (Map.Entry<Long, Map<Long, Double>> entry : matrix.entrySet()) {
            if (entry.getKey().equals(userId)) continue;
            double sim = SimilarityCalculator.cosine(userRatings, entry.getValue());
            if (sim > 0) similarities.put(entry.getKey(), sim);
        }
        // Top-K neighbors
        List<Long> neighbors = similarities.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(topK).map(Map.Entry::getKey).toList();
        // Aggregate neighbor high-rated items (exclude already rated)
        Set<Long> alreadyRated = userRatings.keySet();
        Map<Long, Double> scores = new HashMap<>();
        for (Long neighbor : neighbors) {
            for (Map.Entry<Long, Double> e : matrix.get(neighbor).entrySet()) {
                if (!alreadyRated.contains(e.getKey()) && e.getValue() >= 3.0) {
                    scores.merge(e.getKey(), e.getValue(), Double::sum);
                }
            }
        }
        List<Long> recommendedIds = scores.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(10).map(Map.Entry::getKey).toList();
        if (recommendedIds.isEmpty()) {
            return menuDAO.selectList(new LambdaQueryWrapper<MenuItem>()
                    .eq(MenuItem::getStatus, 1).orderByDesc(MenuItem::getSalesCount).last("LIMIT 10"));
        }
        return menuDAO.selectBatchIds(recommendedIds);
    }
}

