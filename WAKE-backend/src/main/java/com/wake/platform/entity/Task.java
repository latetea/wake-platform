package com.wake.platform.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import com.wake.platform.enums.TaskStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Table("tasks")
public class Task {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private Long employerId;
    private Long freelancerId;
    private String title;
    private String description;
    private BigDecimal budget;
    private TaskStatus status;
    private LocalDateTime publishedAt;
    private LocalDateTime closedAt;
    private String closeReason;
    @Column(onInsertValue = "now()")
    private LocalDateTime createdAt;
    @Column(onInsertValue = "now()", onUpdateValue = "now()")
    private LocalDateTime updatedAt;
}
