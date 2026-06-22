package com.wake.platform.vo;

import com.wake.platform.entity.TaskReview;
import com.wake.platform.entity.User;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(name = "评价信息", description = "任务评价信息")
public record ReviewVO(Long id, Long taskId, Long employerId, Long freelancerId, Long reviewerId,
                       Long revieweeId,
                       String reviewerUsername, String reviewerEmail, String reviewerPhone,
                       String revieweeUsername, String revieweeEmail, String revieweePhone,
                       UserSummaryVO reviewer, UserSummaryVO reviewee,
                       String content, Integer score, LocalDateTime reviewedAt) {
    public static ReviewVO from(TaskReview review, User reviewer, User reviewee) {
        return new ReviewVO(review.getId(), review.getTaskId(), review.getEmployerId(), review.getFreelancerId(),
                review.getReviewerId(), review.getRevieweeId(),
                reviewer == null ? null : reviewer.getUsername(),
                reviewer == null ? null : reviewer.getEmail(),
                reviewer == null ? null : reviewer.getPhone(),
                reviewee == null ? null : reviewee.getUsername(),
                reviewee == null ? null : reviewee.getEmail(),
                reviewee == null ? null : reviewee.getPhone(),
                UserSummaryVO.from(reviewer), UserSummaryVO.from(reviewee),
                review.getContent(), review.getScore(), review.getReviewedAt());
    }
}
