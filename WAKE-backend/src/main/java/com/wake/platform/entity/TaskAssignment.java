package com.wake.platform.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import com.wake.platform.enums.DeliveryStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Table("task_assignments")
public class TaskAssignment {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private Long taskId;
    private Long freelancerId;
    private LocalDateTime acceptedAt;
    private LocalDateTime deliveredAt;
    private DeliveryStatus deliveryStatus;
    private String deliveryNote;
    @Column(onInsertValue = "now()")
    private LocalDateTime createdAt;
    @Column(onInsertValue = "now()", onUpdateValue = "now()")
    private LocalDateTime updatedAt;
}
