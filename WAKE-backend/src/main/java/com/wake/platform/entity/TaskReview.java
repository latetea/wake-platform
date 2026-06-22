package com.wake.platform.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Table("task_reviews")
public class TaskReview {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private Long taskId;
    private Long employerId;
    private Long freelancerId;
    private Long reviewerId;
    private Long revieweeId;
    private String content;
    private Integer score;
    private LocalDateTime reviewedAt;
    @Column(onInsertValue = "now()")
    private LocalDateTime createdAt;
    @Column(onInsertValue = "now()", onUpdateValue = "now()")
    private LocalDateTime updatedAt;
}
