package com.oopgeki.backend.repository;

import com.oopgeki.backend.model.Score;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

// Tambahkan anotasi yang menandai bahwa interface ini merupakan repository yang berinteraksi dengan database
@Repository
public interface ScoreRepository extends JpaRepository<Score, UUID> {
    // TODO: buat method "findPointGreaterThan" dengan parameter [Integer minValue] yang mengembalikan List<Score>
    List<Score> findByPointGreaterThan (Integer minValue);

    // TODO: buat method "findAllByOrderByCreatedAtDesc" yang mengembalikan List<Score>
    List<Score> findAllByOrderByCreatedAtDesc();

    // TODO: buat native query seperti di TP untuk mengambil data Score s dan diurutkan berdasar s.point secara DESCENDING
    // TODO: buat method "findTopScores" dengan parameter Integer limit menggunakan List yang berisi Score

    // @Query(value = "SELECT * FROM scores ORDER BY points DESC LIMIT :limit", nativeQuery = true)
    // List<Score> findTopScores(@Param("limit") Integer limit);

    @Query("SELECT s FROM Score s ORDER BY s.point DESC")
    List<Score> findTopScores(Pageable pageable);

    @Query("SELECT s FROM Score s WHERE s.levelName = :levelName ORDER BY s.point DESC")
    List<Score> findTopScoresByLevelName(@Param("levelName") String levelName, Pageable pageable);
}