package com.rocket.game.service;

import com.rocket.game.model.LeaderboardEntry;
import com.rocket.game.repository.LeaderboardRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LeaderboardService {
    
    @Autowired
    private LeaderboardRepository leaderboardRepository;

    public LeaderboardEntry addEntry(String playerName, int score, double landingVelocity, double remainingFuel) {
        LeaderboardEntry entry = new LeaderboardEntry(playerName, score, landingVelocity, remainingFuel);
        return leaderboardRepository.save(entry);
    }

    public List<LeaderboardEntry> getTop3() {
        List<LeaderboardEntry> allEntries = leaderboardRepository.findAll();
        allEntries.sort((a, b) -> Integer.compare(b.getScore(), a.getScore()));
        return allEntries.subList(0, Math.min(3, allEntries.size()));
    }
}
