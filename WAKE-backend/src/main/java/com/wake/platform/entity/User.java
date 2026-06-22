package com.wake.platform.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import com.wake.platform.enums.UserRole;
import com.wake.platform.enums.UserStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Table("users")
public class User {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private String username;
    private String passwordHash;
    private String email;
    private String phone;
    private UserRole role;
    private UserStatus status;
    @Column(onInsertValue = "now()")
    private LocalDateTime createdAt;
    @Column(onInsertValue = "now()", onUpdateValue = "now()")
    private LocalDateTime updatedAt;
}
