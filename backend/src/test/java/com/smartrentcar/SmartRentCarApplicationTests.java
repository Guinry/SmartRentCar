package com.smartrentcar;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Map;

import static org.hamcrest.Matchers.greaterThan;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SmartRentCarApplicationTests {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void homeSearchRecommendAndPayOrder() throws Exception {
        String token = login("user", "demo123456");

        mockMvc.perform(get("/api/home/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.serviceProducts.length()", greaterThan(0)))
                .andExpect(jsonPath("$.data.popularCars.length()", greaterThan(0)))
                .andExpect(jsonPath("$.data.stores.length()", greaterThan(0)));

        String carsJson = mockMvc.perform(get("/api/cars").param("city", "上海"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()", greaterThan(0)))
                .andReturn()
                .getResponse()
                .getContentAsString();
        long carId = objectMapper.readTree(carsJson).path("data").get(0).path("id").asLong();

        mockMvc.perform(post("/api/ai/recommend")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "budget", 500,
                                "passengers", 4,
                                "city", "上海",
                                "scene", "家庭周末自驾",
                                "preference", "空间宽敞省油"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.recommendations.length()", greaterThan(0)));

        String orderJson = mockMvc.perform(post("/api/orders")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "carId", carId,
                                "startTime", LocalDateTime.now().plusDays(1).withNano(0).toString(),
                                "endTime", LocalDateTime.now().plusDays(3).withNano(0).toString(),
                                "pickupCity", "上海",
                                "pickupAddress", "上海市浦东新区世纪大道 100 号",
                                "returnAddress", "上海市浦东新区世纪大道 100 号",
                                "protectionPlan", "基础保障"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PENDING_PAYMENT"))
                .andReturn()
                .getResponse()
                .getContentAsString();
        long orderId = objectMapper.readTree(orderJson).path("data").path("id").asLong();

        mockMvc.perform(post("/api/orders/" + orderId + "/pay")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PAID"));
    }

    @Test
    void merchantCanConfirmPaidOrder() throws Exception {
        String userToken = login("user", "demo123456");
        String merchantToken = login("merchant", "demo123456");

        String carsJson = mockMvc.perform(get("/api/cars"))
                .andReturn()
                .getResponse()
                .getContentAsString();
        long carId = objectMapper.readTree(carsJson).path("data").get(0).path("id").asLong();

        String orderJson = mockMvc.perform(post("/api/orders")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "carId", carId,
                                "startTime", LocalDateTime.now().plusDays(4).withNano(0).toString(),
                                "endTime", LocalDateTime.now().plusDays(5).withNano(0).toString()
                        ))))
                .andReturn()
                .getResponse()
                .getContentAsString();
        long orderId = objectMapper.readTree(orderJson).path("data").path("id").asLong();

        mockMvc.perform(post("/api/orders/" + orderId + "/pay")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/merchant/orders/" + orderId + "/status")
                        .header("Authorization", "Bearer " + merchantToken)
                        .param("status", "CONFIRMED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CONFIRMED"));
    }

    @Test
    void couponServiceRequestAndAdminContentFlow() throws Exception {
        String userToken = login("user", "demo123456");
        String merchantToken = login("merchant", "demo123456");
        String adminToken = login("admin", "admin123456");

        String couponsJson = mockMvc.perform(get("/api/coupons"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()", greaterThan(0)))
                .andReturn()
                .getResponse()
                .getContentAsString();
        long couponId = objectMapper.readTree(couponsJson).path("data").get(0).path("id").asLong();

        mockMvc.perform(post("/api/coupons/" + couponId + "/claim")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("UNUSED"));

        String serviceRequestJson = mockMvc.perform(post("/api/service-requests")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "serviceType", "LONG_RENT",
                                "name", "张先生",
                                "phone", "13900000000",
                                "city", "上海",
                                "budget", 5000,
                                "requirements", "需要三个月新能源轿车"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("OPEN"))
                .andReturn()
                .getResponse()
                .getContentAsString();
        long requestId = objectMapper.readTree(serviceRequestJson).path("data").path("id").asLong();

        mockMvc.perform(patch("/api/merchant/service-requests/" + requestId + "/status")
                        .header("Authorization", "Bearer " + merchantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "PROCESSING", "remark", "已联系客户"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PROCESSING"));

        mockMvc.perform(post("/api/admin/faqs")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("question", "测试问题", "answer", "测试答案"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.question").value("测试问题"));

        mockMvc.perform(get("/api/admin/users").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()", greaterThan(0)));
        mockMvc.perform(get("/api/admin/merchants").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()", greaterThan(0)));
        mockMvc.perform(get("/api/admin/cars").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()", greaterThan(0)));
        mockMvc.perform(get("/api/admin/orders").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/admin/service-requests").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/admin/coupons").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()", greaterThan(0)));
        mockMvc.perform(get("/api/admin/articles").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()", greaterThan(0)));
        mockMvc.perform(get("/api/admin/faqs").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()", greaterThan(0)));
        mockMvc.perform(get("/api/admin/service-products").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()", greaterThan(0)));
    }

    private String login(String username, String password) throws Exception {
        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("username", username, "password", password))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.token").exists())
                .andReturn()
                .getResponse()
                .getContentAsString();
        JsonNode root = objectMapper.readTree(response);
        return root.path("data").path("token").asText();
    }
}
