package com.wake.platform.vo;

import com.wake.platform.entity.TaskAssignment;
import com.wake.platform.enums.DeliveryStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(name = "承接记录信息", description = "任务承接与交付记录")
public record AssignmentVO(Long id, Long taskId, Long freelancerId, LocalDateTime acceptedAt,
                           LocalDateTime deliveredAt, DeliveryStatus deliveryStatus, String deliveryNote) {
    public static AssignmentVO from(TaskAssignment assignment) {
        return new AssignmentVO(assignment.getId(), assignment.getTaskId(), assignment.getFreelancerId(),
                assignment.getAcceptedAt(), assignment.getDeliveredAt(), assignment.getDeliveryStatus(),
                assignment.getDeliveryNote());
    }
}
