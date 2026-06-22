package com.wake.platform.service;

import com.wake.platform.common.BizException;
import com.wake.platform.common.PageResponse;
import com.wake.platform.dto.CloseTaskRequest;
import com.wake.platform.dto.DeliverTaskRequest;
import com.wake.platform.dto.RejectDeliveryRequest;
import com.wake.platform.dto.TaskCreateRequest;
import com.wake.platform.dto.TaskQueryRequest;
import com.wake.platform.dto.TaskUpdateRequest;
import com.wake.platform.entity.Task;
import com.wake.platform.entity.TaskAssignment;
import com.wake.platform.entity.User;
import com.wake.platform.enums.DeliveryStatus;
import com.wake.platform.enums.TaskStatus;
import com.wake.platform.enums.UserRole;
import com.wake.platform.mapper.TaskAssignmentMapper;
import com.wake.platform.mapper.TaskMapper;
import com.wake.platform.mapper.UserMapper;
import com.wake.platform.vo.AssignmentVO;
import com.wake.platform.vo.TaskVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskMapper taskMapper;
    private final TaskAssignmentMapper assignmentMapper;
    private final UserMapper userMapper;
    private final CurrentUserService currentUserService;

    @Transactional
    public TaskVO create(TaskCreateRequest request) {
        currentUserService.requireRole(UserRole.EMPLOYER);
        Task task = new Task();
        task.setEmployerId(currentUserService.currentUserId());
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setBudget(request.budget());
        task.setStatus(TaskStatus.OPEN);
        task.setPublishedAt(LocalDateTime.now());
        taskMapper.insert(task);
        return toTaskVO(task);
    }

    @Transactional
    public TaskVO update(Long id, TaskUpdateRequest request) {
        Task task = requireTask(id);
        requireEmployerOwner(task);
        if (task.getStatus() != TaskStatus.OPEN) {
            throw BizException.badRequest("只有待承接任务可以修改");
        }
        if (StringUtils.hasText(request.title())) {
            task.setTitle(request.title());
        }
        if (StringUtils.hasText(request.description())) {
            task.setDescription(request.description());
        }
        if (request.budget() != null) {
            task.setBudget(request.budget());
        }
        taskMapper.update(task);
        return toTaskVO(task);
    }

    @Transactional
    public TaskVO close(Long id, CloseTaskRequest request) {
        Task task = requireTask(id);
        requireEmployerOwner(task);
        if (task.getStatus() == TaskStatus.COMPLETED) {
            throw BizException.badRequest("已完成任务不能关闭");
        }
        task.setStatus(TaskStatus.CLOSED);
        task.setClosedAt(LocalDateTime.now());
        task.setCloseReason(request.reason());
        taskMapper.update(task);
        return toTaskVO(task);
    }

    public TaskVO detail(Long id) {
        return toTaskVO(requireTask(id));
    }

    public PageResponse<TaskVO> search(TaskQueryRequest request, Long employerId, Long freelancerId) {
        LocalDateTime start = request.startDate() == null ? null : request.startDate().atStartOfDay();
        LocalDateTime end = request.endDate() == null ? null : request.endDate().plusDays(1).atStartOfDay();
        int pageNum = request.safePageNum();
        int pageSize = request.safePageSize();
        long offset = (long) (pageNum - 1) * pageSize;
        return new PageResponse<>(
                taskMapper.search(request.title(), request.status(), employerId, freelancerId, start, end,
                        request.minBudget(), request.maxBudget(), pageSize, offset)
                        .stream().map(this::toTaskVO).toList(),
                taskMapper.countSearch(request.title(), request.status(), employerId, freelancerId, start, end,
                        request.minBudget(), request.maxBudget()),
                pageNum,
                pageSize
        );
    }

    @Transactional
    public AssignmentVO accept(Long taskId) {
        currentUserService.requireRole(UserRole.FREELANCER);
        Task task = requireTask(taskId);
        if (task.getStatus() != TaskStatus.OPEN) {
            throw BizException.badRequest("任务不可承接");
        }
        if (assignmentMapper.findByTaskId(taskId) != null) {
            throw BizException.badRequest("任务已被承接");
        }
        Long freelancerId = currentUserService.currentUserId();
        TaskAssignment assignment = new TaskAssignment();
        assignment.setTaskId(taskId);
        assignment.setFreelancerId(freelancerId);
        assignment.setAcceptedAt(LocalDateTime.now());
        assignment.setDeliveryStatus(DeliveryStatus.NOT_DELIVERED);
        assignmentMapper.insert(assignment);

        task.setFreelancerId(freelancerId);
        task.setStatus(TaskStatus.IN_PROGRESS);
        taskMapper.update(task);
        return AssignmentVO.from(assignment);
    }

    @Transactional
    public AssignmentVO deliver(Long taskId, DeliverTaskRequest request) {
        Task task = requireTask(taskId);
        TaskAssignment assignment = requireAssignment(taskId);
        if (!assignment.getFreelancerId().equals(currentUserService.currentUserId())) {
            throw BizException.forbidden("只有承接威客可以交付");
        }
        if (task.getStatus() != TaskStatus.IN_PROGRESS) {
            throw BizException.badRequest("当前任务不能交付");
        }
        assignment.setDeliveredAt(LocalDateTime.now());
        assignment.setDeliveryStatus(DeliveryStatus.DELIVERED);
        assignment.setDeliveryNote(request.deliveryNote());
        assignmentMapper.update(assignment);
        task.setStatus(TaskStatus.DELIVERED);
        taskMapper.update(task);
        return AssignmentVO.from(assignment);
    }

    @Transactional
    public AssignmentVO confirmDelivery(Long taskId) {
        Task task = requireTask(taskId);
        requireEmployerOwner(task);
        TaskAssignment assignment = requireAssignment(taskId);
        if (task.getStatus() != TaskStatus.DELIVERED) {
            throw BizException.badRequest("任务尚未交付");
        }
        assignment.setDeliveryStatus(DeliveryStatus.CONFIRMED);
        assignmentMapper.update(assignment);
        task.setStatus(TaskStatus.COMPLETED);
        taskMapper.update(task);
        return AssignmentVO.from(assignment);
    }

    @Transactional
    public AssignmentVO rejectDelivery(Long taskId, RejectDeliveryRequest request) {
        Task task = requireTask(taskId);
        requireEmployerOwner(task);
        TaskAssignment assignment = requireAssignment(taskId);
        if (task.getStatus() != TaskStatus.DELIVERED) {
            throw BizException.badRequest("任务尚未交付");
        }
        assignment.setDeliveryStatus(DeliveryStatus.NOT_DELIVERED);
        assignment.setDeliveryNote(assignment.getDeliveryNote() + "\n拒绝原因：" + request.reason());
        assignmentMapper.update(assignment);
        task.setStatus(TaskStatus.IN_PROGRESS);
        taskMapper.update(task);
        return AssignmentVO.from(assignment);
    }

    public PageResponse<AssignmentVO> searchAssignments(Long taskId, Long freelancerId, int pageNum, int pageSize) {
        int safePageNum = Math.max(pageNum, 1);
        int safePageSize = Math.min(Math.max(pageSize, 1), 100);
        long offset = (long) (safePageNum - 1) * safePageSize;
        return new PageResponse<>(
                assignmentMapper.search(taskId, freelancerId, safePageSize, offset).stream().map(AssignmentVO::from).toList(),
                assignmentMapper.countSearch(taskId, freelancerId),
                safePageNum,
                safePageSize
        );
    }

    public Task requireTask(Long id) {
        Task task = taskMapper.selectOneById(id);
        if (task == null) {
            throw BizException.notFound("任务不存在");
        }
        return task;
    }

    public TaskAssignment requireAssignment(Long taskId) {
        TaskAssignment assignment = assignmentMapper.findByTaskId(taskId);
        if (assignment == null) {
            throw BizException.notFound("承接记录不存在");
        }
        return assignment;
    }

    private TaskVO toTaskVO(Task task) {
        User employer = userMapper.selectOneById(task.getEmployerId());
        User freelancer = task.getFreelancerId() == null ? null : userMapper.selectOneById(task.getFreelancerId());
        return TaskVO.from(task, employer, freelancer);
    }

    private void requireEmployerOwner(Task task) {
        currentUserService.requireRole(UserRole.EMPLOYER);
        if (!task.getEmployerId().equals(currentUserService.currentUserId())) {
            throw BizException.forbidden("只能操作自己的任务");
        }
    }
}
