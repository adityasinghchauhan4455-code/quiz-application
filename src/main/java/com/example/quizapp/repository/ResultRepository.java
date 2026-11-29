package com.example.quizapp.repository;

import com.example.quizapp.model.Result;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ResultRepository extends JpaRepository<Result, Long> {
    List<Result> findByStudentNameOrderByTakenAtDesc(String studentName);
    List<Result> findAllByOrderByTakenAtDesc();
    List<Result> findBySubjectIdOrderByPercentageDescTimeTakenSecondsAsc(Long subjectId);
}
