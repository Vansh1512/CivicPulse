package com.civicpulse.issue.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity @Table(name = "issues")
public class Issue {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name="issue_number", nullable=false, unique=true, length=32) private String issueNumber;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=40) private IssueCategory category;
    @Column(nullable=false, length=120) private String title;
    @Column(nullable=false, columnDefinition="text") private String description;
    @Column(nullable=false, length=300) private String address;
    @Column(nullable=false, precision=10, scale=7) private BigDecimal latitude;
    @Column(nullable=false, precision=10, scale=7) private BigDecimal longitude;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=30) private IssueStatus status = IssueStatus.SUBMITTED;
    @Column(name="reported_at", nullable=false) private OffsetDateTime reportedAt = OffsetDateTime.now();
    @Column(name="created_at", nullable=false) private OffsetDateTime createdAt = OffsetDateTime.now();
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="reported_by_user_id") private com.civicpulse.user.entity.User reportedBy;
    @OneToMany(mappedBy="issue", cascade=CascadeType.ALL, orphanRemoval=true) private List<IssueAttachment> attachments = new ArrayList<>();

    protected Issue() {}
    public Issue(String issueNumber, IssueCategory category, String title, String description, String address, BigDecimal latitude, BigDecimal longitude) {
        this.issueNumber=issueNumber; this.category=category; this.title=title; this.description=description; this.address=address; this.latitude=latitude; this.longitude=longitude;
    }
    public void setReportedBy(com.civicpulse.user.entity.User user){this.reportedBy=user;}
    public Long getReportedById(){return reportedBy==null?null:reportedBy.getId();}
    public void addAttachment(IssueAttachment attachment) { attachments.add(attachment); attachment.setIssue(this); }
    public Long getId(){return id;} public String getIssueNumber(){return issueNumber;} public IssueCategory getCategory(){return category;}
    public String getTitle(){return title;} public String getDescription(){return description;} public String getAddress(){return address;}
    public BigDecimal getLatitude(){return latitude;} public BigDecimal getLongitude(){return longitude;} public IssueStatus getStatus(){return status;}
    public OffsetDateTime getReportedAt(){return reportedAt;} public List<IssueAttachment> getAttachments(){return attachments;}
}
