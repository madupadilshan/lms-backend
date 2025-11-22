package com.lms.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SubmissionDto {
    private Long id;
    private Long assignmentId;
    private Long studentId;
    private String studentName;
    private String content;
    private String attachmentUrl;
    private String attachmentName;
    private Long attachmentSize;
    private String attachmentType;
    private Boolean graded;
    private Integer grade;
    private String feedback;
    private LocalDateTime submittedAt;
    private LocalDateTime gradedAt;
}