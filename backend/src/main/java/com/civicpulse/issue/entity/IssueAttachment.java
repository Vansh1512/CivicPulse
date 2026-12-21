package com.civicpulse.issue.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity @Table(name="issue_attachments")
public class IssueAttachment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="issue_id", nullable=false) private Issue issue;
    @Column(name="original_file_name", nullable=false) private String originalFileName;
    @Column(name="stored_file_name", nullable=false, unique=true) private String storedFileName;
    @Column(name="content_type", nullable=false) private String contentType;
    @Column(name="file_size", nullable=false) private long fileSize;
    @Column(name="uploaded_at", nullable=false) private OffsetDateTime uploadedAt=OffsetDateTime.now();
    protected IssueAttachment() {}
    public IssueAttachment(String originalFileName,String storedFileName,String contentType,long fileSize){this.originalFileName=originalFileName;this.storedFileName=storedFileName;this.contentType=contentType;this.fileSize=fileSize;}
    void setIssue(Issue issue){this.issue=issue;}
    public Long getId(){return id;} public String getOriginalFileName(){return originalFileName;} public String getStoredFileName(){return storedFileName;}
    public String getContentType(){return contentType;} public long getFileSize(){return fileSize;}
}
