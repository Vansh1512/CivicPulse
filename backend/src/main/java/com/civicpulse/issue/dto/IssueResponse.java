package com.civicpulse.issue.dto;

import com.civicpulse.issue.entity.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record IssueResponse(Long id, String issueNumber, IssueCategory category, String title,
    String description, String address, BigDecimal latitude, BigDecimal longitude,
    IssueStatus status, OffsetDateTime reportedAt, List<AttachmentResponse> attachments) {
    public static IssueResponse from(Issue issue) {
        var attachments=issue.getAttachments().stream().map(a -> new AttachmentResponse(a.getId(),a.getOriginalFileName(),a.getContentType(),a.getFileSize(),"/api/v1/attachments/"+a.getStoredFileName())).toList();
        return new IssueResponse(issue.getId(),issue.getIssueNumber(),issue.getCategory(),issue.getTitle(),issue.getDescription(),issue.getAddress(),issue.getLatitude(),issue.getLongitude(),issue.getStatus(),issue.getReportedAt(),attachments);
    }
    public record AttachmentResponse(Long id,String fileName,String contentType,long fileSize,String url) {}
}
