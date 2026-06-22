package com.wake.platform.vo;

import com.wake.platform.entity.Task;
import com.wake.platform.entity.User;
import com.wake.platform.enums.TaskStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(name = "任务信息", description = "返回给前端的任务信息")
public record TaskVO(Long id, Long employerId, Long freelancerId, String title, String description, BigDecimal budget,
                     String employerUsername, String employerEmail, String employerPhone,
                     String freelancerUsername, String freelancerEmail, String freelancerPhone,
                     UserSummaryVO employer, UserSummaryVO freelancer,
                     TaskStatus status, LocalDateTime publishedAt, LocalDateTime closedAt, String closeReason) {
    public static TaskVO from(Task task, User employer, User freelancer) {
        return new TaskVO(task.getId(), task.getEmployerId(), task.getFreelancerId(), task.getTitle(),
                task.getDescription(), task.getBudget(),
                employer == null ? null : employer.getUsername(),
                employer == null ? null : employer.getEmail(),
                employer == null ? null : employer.getPhone(),
                freelancer == null ? null : freelancer.getUsername(),
                freelancer == null ? null : freelancer.getEmail(),
                freelancer == null ? null : freelancer.getPhone(),
                UserSummaryVO.from(employer), UserSummaryVO.from(freelancer),
                task.getStatus(), task.getPublishedAt(), task.getClosedAt(), task.getCloseReason());
    }
}
