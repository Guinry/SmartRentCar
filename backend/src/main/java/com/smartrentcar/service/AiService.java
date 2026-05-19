package com.smartrentcar.service;

import com.smartrentcar.config.AiProperties;
import com.smartrentcar.domain.entity.AiChatRecord;
import com.smartrentcar.dto.ai.AiChatResponse;
import com.smartrentcar.dto.ai.AiRecommendRequest;
import com.smartrentcar.dto.ai.AiRecommendResponse;
import com.smartrentcar.dto.ai.AiRecommendation;
import com.smartrentcar.dto.car.CarQuery;
import com.smartrentcar.dto.car.CarView;
import com.smartrentcar.mapper.AiChatRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AiService {
    private final AiProperties properties;
    private final CarService carService;
    private final AiChatRecordMapper chatRecordMapper;

    public AiRecommendResponse recommend(Long userId, AiRecommendRequest request) {
        List<CarView> cars = carService.list(toQuery(request));
        if (cars.isEmpty() && StringUtils.hasText(request.getCity())) {
            CarQuery relaxedQuery = toQuery(request);
            relaxedQuery.setCity(null);
            cars = carService.list(relaxedQuery);
        }
        if (cars.isEmpty() && request.getBudget() != null) {
            CarQuery relaxedQuery = toQuery(request);
            relaxedQuery.setCity(null);
            relaxedQuery.setMaxPrice(null);
            cars = carService.list(relaxedQuery);
        }
        List<AiRecommendation> recommendations = cars.stream()
                .map(car -> new AiRecommendation(car, score(car, request), reason(car, request)))
                .sorted(Comparator.comparing(AiRecommendation::score).reversed())
                .limit(5)
                .toList();
        String summary = StringUtils.hasText(properties.getApiKey())
                ? callLlmSummary(request, recommendations)
                : "已根据预算、人数、城市、出行场景和车辆标签进行本地规则评分。";
        saveRecord(userId, describe(request), summary, "RECOMMEND");
        return new AiRecommendResponse(StringUtils.hasText(properties.getApiKey()) ? "LLM_WITH_RULE_FALLBACK" : "RULE_BASED", summary, recommendations);
    }

    public AiChatResponse chat(Long userId, String message) {
        String answer;
        String mode;
        if (StringUtils.hasText(properties.getApiKey())) {
            mode = "LLM";
            answer = callLlmChat(message);
        } else {
            mode = "RULE_BASED";
            answer = localChat(message);
        }
        saveRecord(userId, message, answer, "CHAT");
        return new AiChatResponse(mode, answer);
    }

    private CarQuery toQuery(AiRecommendRequest request) {
        CarQuery query = new CarQuery();
        query.setCity(request.getCity());
        query.setMaxPrice(request.getBudget());
        if (request.getPassengers() != null && request.getPassengers() >= 6) {
            query.setCarType("MPV");
        }
        return query;
    }

    private int score(CarView car, AiRecommendRequest request) {
        int score = 60;
        String text = ((request.getScene() == null ? "" : request.getScene()) + " " + (request.getPreference() == null ? "" : request.getPreference())).toLowerCase(Locale.ROOT);
        String tags = (car.getTags() == null ? "" : car.getTags()).toLowerCase(Locale.ROOT);
        if (request.getBudget() != null && car.getDailyPrice().compareTo(request.getBudget()) <= 0) {
            score += 12;
        }
        if (request.getPassengers() != null && car.getSeats() >= request.getPassengers()) {
            score += 10;
        }
        if (text.contains("商务") && (tags.contains("商务") || "MPV".equalsIgnoreCase(car.getCarType()))) {
            score += 12;
        }
        if ((text.contains("家庭") || text.contains("亲子")) && car.getSeats() >= 5) {
            score += 10;
        }
        if ((text.contains("省油") || text.contains("新能源") || text.contains("电")) && car.getEnergyType().contains("新能源")) {
            score += 12;
        }
        if (text.contains("豪华") && (tags.contains("豪华") || car.getDailyPrice().compareTo(BigDecimal.valueOf(500)) > 0)) {
            score += 8;
        }
        if (car.getRating() != null && car.getRating() >= 4.5) {
            score += 6;
        }
        return Math.min(100, score);
    }

    private String reason(CarView car, AiRecommendRequest request) {
        return car.getBrand() + " " + car.getModel() + "适合" +
                (StringUtils.hasText(request.getScene()) ? request.getScene() : "当前出行") +
                "，" + car.getSeats() + "座，日租金" + car.getDailyPrice() +
                "元，标签包含：" + (StringUtils.hasText(car.getTags()) ? car.getTags() : "舒适、易用") + "。";
    }

    private String callLlmSummary(AiRecommendRequest request, List<AiRecommendation> recommendations) {
        try {
            RestClient restClient = RestClient.builder()
                    .baseUrl(properties.getBaseUrl())
                    .defaultHeader("Authorization", "Bearer " + properties.getApiKey())
                    .build();
            Map<String, Object> body = Map.of(
                    "model", properties.getModel(),
                    "messages", List.of(
                            Map.of("role", "system", "content", "你是汽车租赁平台的智能选车助手，用中文简洁给出推荐总结。"),
                            Map.of("role", "user", "content", "用户需求：" + describe(request) + "；候选车辆：" + recommendations)
                    )
            );
            Map<?, ?> response = restClient.post().uri("/chat/completions").body(body).retrieve().body(Map.class);
            if (response != null && response.get("choices") instanceof List<?> choices && !choices.isEmpty()) {
                Object message = ((Map<?, ?>) choices.get(0)).get("message");
                if (message instanceof Map<?, ?> messageMap && messageMap.get("content") != null) {
                    return messageMap.get("content").toString();
                }
            }
        } catch (Exception ignored) {
        }
        return "大模型暂不可用，已使用本地规则生成推荐。";
    }

    private String callLlmChat(String message) {
        try {
            RestClient restClient = RestClient.builder()
                    .baseUrl(properties.getBaseUrl())
                    .defaultHeader("Authorization", "Bearer " + properties.getApiKey())
                    .build();
            Map<String, Object> body = Map.of(
                    "model", properties.getModel(),
                    "messages", List.of(
                            Map.of("role", "system", "content", "你是汽车租赁平台客服，回答租车流程、车型选择、支付退款和用车注意事项。"),
                            Map.of("role", "user", "content", message)
                    )
            );
            Map<?, ?> response = restClient.post().uri("/chat/completions").body(body).retrieve().body(Map.class);
            if (response != null && response.get("choices") instanceof List<?> choices && !choices.isEmpty()) {
                Object llmMessage = ((Map<?, ?>) choices.get(0)).get("message");
                if (llmMessage instanceof Map<?, ?> messageMap && messageMap.get("content") != null) {
                    return messageMap.get("content").toString();
                }
            }
        } catch (Exception ignored) {
        }
        return localChat(message);
    }

    private String localChat(String message) {
        if (message.contains("退款")) {
            return "已支付或商家确认的订单可在订单中心发起模拟退款，系统会生成退款流水并释放车辆库存。";
        }
        if (message.contains("支付")) {
            return "平台当前采用模拟支付，用户下单后点击支付即可生成支付流水并将订单状态更新为已支付。";
        }
        if (message.contains("推荐") || message.contains("选车")) {
            return "你可以输入预算、人数、城市和出行场景，系统会综合价格、座位数、能源类型和车辆标签推荐车型。";
        }
        return "租车流程为：浏览车辆或使用AI推荐，选择取还车时间，下单并模拟支付，商家确认后即可用车。";
    }

    private void saveRecord(Long userId, String request, String response, String type) {
        AiChatRecord record = new AiChatRecord();
        record.setUserId(userId);
        record.setRequestText(request);
        record.setResponseText(response);
        record.setType(type);
        chatRecordMapper.insert(record);
    }

    private String describe(AiRecommendRequest request) {
        return "预算=" + request.getBudget() +
                "，人数=" + request.getPassengers() +
                "，城市=" + request.getCity() +
                "，场景=" + request.getScene() +
                "，偏好=" + request.getPreference();
    }
}
