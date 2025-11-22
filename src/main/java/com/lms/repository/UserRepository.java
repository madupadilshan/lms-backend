package com.lms.repository;

import com.lms.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // ✅ Find user by email
    Optional<User> findByEmail(String email);

    // ✅ Find user by student ID
    Optional<User> findByStudentId(String studentId);

    // ✅ Check if email exists
    boolean existsByEmail(String email);

    // ✅ Check if student ID exists
    boolean existsByStudentId(String studentId);

    // ✅ Find users by role
    List<User> findByRole(User.Role role);

    // ✅ Find users by status
    List<User> findByStatus(User.UserStatus status);

    // ✅ Count users by role
    long countByRole(User.Role role);

    // ✅ Count users by status
    long countByStatus(User.UserStatus status);

    // ✅ Search users by name or email
    @Query("SELECT u FROM User u WHERE LOWER(u.name) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(u.email) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<User> searchUsers(@Param("query") String query);

    // ✅ Find active users by role
    List<User> findByRoleAndStatus(User.Role role, User.UserStatus status);

    // ✅ Find users created after a specific date
    List<User> findByCreatedAtAfter(java.time.LocalDateTime date);

    // ✅ Get users with pagination (optional)
    @Query("SELECT u FROM User u ORDER BY u.createdAt DESC")
    List<User> findRecentUsers();
}