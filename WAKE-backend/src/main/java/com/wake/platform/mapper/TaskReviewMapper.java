package com.wake.platform.mapper;

import com.mybatisflex.core.BaseMapper;
import com.wake.platform.entity.TaskReview;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface TaskReviewMapper extends BaseMapper<TaskReview> {
    @Select("select * from task_reviews where task_id = #{taskId} and reviewer_id = #{reviewerId}")
    TaskReview findByTaskAndReviewer(@Param("taskId") Long taskId, @Param("reviewerId") Long reviewerId);

    @Select("""
            <script>
            select * from task_reviews
            <where>
              <if test="taskId != null">and task_id = #{taskId}</if>
              <if test="reviewerId != null">and reviewer_id = #{reviewerId}</if>
              <if test="revieweeId != null">and reviewee_id = #{revieweeId}</if>
            </where>
            order by reviewed_at desc, id desc
            limit #{limit} offset #{offset}
            </script>
            """)
    List<TaskReview> search(@Param("taskId") Long taskId, @Param("reviewerId") Long reviewerId,
                            @Param("revieweeId") Long revieweeId, @Param("limit") int limit,
                            @Param("offset") long offset);

    @Select("""
            <script>
            select count(*) from task_reviews
            <where>
              <if test="taskId != null">and task_id = #{taskId}</if>
              <if test="reviewerId != null">and reviewer_id = #{reviewerId}</if>
              <if test="revieweeId != null">and reviewee_id = #{revieweeId}</if>
            </where>
            </script>
            """)
    long countSearch(@Param("taskId") Long taskId, @Param("reviewerId") Long reviewerId,
                     @Param("revieweeId") Long revieweeId);
}
