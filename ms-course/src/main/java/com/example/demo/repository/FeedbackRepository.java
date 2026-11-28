package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.Feedback;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
	List<Feedback> findByStudentId(Long studentId);
//    List<Feedback> findByCourseId(Long courseId);
//
//    Optional<Feedback> findByStudentIdAndCourseId(
//            Long studentId, Long courseId);

}
