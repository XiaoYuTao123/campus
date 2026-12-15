package com.compus.compusplatform.ai.qa;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Component
public class LLMClient {
    private static final Logger log = LoggerFactory.getLogger(LLMClient.class);
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${llm.provider:local}")
    private String provider;

    @Value("${llm.api-key:}")
    private String apiKey;

    @Value("${llm.model:deepseek-chat}")
    private String model;

    public String ask(String question, String kbContext) {
        try {
            ObjectNode body = mapper.createObjectNode();
            body.put("model", model);
            ArrayNode messages = body.putArray("messages");
            ObjectNode sys = messages.addObject();
            sys.put("role", "system");
            sys.put("content", "你是校园生活服务助手，名字叫[小易]。请基于提供的知识库内容回答问题，用中文简洁回答，不超过200字。");
            ObjectNode user = messages.addObject();
            user.put("role", "user");
            user.put("content", "知识库参考：\n" + kbContext + "\n\n用户问题：" + question);
            body.put("max_tokens", 200);
            body.put("temperature", 0.7);

            String url = getUrl();
            var builder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)))
                    .timeout(Duration.ofSeconds(60));
            if (!"local".equals(provider)) {
                builder.header("Authorization", "Bearer " + apiKey);
            }

            HttpResponse<String> response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                log.error("LLM API error {}: {}", response.statusCode(), response.body());
                return "抱歉，AI 服务返回错误(" + response.statusCode() + ")，请检查 API Key 是否正确。";
            }
            return mapper.readTree(response.body()).path("choices").get(0).path("message").path("content").asText();
        } catch (Exception e) {
            log.error("LLM call failed", e);
            return "抱歉，AI 服务暂时不可用（" + e.getMessage() + "）。";
        }
    }

    private String getUrl() {
        return switch (provider) {
            case "deepseek" -> "https://api.deepseek.com/v1/chat/completions";
            case "dashscope" -> "https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions";
            default -> "http://localhost:8080/v1/chat/completions";
        };
    }
}

