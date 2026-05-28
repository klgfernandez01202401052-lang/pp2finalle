package com.spaceshooter.managers;

import com.spaceshooter.util.Constants;
import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Manages the player's score, multipliers, and high-score persistence.
 */
public class ScoreManager {
    private int currentScore;
    private int multiplier;
    private int multiplierTimer;
    private List<Integer> highScores;
    private static final String SCORES_FILE = "highscores.dat";

    public ScoreManager() {
        this.currentScore = 0;
        this.multiplier = 1;
        this.multiplierTimer = 0;
        this.highScores = new ArrayList<>();
        loadHighScores();
    }

    public void update() {
        if (multiplierTimer > 0) {
            multiplierTimer--;
            if (multiplierTimer == 0) multiplier = 1;
        }
    }

    public void addScore(int base) {
        currentScore += base * multiplier;
    }

    public void activateDoubleScore(int duration) {
        multiplier = 2;
        multiplierTimer = duration;
    }

    public void reset() {
        currentScore = 0;
        multiplier = 1;
        multiplierTimer = 0;
    }

    public boolean isNewHighScore() {
        if (highScores.size() < Constants.HIGH_SCORE_ENTRIES) return true;
        return currentScore > highScores.get(highScores.size() - 1);
    }

    public void saveHighScore() {
        highScores.add(currentScore);
        Collections.sort(highScores, Collections.reverseOrder());
        if (highScores.size() > Constants.HIGH_SCORE_ENTRIES) {
            highScores = highScores.subList(0, Constants.HIGH_SCORE_ENTRIES);
        }
        persistHighScores();
    }

    private void loadHighScores() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(SCORES_FILE))) {
            Object obj = ois.readObject();
            if (obj instanceof List) {
                highScores = (List<Integer>) obj;
            }
        } catch (Exception e) {
            // No saved scores yet — start fresh
            highScores = new ArrayList<>();
        }
    }

    private void persistHighScores() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SCORES_FILE))) {
            oos.writeObject(highScores);
        } catch (IOException e) {
            // Silently ignore save failures
        }
    }

    public int getCurrentScore() { return currentScore; }
    public int getMultiplier() { return multiplier; }
    public List<Integer> getHighScores() { return Collections.unmodifiableList(highScores); }
}
