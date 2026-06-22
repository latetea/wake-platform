package com.wake.platform.service;

import com.wake.platform.common.BizException;
import com.wake.platform.dto.DeliverTaskRequest;
import com.wake.platform.entity.Task;
import com.wake.platform.entity.TaskAssignment;
import com.wake.platform.enums.DeliveryStatus;
import com.wake.platform.enums.TaskStatus;
import com.wake.platform.enums.UserRole;
import com.wake.platform.mapper.TaskAssignmentMapper;
import com.wake.platform.mapper.TaskMapper;
import com.wake.platform.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskMapper taskMapper;

    @Mock
    private TaskAssignmentMapper assignmentMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private TaskService taskService;

    @Test
    void acceptAssignsFreelancerAndMovesTaskToInProgress() {
        Task task = buildTask(10L, 101L, TaskStatus.OPEN);
        when(taskMapper.selectOneById(10L)).thenReturn(task);
        when(assignmentMapper.findByTaskId(10L)).thenReturn(null);
        when(currentUserService.currentUserId()).thenReturn(202L);

        taskService.accept(10L);

        assertThat(task.getFreelancerId()).isEqualTo(202L);
        assertThat(task.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
        verify(currentUserService).requireRole(UserRole.FREELANCER);
        verify(assignmentMapper).insert(any(TaskAssignment.class));
        verify(taskMapper).update(task);
    }

    @Test
    void acceptRejectsNonOpenTask() {
        when(taskMapper.selectOneById(10L)).thenReturn(buildTask(10L, 101L, TaskStatus.CLOSED));

        assertThatThrownBy(() -> taskService.accept(10L))
                .isInstanceOf(BizException.class)
                .hasMessage("任务不可承接");
    }

    @Test
    void deliverRejectsWrongFreelancer() {
        Task task = buildTask(10L, 101L, TaskStatus.IN_PROGRESS);
        TaskAssignment assignment = new TaskAssignment();
        assignment.setTaskId(10L);
        assignment.setFreelancerId(202L);
        when(taskMapper.selectOneById(10L)).thenReturn(task);
        when(assignmentMapper.findByTaskId(10L)).thenReturn(assignment);
        when(currentUserService.currentUserId()).thenReturn(303L);

        assertThatThrownBy(() -> taskService.deliver(10L, new DeliverTaskRequest("done")))
                .isInstanceOf(BizException.class)
                .hasMessage("只有承接威客可以交付");
    }

    @Test
    void rejectDeliveryAppendsReasonAndMovesTaskBackToInProgress() {
        Task task = buildTask(10L, 101L, TaskStatus.DELIVERED);
        TaskAssignment assignment = new TaskAssignment();
        assignment.setTaskId(10L);
        assignment.setFreelancerId(202L);
        assignment.setDeliveryStatus(DeliveryStatus.DELIVERED);
        assignment.setDeliveryNote("first delivery");
        when(taskMapper.selectOneById(10L)).thenReturn(task);
        when(assignmentMapper.findByTaskId(10L)).thenReturn(assignment);
        when(currentUserService.currentUserId()).thenReturn(101L);

        taskService.rejectDelivery(10L, new com.wake.platform.dto.RejectDeliveryRequest("need changes"));

        assertThat(task.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
        assertThat(assignment.getDeliveryStatus()).isEqualTo(DeliveryStatus.NOT_DELIVERED);
        assertThat(assignment.getDeliveryNote()).contains("拒绝原因：need changes");
        verify(taskMapper).update(task);
        verify(assignmentMapper).update(assignment);
    }

    private Task buildTask(Long id, Long employerId, TaskStatus status) {
        Task task = new Task();
        task.setId(id);
        task.setEmployerId(employerId);
        task.setStatus(status);
        task.setTitle("TEST_KEEP_TASK");
        return task;
    }
}
