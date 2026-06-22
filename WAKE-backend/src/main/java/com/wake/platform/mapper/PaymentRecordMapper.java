package com.wake.platform.mapper;

import com.mybatisflex.core.BaseMapper;
import com.wake.platform.entity.PaymentRecord;
import com.wake.platform.enums.PaymentStatus;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Mapper;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface PaymentRecordMapper extends BaseMapper<PaymentRecord> {
    @Select("select * from payment_records where order_no = #{orderNo}")
    PaymentRecord findByOrderNo(String orderNo);

    @Select("select * from payment_records where task_id = #{taskId} and status = 'PAID' limit 1")
    PaymentRecord findPaidByTaskId(Long taskId);

    @Select("""
            select * from payment_records
            where task_id = #{taskId}
              and status in ('PENDING', 'PAID', 'REFUND_PENDING')
            order by id desc
            limit 1
            """)
    PaymentRecord findActiveByTaskId(Long taskId);

    @Select("select coalesce(sum(amount), 0) from payment_records where status = 'PAID'")
    BigDecimal sumPaidAmount();

    @Select("select count(*) from payment_records where status = #{status}")
    long countByStatus(PaymentStatus status);

    @Select("""
            <script>
            select * from payment_records
            <where>
              <if test="taskId != null">and task_id = #{taskId}</if>
              <if test="status != null">and status = #{status}</if>
            </where>
            order by id desc
            limit #{limit} offset #{offset}
            </script>
            """)
    List<PaymentRecord> search(@Param("taskId") Long taskId, @Param("status") PaymentStatus status,
                               @Param("limit") int limit, @Param("offset") long offset);

    @Select("""
            <script>
            select count(*) from payment_records
            <where>
              <if test="taskId != null">and task_id = #{taskId}</if>
              <if test="status != null">and status = #{status}</if>
            </where>
            </script>
            """)
    long countSearch(@Param("taskId") Long taskId, @Param("status") PaymentStatus status);
}
