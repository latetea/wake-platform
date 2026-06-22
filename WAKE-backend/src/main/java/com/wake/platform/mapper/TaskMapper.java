package com.wake.platform.mapper;

import com.mybatisflex.core.BaseMapper;
import com.wake.platform.entity.Task;
import com.wake.platform.enums.TaskStatus;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Mapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface TaskMapper extends BaseMapper<Task> {
    @Select("select count(*) from tasks where status = #{status}")
    long countByStatus(TaskStatus status);

    @Select("select count(*) from tasks")
    long countAll();

    @Select("""
            <script>
            select * from tasks
            <where>
              <if test="title != null and title != ''">and title ilike concat('%', #{title}, '%')</if>
              <if test="status != null">and status = #{status}</if>
              <if test="employerId != null">and employer_id = #{employerId}</if>
              <if test="freelancerId != null">and freelancer_id = #{freelancerId}</if>
              <if test="startDate != null">and published_at &gt;= #{startDate}</if>
              <if test="endDate != null">and published_at &lt; #{endDate}</if>
              <if test="minBudget != null">and budget &gt;= #{minBudget}</if>
              <if test="maxBudget != null">and budget &lt;= #{maxBudget}</if>
            </where>
            order by published_at desc, id desc
            limit #{limit} offset #{offset}
            </script>
            """)
    List<Task> search(@Param("title") String title, @Param("status") TaskStatus status,
                      @Param("employerId") Long employerId, @Param("freelancerId") Long freelancerId,
                      @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate,
                      @Param("minBudget") BigDecimal minBudget, @Param("maxBudget") BigDecimal maxBudget,
                      @Param("limit") int limit, @Param("offset") long offset);

    @Select("""
            <script>
            select count(*) from tasks
            <where>
              <if test="title != null and title != ''">and title ilike concat('%', #{title}, '%')</if>
              <if test="status != null">and status = #{status}</if>
              <if test="employerId != null">and employer_id = #{employerId}</if>
              <if test="freelancerId != null">and freelancer_id = #{freelancerId}</if>
              <if test="startDate != null">and published_at &gt;= #{startDate}</if>
              <if test="endDate != null">and published_at &lt; #{endDate}</if>
              <if test="minBudget != null">and budget &gt;= #{minBudget}</if>
              <if test="maxBudget != null">and budget &lt;= #{maxBudget}</if>
            </where>
            </script>
            """)
    long countSearch(@Param("title") String title, @Param("status") TaskStatus status,
                     @Param("employerId") Long employerId, @Param("freelancerId") Long freelancerId,
                     @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate,
                     @Param("minBudget") BigDecimal minBudget, @Param("maxBudget") BigDecimal maxBudget);
}
