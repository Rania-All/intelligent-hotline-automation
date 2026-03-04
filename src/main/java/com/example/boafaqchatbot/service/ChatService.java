package com.example.boafaqchatbot.service;

import com.example.boafaqchatbot.faq.FaqItem;
import com.example.boafaqchatbot.faq.FaqStore;
import com.example.boafaqchatbot.history.ChatHistoryService;
import com.example.boafaqchatbot.nlp.Intent;
import com.example.boafaqchatbot.nlp.NlpService;
import com.example.boafaqchatbot.util.TextNorm;
import org.apache.commons.text.similarity.JaroWinklerSimilarity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatService {

    private final FaqStore store;
    private final NlpService nlp;
    private final ChatHistoryService history;
    private final JaroWinklerSimilarity similarity = new JaroWinklerSimilarity();

    public ChatService(FaqStore store, NlpService nlp, ChatHistoryService history) {
        this.store = store;
        this.nlp = nlp;
        this.history = history;
    }

    public ChatResponse reply(String message) {

        // 1️⃣ Vérifier FAQ en premier
        ChatResponse faqResponse = similarityEngine(message);

        if (faqResponse.confidence() >= 0.75) { // seuil configurable
            history.save(message, faqResponse.answer(), faqResponse.confidence());
            return faqResponse;
        }

        // 2️⃣ Sinon détecter intent NLP
        Intent intent = nlp.detectIntent(message);

        ChatResponse response = switch (intent) {
            case CONSULTER_SOLDE -> quick("Vous pouvez consulter votre solde via BOA Mobile, le portail web ou en agence.");
            case OUVERTURE_COMPTE -> quick("Pour ouvrir un compte, munissez-vous de votre CIN et justificatif de domicile.");
            case VIREMENT -> quick("Les virements peuvent être effectués via l'application BOA Mobile ou en agence.");
            case BLOQUER_CARTE -> quick("Appelez immédiatement le centre client BOA pour bloquer votre carte.");
            case CARTE_BANCAIRE -> quick("Les cartes bancaires BOA sont disponibles sous 5 jours ouvrables.");
            case FRAIS -> quick("Les frais varient selon le type de compte. Consultez la brochure tarifaire BOA.");
            default -> new ChatResponse(
                    "Je n'ai pas compris votre demande. Pouvez-vous reformuler ?",
                    0, null, List.of()
            );
        };

        history.save(message, response.answer(), response.confidence());
        return response;
    }

    /** 🔍 Moteur de similarité FAQ */
    private ChatResponse similarityEngine(String message) {
        String normalized = TextNorm.norm(message);
        double bestScore = 0;
        FaqItem best = null;

        for (FaqItem f : store.all()) {
            double score = similarity.apply(normalized, f.normQuestion());
            if (score > bestScore) {
                bestScore = score;
                best = f;
            }
        }

        if (best == null || bestScore < 0.75) {
            return new ChatResponse(
                    "Je n'ai pas compris votre demande. Pouvez-vous reformuler ?",
                    bestScore, null, List.of()
            );
        }

        return new ChatResponse(
                best.answer(), bestScore, best.question(), List.of()
        );
    }

    /** ⚡ Réponse rapide pour intents NLP */
    private ChatResponse quick(String text) {
        return new ChatResponse(text, 0.99, "NLP INTENT", List.of());
    }

    /** 🔹 Modèle de réponse */
    public record ChatResponse(
            String answer,
            double confidence,
            String matchedQuestion,
            List<String> suggestions
    ) {}
}