package com.triviagame;

import java.util.HashSet;
import java.util.Set;

/**
 * QuestionManager class generates unique trivia questions for the trivia game.
 * uses OpenAI API through the Main.chatGPT method to create multiple choice questions
 * questions are based on a specified topic and difficulty level. 
 * tracks previous questions(prevents repitition)
 *
 * @author Nilesh, Samuel, Aditi
 * @version 1.0
 * @since 2025-05-30
 */
public class QuestionManager {
    private String topic;
    private String difficulty;
    private Set<String> previousQuestions;

    /**
     * new QuestionManager instance with topic and difficulty.
     * Initializes a set to track previously generated questions to prevent repitition.
     *
     * @param topic the subject or theme of the trivia questions (e.g., "History", "Science")
     * @param difficulty the difficulty level of the questions (e.g., "easy", "medium", "hard")
     */
    public QuestionManager(String topic, String difficulty) {
        this.topic = topic;
        this.difficulty = difficulty;
        this.previousQuestions = new HashSet<>();
    }

    /**
     * unique multiple choice questions given by the OpenAI api key.
     * The question includes the question, four answer options, the correct answer,an explanation, and a hint.
     * avoids previous questions
     * Returns null if the question cannot be generated or is a duplicate.
     *
     * @return a Question object containing the question details, or null if generation fails
     * @throws Exception if there is an error parsing the API response
     */
    public Question generateQuestion() {
        StringBuilder promptBuilder = new StringBuilder();
        promptBuilder.append(String.format(
            "Generate a unique multiple-choice trivia question about %s at %s difficulty.\n", topic, difficulty));
        
        if (!previousQuestions.isEmpty()) {
            promptBuilder.append("Make sure the question is not a duplicate or rephrasing of any of the following:\n");
            for (String q : previousQuestions) {
                promptBuilder.append("- ").append(q).append("\n");
            }
        }

        promptBuilder.append(
            "Also provide a hint that guides the player toward the correct answer without revealing it directly.\n" +
            "Format the response exactly like this:\n" +
            "Question: <question text>\n" +
            "A) <option 1>\n" +
            "B) <option 2>\n" +
            "C) <option 3>\n" +
            "D) <option 4>\n" +
            "Answer: <A/B/C/D>\n" +
            "Explanation: <short explanation>\n" +
            "Hint: <hint that does not reveal the answer>\n" +
            "Only return the question, answer, explanation, and hint in this format. Do not include any other text.");

        String response = Main.chatGPT(promptBuilder.toString());

        try {
            String[] lines = response.split("\n");
            String questionText = lines[0].replace("Question:", "").trim();
            String[] options = new String[4];
            options[0] = lines[1].substring(3).trim(); 
            options[1] = lines[2].substring(3).trim(); 
            options[2] = lines[3].substring(3).trim(); 
            options[3] = lines[4].substring(3).trim(); 
            String correctAnswer = lines[5].replace("Answer:", "").trim();
            String explanation = lines.length > 6 ? lines[6].replace("Explanation:", "").trim() : "No explanation.";
            String hint = lines.length > 7 ? lines[7].replace("Hint:", "").trim() : "No hint available.";

          
            if (previousQuestions.contains(questionText)) {
                return null;
            }

            previousQuestions.add(questionText);
            return new Question(questionText, options, correctAnswer, explanation, hint);

        } catch (Exception e) {
            System.err.println("Error parsing question: " + e.getMessage());
            return null;
        }
    }
}