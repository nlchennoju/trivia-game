package com.triviagame;

/**
 * trivia question with its text, answer options, correct answer, explanation, and a hint.
 */
public class Question {
    private String questionText;
    private String[] options;
    private String correctAnswer;
    private String explanation;
    private String hint;

    /**
     * Constructs a new Question object with specific parameters listed.
     *
     * @param questionText  the text of the trivia question
     * @param options       an array of possible answer options
     * @param correctAnswer the correct answer to the question
     * @param explanation   an explanation for the correct answer
     * @param hint          a hint to help answer the question
     */
    public Question(String questionText, String[] options, String correctAnswer, String explanation, String hint) {
        this.questionText = questionText;
        this.options = options;
        this.correctAnswer = correctAnswer;
        this.explanation = explanation;
        this.hint = hint;
    }

    /**
     * Returns the text of the trivia question.
     *
     * @return the question text
     */
    public String getQuestionText() {
        return questionText;
    }

    /**
     * Returns the array of possible answer options.
     *
     * @return the answer options
     */
    public String[] getOptions() {
        return options;
    }

    /**
     * Returns the correct answer to the question.
     *
     * @return the correct answer
     */
    public String getCorrectAnswer() {
        return correctAnswer;
    }

    /**
     * Returns the explanation for the correct answer.
     *
     * @return the explanation
     */
    public String getExplanation() {
        return explanation;
    }

    /**
     * Returns the hint for the question.
     *
     * @return the hint
     */
    public String getHint() {
        return hint;
    }
}