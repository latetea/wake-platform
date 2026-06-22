package com.wake.platform.support;

import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;

@Component
@Profile("full-test")
public class FullTestDataManager {

    public static final String USER_PREFIX = "testkeep_";
    public static final String TASK_PREFIX = "TEST_KEEP_";
    public static final String ORDER_PREFIX = "TEST_KEEP_ORDER_";
    public static final String DEFAULT_PASSWORD = "Test123456";

    private final JdbcTemplate jdbcTemplate;
    private final DataSource dataSource;
    private final PasswordEncoder passwordEncoder;

    public FullTestDataManager(JdbcTemplate jdbcTemplate, DataSource dataSource, PasswordEncoder passwordEncoder) {
        this.jdbcTemplate = jdbcTemplate;
        this.dataSource = dataSource;
        this.passwordEncoder = passwordEncoder;
    }

    public synchronized Fixture resetAndSeed() {
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator(new ClassPathResource("db/schema.sql"));
        populator.execute(dataSource);
        cleanup();

        long adminId = insertUser(USER_PREFIX + "admin", USER_PREFIX + "admin@test.local", "13800000001", "ADMIN",
                "ENABLED");
        long employerId = insertUser(USER_PREFIX + "employer", USER_PREFIX + "employer@test.local", "13800000002",
                "EMPLOYER", "ENABLED");
        long freelancerId = insertUser(USER_PREFIX + "freelancer", USER_PREFIX + "freelancer@test.local", "13800000003",
                "FREELANCER", "ENABLED");
        long disabledId = insertUser(USER_PREFIX + "disabled", USER_PREFIX + "disabled@test.local", "13800000004",
                "FREELANCER", "DISABLED");

        long openTaskId = insertTask(employerId, null, TASK_PREFIX + "OPEN_TASK", "Seed open task",
                new BigDecimal("100.00"), "OPEN");
        long inProgressTaskId = insertTask(employerId, freelancerId, TASK_PREFIX + "IN_PROGRESS_TASK",
                "Seed in-progress task", new BigDecimal("120.00"), "IN_PROGRESS");
        insertAssignment(inProgressTaskId, freelancerId, "NOT_DELIVERED", "in progress");

        long deliveredTaskId = insertTask(employerId, freelancerId, TASK_PREFIX + "DELIVERED_TASK",
                "Seed delivered task", new BigDecimal("140.00"), "DELIVERED");
        insertAssignment(deliveredTaskId, freelancerId, "DELIVERED", "delivered");

        long completedTaskId = insertTask(employerId, freelancerId, TASK_PREFIX + "COMPLETED_TASK",
                "Seed completed task", new BigDecimal("160.00"), "COMPLETED");
        insertAssignment(completedTaskId, freelancerId, "CONFIRMED", "confirmed");

        long paidTaskId = insertTask(employerId, freelancerId, TASK_PREFIX + "PAID_TASK", "Seed paid task",
                new BigDecimal("180.00"), "COMPLETED");
        insertAssignment(paidTaskId, freelancerId, "CONFIRMED", "paid");
        long paidPaymentId = insertPayment(paidTaskId, employerId, freelancerId, ORDER_PREFIX + "PAID_TASK",
                new BigDecimal("180.00"), "PAID", "ALIPAY-SEED");

        long closedTaskId = insertTask(employerId, null, TASK_PREFIX + "CLOSED_TASK", "Seed closed task",
                new BigDecimal("80.00"), "CLOSED");
        jdbcTemplate.update("update tasks set close_reason = ? where id = ?", "seed close reason", closedTaskId);

        return new Fixture(
                adminId,
                employerId,
                freelancerId,
                disabledId,
                openTaskId,
                inProgressTaskId,
                deliveredTaskId,
                completedTaskId,
                paidTaskId,
                paidPaymentId,
                closedTaskId
        );
    }

    private void cleanup() {
        jdbcTemplate.update("delete from payment_records where order_no like ? or order_no like ?", ORDER_PREFIX + "%", "WAKE%");
        jdbcTemplate.update("delete from task_reviews where content like ?", TASK_PREFIX + "%");
        jdbcTemplate.update("delete from task_assignments where task_id in (select id from tasks where title like ?)",
                TASK_PREFIX + "%");
        jdbcTemplate.update("delete from tasks where title like ?", TASK_PREFIX + "%");
        jdbcTemplate.update("delete from users where username like ?", USER_PREFIX + "%");
    }

    private long insertUser(String username, String email, String phone, String role, String status) {
        return jdbcTemplate.queryForObject("""
                insert into users (username, password_hash, email, phone, role, status)
                values (?, ?, ?, ?, ?, ?)
                returning id
                """, Long.class, username, passwordEncoder.encode(DEFAULT_PASSWORD), email, phone, role, status);
    }

    private long insertTask(Long employerId, Long freelancerId, String title, String description,
                            BigDecimal budget, String status) {
        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        return jdbcTemplate.queryForObject("""
                insert into tasks (employer_id, freelancer_id, title, description, budget, status, published_at, closed_at, close_reason)
                values (?, ?, ?, ?, ?, ?, ?, ?, ?)
                returning id
                """, Long.class, employerId, freelancerId, title, description, budget, status, now,
                "CLOSED".equals(status) ? now : null, null);
    }

    private void insertAssignment(Long taskId, Long freelancerId, String deliveryStatus, String deliveryNote) {
        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        Timestamp deliveredAt = "NOT_DELIVERED".equals(deliveryStatus) ? null : now;
        jdbcTemplate.update("""
                insert into task_assignments (task_id, freelancer_id, accepted_at, delivered_at, delivery_status, delivery_note)
                values (?, ?, ?, ?, ?, ?)
                """, taskId, freelancerId, now, deliveredAt, deliveryStatus, deliveryNote);
    }

    private long insertPayment(Long taskId, Long employerId, Long freelancerId, String orderNo, BigDecimal amount,
                               String status, String tradeNo) {
        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        return jdbcTemplate.queryForObject("""
                insert into payment_records (task_id, employer_id, freelancer_id, order_no, alipay_trade_no, amount, status, paid_at)
                values (?, ?, ?, ?, ?, ?, ?, ?)
                returning id
                """, Long.class, taskId, employerId, freelancerId, orderNo, tradeNo, amount, status, now);
    }

    public record Fixture(
            long adminId,
            long employerId,
            long freelancerId,
            long disabledId,
            long openTaskId,
            long inProgressTaskId,
            long deliveredTaskId,
            long completedTaskId,
            long paidTaskId,
            long paidPaymentId,
            long closedTaskId
    ) {
    }
}
