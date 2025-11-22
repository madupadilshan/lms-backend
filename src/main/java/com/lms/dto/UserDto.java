package com.lms.dto;

import com.lms.entity.User;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserDto {
    private Long id;
    private String name;
    private String email;
    private String password; // For creation only, not returned in responses
    private String role;
    private String studentId;
    private String subject;
    private String qualification;
    private String phone;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static UserDto fromEntity(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        // Don't set password for security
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

    // Convert to entity for saving
    public User toEntity() {
        User user = new User();
        user.setId(this.id);
        user.setName(this.name);
        user.setEmail(this.email);
        user.setPassword(this.password); // Should be encoded before saving
        user.setRole(User.Role.valueOf(this.role != null ? this.role : "STUDENT"));
        user.setStudentId(this.studentId);
        user.setSubject(this.subject);
        user.setQualification(this.qualification);
        user.setPhone(this.phone);
        user.setStatus(User.UserStatus.valueOf(this.status != null ? this.status : "ACTIVE"));
        user.setCreatedAt(this.createdAt);
        user.setUpdatedAt(this.updatedAt);
        return user;
    }
}