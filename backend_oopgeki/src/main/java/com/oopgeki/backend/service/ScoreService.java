package com.oopgeki.backend.service;

import com.oopgeki.backend.model.Score;
import com.oopgeki.backend.repository.ScoreRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ScoreService {
    @Autowired
    private ScoreRepository scoreRepository;

    public Score createScore(Score score){
        if (score.getLevelName() == null || score.getLevelName().isBlank()) {
            score.setLevelName("Unknown");
        } else {
            score.setLevelName(score.getLevelName().trim());
        }
        return scoreRepository.save(score);
    }

    public Optional<Score> getScoreByID(UUID id){
        return scoreRepository.findById(id);
    }

    public List<Score> getAllScores(){
        return scoreRepository.findAll();
    }

    public List<Score> getRecentScores(){
        return scoreRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Score> getScoreAboveValue(Integer minValue){
        return scoreRepository.findByPointGreaterThan(minValue);
    }

    public List<Score> getLeaderboard(Integer limit) {
        return scoreRepository.findTopScores(PageRequest.of(0, limit));
    }

    public List<Score> getLeaderboard(Integer limit, String levelName) {
        if (levelName == null || levelName.isBlank()) {
            return getLeaderboard(limit);
        }
        return scoreRepository.findTopScoresByLevelName(levelName.trim(), PageRequest.of(0, limit));
    }

    public void deleteScore(UUID scoreId) {
        scoreRepository.delete(getScoreByID(scoreId).orElseThrow(()-> new RuntimeException("Score dengan ID " + scoreId + " tidak ditemukan")));
    }
}