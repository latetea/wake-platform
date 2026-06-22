package com.wake.platform.service;

import com.wake.platform.common.BizException;
import com.wake.platform.dto.ReviewCreateRequest;
import com.wake.platform.entity.Task;
import com.wake.platform.entity.TaskReview;
import com.wake.platform.enums.TaskStatus;
import com.wake.platform.mapper.TaskReviewMapper;
import com.wake.platform.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private TaskReviewMapper reviewMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private TaskService taskService;

    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private ReviewService reviewService;

    @Test
    void createRejectsIncompleteTask() {
        Task task = buildTask(TaskStatus.IN_PROGRESS);
        when(taskService.requireTask(1L)).thenReturn(task);

        assertThatThrownBy(() -> reviewService.create(new ReviewCreateRequest(1L, "good", 5)))
                .isInstanceOf(BizException.class)
                .hasMessage("任务完成后才可以评价");
    }

    @Test
    void createRejectsDuplicateReview() {
        Task task = buildTask(TaskStatus.COMPLETED);
        TaskReview existing = new TaskReview();
        when(taskService.requireTask(1L)).thenReturn(task);
        when(currentUserService.currentUserId()).thenReturn(100L);
        when(reviewMapper.findByTaskAndReviewer(1L, 100L)).thenReturn(existing);

        assertThatThrownBy(() -> reviewService.create(new ReviewCreateRequest(1L, "good", 5)))
                .isInstanceOf(BizException.class)
                .hasMessage("该任务已评价");
    }

    @Test
    void createAllowsEmployerToReviewFreelancer() {
        Task task = buildTask(TaskStatus.COMPLETED);
        when(taskService.requireTask(1L)).thenReturn(task);
        when(currentUserService.currentUserId()).thenReturn(100L);
        when(reviewMapper.findByTaskAndReviewer(1L, 100L)).thenReturn(null);

        reviewService.create(new ReviewCreateRequest(1L, "good", 5));

        verify(reviewMapper).insert(any(TaskReview.class));
    }

    private Task buildTask(TaskStatus status) {
        Task task = new Task();
        task.setId(1L);
        task.setEmployerId(100L);
        task.setFreelancerId(200L);
        task.setStatus(status);
        return task;
    }
}
