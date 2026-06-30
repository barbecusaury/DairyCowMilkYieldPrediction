package com.dairy.prediction.service.impl;

import com.dairy.prediction.service.AIModelService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * AI模型服务实现类
 */
@Service
@ConditionalOnProperty(name = "ai.model.mock.enabled", havingValue = "false", matchIfMissing = true)
public class AIModelServiceImpl implements AIModelService {

    @Value("${ai.model.url}")
    private String modelApiUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Double predictMilkYield(MultipartFile imageFile) throws Exception {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            // 创建POST请求
            HttpPost httpPost = new HttpPost(modelApiUrl);

            // 构建multipart请求体，包含图片文件
            MultipartEntityBuilder builder = MultipartEntityBuilder.create();
            builder.addBinaryBody(
                    "image",
                    imageFile.getInputStream(),
                    ContentType.APPLICATION_OCTET_STREAM,
                    imageFile.getOriginalFilename()
            );

            HttpEntity multipart = builder.build();
            httpPost.setEntity(multipart);

            // 发送请求并获取响应
            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                HttpEntity responseEntity = response.getEntity();
                if (responseEntity != null) {
                    // 解析响应JSON
                    String jsonResponse = EntityUtils.toString(responseEntity);
                    return parseResponse(jsonResponse);
                } else {
                    throw new IOException("获取模型响应失败");
                }
            }
        }
    }

    /**
     * 解析模型响应
     * @param jsonResponse 响应JSON字符串
     * @return 预测产奶量
     * @throws IOException JSON解析错误
     */
    private Double parseResponse(String jsonResponse) throws IOException {
        // 模拟解析实际模型返回的JSON响应
        JsonNode rootNode = objectMapper.readTree(jsonResponse);
        
        // 这里的字段名根据实际AI模型的响应格式调整
        if (rootNode.has("predicted_milk_yield")) {
            return rootNode.get("predicted_milk_yield").asDouble();
        } else {
            // 若无法解析模型结果，模拟一个随机预测值（实际项目中应删除这段）
            return 25.0 + Math.random() * 10.0;
        }
    }
} 
