package com.triviagame;

/**
 * The Player class represents a participant in the trivia game.
 * manages the player's name, score, and usage of mystery boxes during the game.
 *
 * @author Nilesh, Samuel, Aditi
 * @version 1.0
 * @since 2025-05-30
 */
public class Player {
    private String name;
    private int score;
    private int mysteryBoxesUsed; 
    private final int MAX_MYSTERY_BOXES = 2; 

    /**
     * Constructs a new Player with the specified name.
     * Initializes the score to 0 and mystery box usage to 0.
     *
     * @param name the name of the player
     */
    public Player(String name) {
        this.name = name;
        this.score = 0;
        this.mysteryBoxesUsed = 0;
    }

    /**
     * Retrieves the player's name.
     * Returns the name set during player creation.
     *
     * @return the player's name
     */
    public String getName() {
        return name;
    }

    /**
     * Retrieves the player's current score.
     * Returns the score accumulated during the game.
     *
     * @return the player's score
     */
    public int getScore() {
        return score;
    }

    /**
     * Increases the player's score by 1.
     * Adds 1 point to the current score for a correct answer.
     */
    public void incrementScore() {
        score++;
    }

    /**
     * Decreases the player's score by 1.
     * Subtracts 1 point from the current score as a penalty.
     */
    public void decrementScore() {
        score--;
    }

    /**
     * Adds the specified number of points to the player's score.
     * Updates the score by adding the given points, which can be positive or negative.
     *
     * @param points the number of points to add (can be positive or negative)
     */
    public void addPoints(int points) {
        score += points;
    }

    /**
     * Retrieves the number of mystery boxes the player has used.
     * Returns the count of mystery boxes used during the game.
     *
     * @return the number of mystery boxes used
     */
    public int getMysteryBoxesUsed() {
        return mysteryBoxesUsed;
    }

    /**
     * Checks if the player can use a mystery box.
     * Compares the number of used mystery boxes against the maximum allowed (2).
     *
     * @return true if the player can use a mystery box, false otherwise
     */
    public boolean canUseMysteryBox() {
        return mysteryBoxesUsed < MAX_MYSTERY_BOXES;
    }

    /**
     * Marks a mystery box as used by the player.
     * Increments the mystery box usage counter if the player is allowed to use one.
     */
    public void useMysteryBox() {
        if (canUseMysteryBox()) {
            mysteryBoxesUsed++;
        }
    }
}