package com.oopgeki.backend.controller;

import com.oopgeki.backend.model.Score;
import com.oopgeki.backend.repository.ScoreRepository;
import com.oopgeki.backend.service.ScoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/scores")
@CrossOrigin(origins = "*")
public class ScoreController {
    @Autowired
    private ScoreService scoreService;
    @Autowired
    private ScoreRepository scoreRepository;

    @GetMapping("/{scoreId}")
    public ResponseEntity<?> getScoreById(@PathVariable UUID scoreId) {
        Optional score = scoreService.getScoreByID(scoreId);

        if (score.isPresent()){
            return ResponseEntity.ok(score.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Score Kosong");
        }
    }

    @PostMapping
    public ResponseEntity<?> createScore(@RequestBody Score score){
        try{
            Score newScore = scoreService.createScore(score);
            return ResponseEntity.status(HttpStatus.CREATED).body(newScore);
        } catch (RuntimeException e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Hmm, error iki mas e");
        }
    }

    @GetMapping
    public ResponseEntity<List<Score>> getAllScores() {
        List<Score> newScoreList = scoreService.getAllScores();
        return ResponseEntity.ok(newScoreList);
    }

    @GetMapping("/leaderboard")
    public ResponseEntity<List<Score>> getLeaderboardByPoint(
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) String levelName){
        List<Score> newLeaderboardList = scoreService.getLeaderboard(limit, levelName);
        return ResponseEntity.ok(newLeaderboardList);
    }

    @GetMapping("/above/{minValue}")
    public ResponseEntity<List<Score>> getScoresAboveValue(@PathVariable Integer minValue){
        List<Score> listOfScoreAboveValue = scoreService.getScoreAboveValue(minValue);
        return ResponseEntity.ok(listOfScoreAboveValue);
    }

    @GetMapping("/recent")
    public ResponseEntity<List<Score>> getRecentScores(){
        List<Score> recentScores = scoreService.getRecentScores();
        return ResponseEntity.ok(recentScores);
    }

    @DeleteMapping("/{scoreId}")
    public ResponseEntity<?> deleteScore(@PathVariable UUID scoreId){
        try {
            scoreService.deleteScore(scoreId);
            return ResponseEntity.ok("{\"message\": \"Score succesfully deleted\"}");
        } catch (RuntimeException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("ID "+scoreId+" not found");
        }
    }
}
