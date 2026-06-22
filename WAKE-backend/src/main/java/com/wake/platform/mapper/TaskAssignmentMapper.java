package com.wake.platform.mapper;

import com.mybatisflex.core.BaseMapper;
import com.wake.platform.entity.TaskAssignment;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface TaskAssignmentMapper extends BaseMapper<TaskAssignment> {
    @Select("select * from task_assignments where task_id = #{taskId}")
    TaskAssignment findByTaskId(Long taskId);

    @Select("""
            <script>
            select * from task_assignments
            <where>
              <if test="taskId != null">and task_id = #{taskId}</if>
              <if test="freelancerId != null">and freelancer_id = #{freelancerId}</if>
            </where>
            order by id desc
            limit #{limit} offset #{offset}
            </script>
            """)
    List<TaskAssignment> search(@Param("taskId") Long taskId, @Param("freelancerId") Long freelancerId,
                                @Param("limit") int limit, @Param("offset") long offset);

    @Select("""
            <script>
            select count(*) from task_assignments
            <where>
              <if test="taskId != null">and task_id = #{taskId}</if>
              <if test="freelancerId != null">and freelancer_id = #{freelancerId}</if>
            </where>
            </script>
            """)
    long countSearch(@Param("taskId") Long taskId, @Param("freelancerId") Long freelancerId);
}
