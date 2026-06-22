package com.wake.platform.mapper;

import com.mybatisflex.core.BaseMapper;
import com.wake.platform.entity.User;
import com.wake.platform.enums.UserRole;
import com.wake.platform.enums.UserStatus;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    @Select("select * from users where username = #{username}")
    User findByUsername(String username);

    @Select("select * from users where email = #{email}")
    User findByEmail(String email);

    @Select("select count(*) from users where role = #{role}")
    long countByRole(UserRole role);

    @Select("select count(*) from users")
    long countAll();

    @Select("""
            <script>
            select * from users
            <where>
              <if test="role != null">and role = #{role}</if>
              <if test="status != null">and status = #{status}</if>
              <if test="keyword != null and keyword != ''">
                and (username ilike concat('%', #{keyword}, '%') or email ilike concat('%', #{keyword}, '%'))
              </if>
            </where>
            order by id desc
            limit #{limit} offset #{offset}
            </script>
            """)
    List<User> search(@Param("role") UserRole role, @Param("status") UserStatus status,
                      @Param("keyword") String keyword, @Param("limit") int limit, @Param("offset") long offset);

    @Select("""
            <script>
            select count(*) from users
            <where>
              <if test="role != null">and role = #{role}</if>
              <if test="status != null">and status = #{status}</if>
              <if test="keyword != null and keyword != ''">
                and (username ilike concat('%', #{keyword}, '%') or email ilike concat('%', #{keyword}, '%'))
              </if>
            </where>
            </script>
            """)
    long countSearch(@Param("role") UserRole role, @Param("status") UserStatus status,
                     @Param("keyword") String keyword);
}
