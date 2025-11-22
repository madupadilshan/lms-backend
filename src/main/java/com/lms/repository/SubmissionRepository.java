package com.lms.repository;

import com.lms.entity.Submission;
import com.lms.entity.Assignment;
import com.lms.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByAssignment(Assignment assignment);
    List<Submission> findByStudent(User student);
    Optional<Submission> findByAssignmentAndStudent(Assignment assignment, User student);
    List<Submission> findByAssignmentId(Long assignmentId);

    // NEW: Count submissions by graded status
    long countByGraded(boolean graded);

    // NEW: Count submissions by assignment
    long countByAssignmentId(Long assignmentId);

    // NEW: Find submissions by student ID
    List<Submission> findByStudentId(Long studentId);
}