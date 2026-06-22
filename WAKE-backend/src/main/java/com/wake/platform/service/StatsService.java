package com.wake.platform.service;

import com.wake.platform.enums.PaymentStatus;
import com.wake.platform.enums.TaskStatus;
import com.wake.platform.enums.UserRole;
import com.wake.platform.mapper.PaymentRecordMapper;
import com.wake.platform.mapper.TaskMapper;
import com.wake.platform.mapper.UserMapper;
import com.wake.platform.vo.StatsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StatsService {

    private final UserMapper userMapper;
    private final TaskMapper taskMapper;
    private final PaymentRecordMapper paymentRecordMapper;

    public StatsVO platformStats() {
        return new StatsVO(
                userMapper.countAll(),
                userMapper.countByRole(UserRole.EMPLOYER),
                userMapper.countByRole(UserRole.FREELANCER),
                taskMapper.countAll(),
                taskMapper.countByStatus(TaskStatus.OPEN),
                taskMapper.countByStatus(TaskStatus.IN_PROGRESS),
                taskMapper.countByStatus(TaskStatus.COMPLETED),
                taskMapper.countByStatus(TaskStatus.CLOSED),
                paymentRecordMapper.sumPaidAmount(),
                paymentRecordMapper.countByStatus(PaymentStatus.PAID),
                paymentRecordMapper.countByStatus(PaymentStatus.REFUNDED)
        );
    }
}
