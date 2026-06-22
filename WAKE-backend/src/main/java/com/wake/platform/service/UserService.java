package com.wake.platform.service;

import com.wake.platform.common.BizException;
import com.wake.platform.common.PageResponse;
import com.wake.platform.dto.UserStatusRequest;
import com.wake.platform.entity.User;
import com.wake.platform.enums.UserRole;
import com.wake.platform.enums.UserStatus;
import com.wake.platform.mapper.UserMapper;
import com.wake.platform.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;

    public PageResponse<UserVO> search(UserRole role, UserStatus status, String keyword, int pageNum, int pageSize) {
        int safePageNum = Math.max(pageNum, 1);
        int safePageSize = Math.min(Math.max(pageSize, 1), 100);
        long offset = (long) (safePageNum - 1) * safePageSize;
        return new PageResponse<>(
                userMapper.search(role, status, keyword, safePageSize, offset).stream().map(UserVO::from).toList(),
                userMapper.countSearch(role, status, keyword),
                safePageNum,
                safePageSize
        );
    }

    @Transactional
    public UserVO updateStatus(Long id, UserStatusRequest request) {
        User user = userMapper.selectOneById(id);
        if (user == null) {
            throw BizException.notFound("用户不存在");
        }
        user.setStatus(request.status());
        userMapper.update(user);
        return UserVO.from(user);
    }
}
