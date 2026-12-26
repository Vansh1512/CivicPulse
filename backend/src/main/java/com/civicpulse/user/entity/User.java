package com.civicpulse.user.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity @Table(name="users")
public class User {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=120) private String fullName;
 @Column(nullable=false,unique=true,length=180) private String email;
 @Column(nullable=false,length=20) private String phone;
 @Column(nullable=false) private String passwordHash;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) private Role role;
 @Column(length=120) private String departmentName;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="created_by_user_id") private User createdBy;
 @Column(nullable=false) private boolean active=true;
 @Column(nullable=false) private OffsetDateTime createdAt=OffsetDateTime.now();
 protected User() {}
 public User(String fullName,String email,String phone,String passwordHash,Role role,String departmentName,User createdBy){this.fullName=fullName;this.email=email.toLowerCase().trim();this.phone=phone;this.passwordHash=passwordHash;this.role=role;this.departmentName=departmentName;this.createdBy=createdBy;}
 public Long getId(){return id;} public String getFullName(){return fullName;} public String getEmail(){return email;} public String getPhone(){return phone;} public String getPasswordHash(){return passwordHash;} public Role getRole(){return role;} public String getDepartmentName(){return departmentName;} public User getCreatedBy(){return createdBy;} public boolean isActive(){return active;} public OffsetDateTime getCreatedAt(){return createdAt;} public void setPasswordHash(String v){passwordHash=v;}
}
