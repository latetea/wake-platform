package com.wake.platform.service;

import com.wake.platform.common.BizException;
import com.wake.platform.common.PageResponse;
import com.wake.platform.dto.ReviewCreateRequest;
import com.wake.platform.entity.Task;
import com.wake.platform.entity.TaskReview;
import com.wake.platform.entity.User;
import com.wake.platform.enums.TaskStatus;
import com.wake.platform.mapper.TaskReviewMapper;
import com.wake.platform.mapper.UserMapper;
import com.wake.platform.vo.ReviewVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final TaskReviewMapper reviewMapper;
    private final TaskService taskService;
    private final UserMapper userMapper;
    private final CurrentUserService currentUserService;

    @Transactional
    public ReviewVO create(ReviewCreateRequest request) {
        Task task = taskService.requireTask(request.taskId());
        if (task.getStatus() != TaskStatus.COMPLETED) {
            throw BizException.badRequest("任务完成后才可以评价");
        }
        Long reviewerId = currentUserService.currentUserId();
        boolean reviewerIsEmployer = task.getEmployerId().equals(reviewerId);
        boolean reviewerIsFreelancer = task.getFreelancerId() != null && task.getFreelancerId().equals(reviewerId);
        if (!reviewerIsEmployer && !reviewerIsFreelancer) {
            throw BizException.forbidden("只有任务双方可以评价");
        }
        if (reviewMapper.findByTaskAndReviewer(task.getId(), reviewerId) != null) {
            throw BizException.badRequest("该任务已评价");
        }
        TaskReview review = new TaskReview();
        review.setTaskId(task.getId());
        review.setEmployerId(task.getEmployerId());
        review.setFreelancerId(task.getFreelancerId());
        review.setReviewerId(reviewerId);
        review.setRevieweeId(reviewerIsEmployer ? task.getFreelancerId() : task.getEmployerId());
        review.setContent(request.content());
        review.setScore(request.score());
        review.setReviewedAt(LocalDateTime.now());
        reviewMapper.insert(review);
        return toReviewVO(review);
    }

    public PageResponse<ReviewVO> search(Long taskId, Long reviewerId, Long revieweeId, int pageNum, int pageSize) {
        int safePageNum = Math.max(pageNum, 1);
        int safePageSize = Math.min(Math.max(pageSize, 1), 100);
        long offset = (long) (safePageNum - 1) * safePageSize;
        return new PageResponse<>(
                reviewMapper.search(taskId, reviewerId, revieweeId, safePageSize, offset).stream().map(this::toReviewVO).toList(),
                reviewMapper.countSearch(taskId, reviewerId, revieweeId),
                safePageNum,
                safePageSize
        );
    }

    private ReviewVO toReviewVO(TaskReview review) {
        User reviewer = userMapper.selectOneById(review.getReviewerId());
        User reviewee = userMapper.selectOneById(review.getRevieweeId());
        return ReviewVO.from(review, reviewer, reviewee);
    }
}
