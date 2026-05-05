package com.rocket.game.model;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "leaderboard")
public class LeaderboardEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String playerName;
    private int score;
    private double landingVelocity;
    private double remainingFuel;
    private LocalDateTime playTime;

    public LeaderboardEntry() {}

    public LeaderboardEntry(String playerName, int score, double landingVelocity, double remainingFuel) {
        this.playerName = playerName;
        this.score = score;
        this.landingVelocity = landingVelocity;
        this.remainingFuel = remainingFuel;
        this.playTime = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public double getLandingVelocity() {
        return landingVelocity;
    }

    public void setLandingVelocity(double landingVelocity) {
        this.landingVelocity = landingVelocity;
    }

    public double getRemainingFuel() {
        return remainingFuel;
    }

    public void setRemainingFuel(double remainingFuel) {
        this.remainingFuel = remainingFuel;
    }

    public LocalDateTime getPlayTime() {
        return playTime;
    }

    public void setPlayTime(LocalDateTime playTime) {
        this.playTime = playTime;
    }
}
