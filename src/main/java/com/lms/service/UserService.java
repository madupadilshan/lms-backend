package com.lms.service;

import com.lms.dto.UserDto;
import com.lms.entity.User;
import com.lms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // ✅ Get all users
    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    // ✅ Get user by ID
    public UserDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        return convertToDto(user);
    }

    // ✅ Get user by email
    public UserDto getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
        return convertToDto(user);
    }

    // ✅ Get users by role
    public List<UserDto> getUsersByRole(String role) {
        try {
            User.Role userRole = User.Role.valueOf(role.toUpperCase());
            return userRepository.findByRole(userRole).stream()
                    .map(this::convertToDto)
                    .collect(Collectors.toList());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid role: " + role);
        }
    }

    // ✅ Create Teacher
    public UserDto createTeacher(UserDto userDto) {
        return createUserWithRole(userDto, User.Role.TEACHER);
    }

    // ✅ Create Admin
    public UserDto createAdmin(UserDto userDto) {
        return createUserWithRole(userDto, User.Role.ADMIN);
    }

    // ✅ Create Student
    public UserDto createStudent(UserDto userDto) {
        return createUserWithRole(userDto, User.Role.STUDENT);
    }

    // ✅ Get all Teachers
    public List<UserDto> getAllTeachers() {
        return userRepository.findByRole(User.Role.TEACHER).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    // ✅ Get all Students
    public List<UserDto> getAllStudents() {
        return userRepository.findByRole(User.Role.STUDENT).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    // ✅ Get all Admins
    public List<UserDto> getAllAdmins() {
        return userRepository.findByRole(User.Role.ADMIN).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    // ✅ Update user
    public UserDto updateUser(Long id, UserDto userDto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        // Update fields if provided
        if (userDto.getName() != null) {
            user.setName(userDto.getName());
        }
        if (userDto.getEmail() != null && !userDto.getEmail().equals(user.getEmail())) {
            // Check if new email already exists
            if (userRepository.existsByEmail(userDto.getEmail())) {
                throw new RuntimeException("Email already exists: " + userDto.getEmail());
            }
            user.setEmail(userDto.getEmail());
        }
        if (userDto.getPassword() != null && !userDto.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        }

        // Update role if provided
        if (userDto.getRole() != null) {
            try {
                user.setRole(User.Role.valueOf(userDto.getRole().toUpperCase()));
            } catch (IllegalArgumentException e) {
                // Keep existing role if invalid role provided
                System.err.println("Invalid role provided: " + userDto.getRole() + ", keeping existing role: " + user.getRole());
            }
        }

        // Update other fields
        if (userDto.getStudentId() != null) {
            user.setStudentId(userDto.getStudentId());
        }
        if (userDto.getPhone() != null) {
            user.setPhone(userDto.getPhone());
        }
        if (userDto.getQualification() != null) {
            user.setQualification(userDto.getQualification());
        }
        if (userDto.getSubject() != null) {
            user.setSubject(userDto.getSubject());
        }

        // Update status if provided
        if (userDto.getStatus() != null) {
            try {
                user.setStatus(User.UserStatus.valueOf(userDto.getStatus().toUpperCase()));
            } catch (IllegalArgumentException e) {
                // Keep existing status if invalid status provided
                System.err.println("Invalid status provided: " + userDto.getStatus() + ", keeping existing status: " + user.getStatus());
            }
        }

        user.setUpdatedAt(LocalDateTime.now());

        User updatedUser = userRepository.save(user);
        return convertToDto(updatedUser);
    }

    // ✅ Delete user
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        userRepository.delete(user);
    }

    // ✅ Update user status
    public UserDto updateUserStatus(Long id, String status) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        try {
            User.UserStatus userStatus = User.UserStatus.valueOf(status.toUpperCase());
            user.setStatus(userStatus);
            user.setUpdatedAt(LocalDateTime.now());

            User updatedUser = userRepository.save(user);
            return convertToDto(updatedUser);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid status: " + status);
        }
    }

    // ✅ Get admin dashboard statistics
    public Map<String, Object> getAdminDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        long totalStudents = userRepository.countByRole(User.Role.STUDENT);
        long totalTeachers = userRepository.countByRole(User.Role.TEACHER);
        long totalAdmins = userRepository.countByRole(User.Role.ADMIN);
        long totalUsers = userRepository.count();

        long activeUsers = userRepository.countByStatus(User.UserStatus.ACTIVE);
        long inactiveUsers = userRepository.countByStatus(User.UserStatus.INACTIVE);
        long suspendedUsers = userRepository.countByStatus(User.UserStatus.SUSPENDED);

        stats.put("totalStudents", totalStudents);
        stats.put("totalTeachers", totalTeachers);
        stats.put("totalAdmins", totalAdmins);
        stats.put("totalUsers", totalUsers);
        stats.put("activeUsers", activeUsers);
        stats.put("inactiveUsers", inactiveUsers);
        stats.put("suspendedUsers", suspendedUsers);
        stats.put("timestamp", LocalDateTime.now().toString());

        return stats;
    }

    // ✅ Get user statistics
    public Map<String, Object> getUserStatistics() {
        Map<String, Object> stats = new HashMap<>();

        // Role-based statistics
        stats.put("students", userRepository.countByRole(User.Role.STUDENT));
        stats.put("teachers", userRepository.countByRole(User.Role.TEACHER));
        stats.put("admins", userRepository.countByRole(User.Role.ADMIN));

        // Status-based statistics
        stats.put("active", userRepository.countByStatus(User.UserStatus.ACTIVE));
        stats.put("inactive", userRepository.countByStatus(User.UserStatus.INACTIVE));
        stats.put("suspended", userRepository.countByStatus(User.UserStatus.SUSPENDED));

        // Recent registrations (last 5 users)
        List<User> recentUsers = userRepository.findAll().stream()
                .sorted((u1, u2) -> u2.getCreatedAt().compareTo(u1.getCreatedAt()))
                .limit(5)
                .collect(Collectors.toList());

        stats.put("recentRegistrations", recentUsers.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList()));

        return stats;
    }

    // ✅ Helper method to create user with specific role
    private UserDto createUserWithRole(UserDto userDto, User.Role role) {
        // Check if email already exists
        if (userRepository.existsByEmail(userDto.getEmail())) {
            throw new RuntimeException("Email already exists: " + userDto.getEmail());
        }

        User user = new User();
        user.setName(userDto.getName());
        user.setEmail(userDto.getEmail());

        // Encode password
        if (userDto.getPassword() != null && !userDto.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        } else {
            throw new RuntimeException("Password is required");
        }

        // Set the specific role
        user.setRole(role);

        // Set other fields
        user.setStudentId(userDto.getStudentId());
        user.setPhone(userDto.getPhone());
        user.setQualification(userDto.getQualification());
        user.setSubject(userDto.getSubject());
        user.setStatus(User.UserStatus.ACTIVE);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        User savedUser = userRepository.save(user);
        return convertToDto(savedUser);
    }

    // ✅ Helper method to convert User to UserDto
    private UserDto convertToDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        // Don't include password in DTO for security
        dto.setRole(user.getRole() != null ? user.getRole().name() : "STUDENT");
        dto.setStudentId(user.getStudentId());
        dto.setSubject(user.getSubject());
        dto.setQualification(user.getQualification());
        dto.setPhone(user.getPhone());
        dto.setStatus(user.getStatus() != null ? user.getStatus().name() : "ACTIVE");
        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());
        return dto;
    }

    // ✅ Check if email exists
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    // ✅ Check if student ID exists
    public boolean existsByStudentId(String studentId) {
        return userRepository.existsByStudentId(studentId);
    }

    // ✅ Get user by student ID
    public UserDto getUserByStudentId(String studentId) {
        User user = userRepository.findByStudentId(studentId)
                .orElseThrow(() -> new RuntimeException("User not found with student ID: " + studentId));
        return convertToDto(user);
    }
}