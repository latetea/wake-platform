package com.wake.platform;

import com.alipay.api.response.AlipayTradeQueryResponse;
import com.alipay.api.response.AlipayTradeRefundResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.benmanes.caffeine.cache.Cache;
import com.wake.platform.service.AlipayService;
import com.wake.platform.support.FullTestDataManager;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("full-test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class FullPlatformIT {

    private static final String DEFAULT_PASSWORD = FullTestDataManager.DEFAULT_PASSWORD;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private FullTestDataManager dataManager;

    @Autowired
    private Cache<String, String> verificationCodeCache;

    @MockBean
    private JavaMailSender javaMailSender;

    @MockBean
    private AlipayService alipayService;

    private String adminToken;
    private String employerToken;
    private String freelancerToken;
    private String registeredUserToken;
    private Long createdTaskId;
    private Long paymentId;
    private String paymentOrderNo;

    @BeforeAll
    void setUp() throws Exception {
        dataManager.resetAndSeed();
        adminToken = login(FullTestDataManager.USER_PREFIX + "admin", DEFAULT_PASSWORD);
        employerToken = login(FullTestDataManager.USER_PREFIX + "employer", DEFAULT_PASSWORD);
        freelancerToken = login(FullTestDataManager.USER_PREFIX + "freelancer", DEFAULT_PASSWORD);
    }

    @BeforeEach
    void resetExternalStubs() {
        mockAlipayDefaults();
    }

    @Test
    @Order(1)
    void unauthenticatedRequestIsRejected() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401));
    }

    @Test
    @Order(2)
    void disabledUserCannotLogin() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"testkeep_disabled","password":"Test123456"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(403))
                .andExpect(jsonPath("$.message").value("用户已被禁用"));
    }

    @Test
    @Order(3)
    void registerResetPasswordAndLoginFlowWorks() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"testkeep_registered","password":"Test123456","email":"testkeep_registered@test.local","phone":"13800000005","role":"FREELANCER"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("testkeep_registered"));

        registeredUserToken = login("testkeep_registered", "Test123456");
        mockMvc.perform(get("/api/auth/me").header("Authorization", registeredUserToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("testkeep_registered"));

        mockMvc.perform(post("/api/auth/password-reset/code")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"testkeep_registered@test.local"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));

        ArgumentCaptor<SimpleMailMessage> messageCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(javaMailSender, times(1)).send(messageCaptor.capture());
        assertThat(messageCaptor.getValue().getFrom()).isEqualTo("no-reply@example.com");
        String code = verificationCodeCache.getIfPresent("password-reset:testkeep_registered@test.local");
        assertThat(code).isNotBlank();

        mockMvc.perform(post("/api/auth/password-reset")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"testkeep_registered@test.local","code":"%s","newPassword":"Test654321"}
                                """.formatted(code)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));

        registeredUserToken = login("testkeep_registered", "Test654321");
        mockMvc.perform(put("/api/auth/me")
                        .header("Authorization", registeredUserToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"testkeep_registered","email":"testkeep_registered_updated@test.local"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value("testkeep_registered_updated@test.local"));
    }

    @Test
    @Order(4)
    void employerCanCreateAndQueryTask() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/tasks")
                        .header("Authorization", employerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"TEST_KEEP_WORKFLOW_TASK","description":"TEST_KEEP_WORKFLOW_DESC","budget":199.99}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("OPEN"))
                .andReturn();

        createdTaskId = readDataId(result);

        mockMvc.perform(get("/api/tasks/mine/employer")
                        .header("Authorization", employerToken)
                        .param("title", "TEST_KEEP_WORKFLOW_TASK"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records[0].id").value(createdTaskId));
    }

    @Test
    @Order(5)
    void freelancerCanAcceptTaskAndDuplicateAcceptFails() throws Exception {
        mockMvc.perform(post("/api/tasks/{id}/accept", createdTaskId)
                        .header("Authorization", freelancerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.deliveryStatus").value("NOT_DELIVERED"));

        mockMvc.perform(post("/api/tasks/{id}/accept", createdTaskId)
                        .header("Authorization", freelancerToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("任务不可承接"));

        mockMvc.perform(get("/api/assignments/mine")
                        .header("Authorization", freelancerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records.length()").value(org.hamcrest.Matchers.greaterThan(0)));
    }

    @Test
    @Order(6)
    void deliveryCanBeRejectedAndResubmitted() throws Exception {
        mockMvc.perform(post("/api/tasks/{id}/deliver", createdTaskId)
                        .header("Authorization", freelancerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"deliveryNote":"first delivery"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.deliveryStatus").value("DELIVERED"));

        mockMvc.perform(post("/api/tasks/{id}/reject-delivery", createdTaskId)
                        .header("Authorization", employerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"reason":"need revisions"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.deliveryStatus").value("NOT_DELIVERED"));

        mockMvc.perform(post("/api/tasks/{id}/deliver", createdTaskId)
                        .header("Authorization", freelancerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"deliveryNote":"second delivery"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.deliveryStatus").value("DELIVERED"));
    }

    @Test
    @Order(7)
    void employerCanConfirmDelivery() throws Exception {
        mockMvc.perform(post("/api/tasks/{id}/confirm-delivery", createdTaskId)
                        .header("Authorization", employerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.deliveryStatus").value("CONFIRMED"));

        mockMvc.perform(get("/api/tasks/{id}", createdTaskId)
                        .header("Authorization", employerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("COMPLETED"))
                .andExpect(jsonPath("$.data.employerUsername").value("testkeep_employer"))
                .andExpect(jsonPath("$.data.freelancerUsername").value("testkeep_freelancer"))
                .andExpect(jsonPath("$.data.employer.username").value("testkeep_employer"))
                .andExpect(jsonPath("$.data.freelancer.username").value("testkeep_freelancer"));
    }

    @Test
    @Order(8)
    void bothSidesCanReviewButNotTwice() throws Exception {
        mockMvc.perform(post("/api/reviews")
                        .header("Authorization", employerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"taskId":%d,"content":"TEST_KEEP employer review","score":5}
                                """.formatted(createdTaskId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.score").value(5));

        mockMvc.perform(post("/api/reviews")
                        .header("Authorization", freelancerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"taskId":%d,"content":"TEST_KEEP freelancer review","score":4}
                                """.formatted(createdTaskId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.score").value(4));

        mockMvc.perform(post("/api/reviews")
                        .header("Authorization", employerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"taskId":%d,"content":"TEST_KEEP employer review again","score":3}
                                """.formatted(createdTaskId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("该任务已评价"));
    }

    @Test
    @Order(9)
    void paymentLifecycleWorksWithAlipayStub() throws Exception {
        MvcResult paymentResult = mockMvc.perform(post("/api/payments/tasks/{taskId}", createdTaskId)
                        .header("Authorization", employerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.paymentForm").value("<form>stub</form>"))
                .andReturn();

        JsonNode paymentData = readTree(paymentResult).path("data").path("payment");
        paymentId = paymentData.path("id").asLong();
        paymentOrderNo = paymentData.path("orderNo").asText();
        assertThat(paymentOrderNo).startsWith("WAKE");

        mockMvc.perform(post("/api/payments/alipay/notify")
                        .param("out_trade_no", paymentOrderNo)
                        .param("trade_status", "TRADE_SUCCESS")
                        .param("trade_no", "ALIPAY-NOTIFY-001"))
                .andExpect(status().isOk())
                .andExpect(content().string("success"));

        mockMvc.perform(get("/api/payments/{id}", paymentId)
                        .header("Authorization", employerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PAID"));

        mockMvc.perform(post("/api/payments/tasks/{taskId}", createdTaskId)
                        .header("Authorization", employerToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("任务已支付"));

        mockMvc.perform(post("/api/payments/{id}/sync", paymentId)
                        .header("Authorization", employerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PAID"));

        mockMvc.perform(post("/api/payments/{id}/refund", paymentId)
                        .header("Authorization", employerToken)
                        .param("reason", "test refund"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("REFUNDED"));
    }

    @Test
    @Order(10)
    void adminEndpointsReturnSeededAndGeneratedData() throws Exception {
        mockMvc.perform(get("/api/admin/users")
                        .header("Authorization", adminToken)
                        .param("keyword", "testkeep_"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records.length()").value(org.hamcrest.Matchers.greaterThan(0)));

        mockMvc.perform(get("/api/admin/tasks")
                        .header("Authorization", adminToken)
                        .param("title", "TEST_KEEP_"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records.length()").value(org.hamcrest.Matchers.greaterThan(0)));

        mockMvc.perform(get("/api/admin/reviews")
                        .header("Authorization", adminToken)
                        .param("taskId", String.valueOf(createdTaskId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records.length()").value(2))
                .andExpect(jsonPath("$.data.records[0].reviewerUsername").exists())
                .andExpect(jsonPath("$.data.records[0].revieweeUsername").exists())
                .andExpect(jsonPath("$.data.records[0].reviewer.username").exists())
                .andExpect(jsonPath("$.data.records[0].reviewee.username").exists());

        mockMvc.perform(get("/api/admin/payments")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records.length()").value(org.hamcrest.Matchers.greaterThan(0)));

        mockMvc.perform(get("/api/admin/stats")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.userCount").value(org.hamcrest.Matchers.greaterThan(0)))
                .andExpect(jsonPath("$.data.taskCount").value(org.hamcrest.Matchers.greaterThan(0)));
    }

    private void mockAlipayDefaults() {
        when(alipayService.pagePay(anyString(), anyString(), any())).thenReturn("<form>stub</form>");
        when(alipayService.verifyNotify(anyMap())).thenReturn(true);

        AlipayTradeQueryResponse queryResponse = Mockito.mock(AlipayTradeQueryResponse.class);
        when(queryResponse.isSuccess()).thenReturn(true);
        when(queryResponse.getTradeStatus()).thenReturn("TRADE_SUCCESS");
        when(queryResponse.getTradeNo()).thenReturn("ALIPAY-QUERY-001");
        when(alipayService.query(anyString())).thenReturn(queryResponse);

        AlipayTradeRefundResponse refundResponse = Mockito.mock(AlipayTradeRefundResponse.class);
        when(refundResponse.isSuccess()).thenReturn(true);
        when(alipayService.refund(anyString(), any(), anyString())).thenReturn(refundResponse);
    }

    private String login(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"%s","password":"%s"}
                                """.formatted(username, password)))
                .andExpect(status().isOk())
                .andReturn();
        return readTree(result).path("data").path("token").asText();
    }

    private Long readDataId(MvcResult result) throws Exception {
        return readTree(result).path("data").path("id").asLong();
    }

    private JsonNode readTree(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }
}
