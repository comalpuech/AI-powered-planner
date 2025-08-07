package com.example.pomodoro.util;

import com.example.pomodoro.ai.ollamaQuery;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;

/**
 * Manages motivational quotes for the Pomodoro timer-view
 * Generates quotes once and cycles through them to improve performance.
 */
public class QuoteManager {

    private static QuoteManager instance;
    private List<String> motivationalQuotes;
    private List<String> welcomeQuotes;
    private int currentMotivationalIndex = 0;
    private int currentWelcomeIndex = 0;
    private final Random random = new Random();
    private boolean quotesLoaded = false;

    // Fallback quotes in case AI generation fails
    private final String[] fallbackMotivationalQuotes = {
            "Success is built one step at a time.",
            "Stay focused on your goals, not your fears.",
            "Every expert was once a beginner.",
            "Progress, not perfection.",
            "Consistency beats intensity.",
            "Your future self will thank you for starting today.",
            "Small steps lead to big changes.",
            "Focus on the process, not just the outcome.",
            "Discipline is choosing between what you want now and what you want most.",
            "The best time to plant a tree was 20 years ago. The second best time is now."
    };

    private final String[] fallbackWelcomeQuotes = {
            "Welcome! Every journey begins with a single step.",
            "Ready to boost your productivity?",
            "Time to focus and achieve your goals!",
            "Let's make today productive!",
            "Welcome to your focused study session.",
            "Great things happen when you stay focused.",
            "Your productivity journey starts here.",
            "Ready to turn your time into achievements?",
            "Welcome! Let's make every minute count.",
            "Time blocking leads to success blocking."
    };

    private QuoteManager() {
        motivationalQuotes = new ArrayList<>();
        welcomeQuotes = new ArrayList<>();
    }

    public static QuoteManager getInstance() {
        if (instance == null) {
            instance = new QuoteManager();
        }
        return instance;
    }

    /**
     * Generates quotes asynchronously when user logs in
     * This happens in the background to avoid blocking the UI
     */
    public void generateQuotesAsync() {
        if (quotesLoaded) {
            return; // Already loaded
        }

        CompletableFuture.runAsync(() -> {
            try {
                generateMotivationalQuotes();
                generateWelcomeQuotes();
                quotesLoaded = true;

            } catch (Exception e) {
                System.err.println("Error generating quotes: " + e.getMessage());
                loadFallbackQuotes();
            }
        });
    }

    /**
     * Generates motivational quotes using AI
     */
    private void generateMotivationalQuotes() {
        String[] prompts = {
                "Give me a strong motivational quote about perseverance and achieving success.",
                "Give me a motivational quote about the importance of consistency and daily effort.",
                "Give me a short quote about believing in yourself during hard times.",
                "Give me an inspiring quote about transforming challenges into opportunities.",
                "Give me a quote about resilience and staying strong even when it's difficult.",
                "Give me a motivational quote for students striving for excellence in their studies.",
                "Give me a short quote encouraging focus and dedication towards goals.",
                "Give me a quote about the value of patience and long-term growth.",
                "Give me a powerful quote about time management and making every moment count.",
                "Give me a quote that motivates to never give up despite failures or obstacles.",
                "Give me a quote about the power of small consistent actions.",
                "Give me a motivational quote about turning dreams into reality through action.",
                "Give me a quote about the importance of discipline in achieving success.",
                "Give me an inspiring quote about learning from mistakes and growing stronger.",
                "Give me a quote about the satisfaction of hard work paying off."
        };

        for (String prompt : prompts) {
            try {
                String quote = ollamaQuery.query(prompt + ", give the quote straight");
                if (quote != null && !quote.trim().isEmpty()) {
                    motivationalQuotes.add(quote.trim());
                }

                // Small delay to avoid overwhelming the API
                Thread.sleep(100);

            } catch (Exception e) {
                System.err.println("Error generating motivational quote: " + e.getMessage());
            }
        }

        // If we can't generate enough quotes, add some fallbacks
        if (motivationalQuotes.size() < 5) {
            for (String fallback : fallbackMotivationalQuotes) {
                if (!motivationalQuotes.contains(fallback)) {
                    motivationalQuotes.add(fallback);
                }
            }
        }
    }

    /**
     * Generates welcome quotes using AI
     */
    private void generateWelcomeQuotes() {
        String[] prompts = {
                "Give me a short welcoming quote about starting your studying journey and staying committed.",
                "Give me a friendly welcome message for someone beginning a focus session.",
                "Give me an encouraging quote about beginning a productive work session.",
                "Give me a welcoming quote about the power of focused time.",
                "Give me a short quote welcoming someone to their study time.",
                "Give me an uplifting welcome message for starting a learning session.",
                "Give me a motivating quote about beginning focused work.",
                "Give me a friendly quote about starting a productive day."
        };

        for (String prompt : prompts) {
            try {
                String quote = ollamaQuery.query(prompt + ", give the quote straight");
                if (quote != null && !quote.trim().isEmpty()) {
                    welcomeQuotes.add(quote.trim());
                }

                // Small delay to avoid overwhelming the API
                Thread.sleep(100);

            } catch (Exception e) {
                System.err.println("Error generating welcome quote: " + e.getMessage());
            }
        }

        // If we can't generate enough quotes, add some fallbacks
        if (welcomeQuotes.size() < 5) {
            for (String fallback : fallbackWelcomeQuotes) {
                if (!welcomeQuotes.contains(fallback)) {
                    welcomeQuotes.add(fallback);
                }
            }
        }
    }

    /**
     * Loads fallback quotes if AI generation fails
     */
    private void loadFallbackQuotes() {
        motivationalQuotes.clear();
        welcomeQuotes.clear();

        for (String quote : fallbackMotivationalQuotes) {
            motivationalQuotes.add(quote);
        }

        for (String quote : fallbackWelcomeQuotes) {
            welcomeQuotes.add(quote);
        }

        quotesLoaded = true;
    }

    /**
     * Gets the next motivational quote (cycles through the list)
     */
    public String getNextMotivationalQuote() {
        if (motivationalQuotes.isEmpty()) {
            // Return a fallback if quotes aren't loaded yet
            return fallbackMotivationalQuotes[random.nextInt(fallbackMotivationalQuotes.length)];
        }

        String quote = motivationalQuotes.get(currentMotivationalIndex);
        currentMotivationalIndex = (currentMotivationalIndex + 1) % motivationalQuotes.size();
        return quote;
    }

    /**
     * Gets the next welcome quote (cycles through the list)
     */
    public String getNextWelcomeQuote() {
        if (welcomeQuotes.isEmpty()) {
            // Return a fallback if quotes aren't loaded yet
            return fallbackWelcomeQuotes[random.nextInt(fallbackWelcomeQuotes.length)];
        }

        String quote = welcomeQuotes.get(currentWelcomeIndex);
        currentWelcomeIndex = (currentWelcomeIndex + 1) % welcomeQuotes.size();
        return quote;
    }

    /**
     * Gets a random motivational quote
     */
    public String getRandomMotivationalQuote() {
        if (motivationalQuotes.isEmpty()) {
            return fallbackMotivationalQuotes[random.nextInt(fallbackMotivationalQuotes.length)];
        }

        return motivationalQuotes.get(random.nextInt(motivationalQuotes.size()));
    }

    /**
     * Gets a random welcome quote
     */
    public String getRandomWelcomeQuote() {
        if (welcomeQuotes.isEmpty()) {
            return fallbackWelcomeQuotes[random.nextInt(fallbackWelcomeQuotes.length)];
        }

        return welcomeQuotes.get(random.nextInt(welcomeQuotes.size()));
    }

    /**
     * Clears the quote cache (useful for logout)
     */
    public void clearQuotes() {
        motivationalQuotes.clear();
        welcomeQuotes.clear();
        currentMotivationalIndex = 0;
        currentWelcomeIndex = 0;
        quotesLoaded = false;
        System.out.println("Quote cache cleared");
    }


}