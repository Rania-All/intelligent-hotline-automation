package com.example.boafaqchatbot.service;

import com.example.boafaqchatbot.faq.FaqItem;
import com.example.boafaqchatbot.faq.FaqStore;
import com.example.boafaqchatbot.util.TextNorm;
import org.apache.commons.text.similarity.JaroWinklerSimilarity;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class FaqService {

    private final FaqStore store;
    private final JaroWinklerSimilarity similarity = new JaroWinklerSimilarity();

    public FaqService(FaqStore store) {
        this.store = store;
    }

    public Map<String, Object> findBestAnswer(String question) {

        String norm = TextNorm.norm(question);
        double bestScore = 0;
        String bestAnswer = "Je n'ai pas trouvé de réponse. Pouvez-vous reformuler ?";

        for (FaqItem item : store.all()) {
            double score = similarity.apply(norm, item.normQuestion());

            if (score > bestScore) {
                bestScore = score;
                bestAnswer = item.answer();
            }
        }

        Map<String, Object> res = new HashMap<>();
        res.put("answer", bestAnswer);
        res.put("confidence", Math.round(bestScore * 1000.0) / 1000.0);

        return res;
    }
}