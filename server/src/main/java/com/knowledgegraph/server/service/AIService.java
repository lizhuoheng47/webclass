package com.knowledgegraph.server.service;

import com.knowledgegraph.server.dto.AIDtos;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AIService {

    @Value("${ai.openai.api-key}")
    private String apiKey;

    public AIDtos.AskResponse ask(AIDtos.AskRequest request) {
        // In a real implementation, this would use RestTemplate to call OpenAI
        // For demonstration purposes, we return a mock "Smart" response if no key is
        // provided

        AIDtos.AskResponse response = new AIDtos.AskResponse();

        if (apiKey == null || apiKey.isEmpty() || apiKey.equals("your-api-key-here")) {
            response.setAnswer("【AI 模拟回复】\n\n针对 **" + request.getContext() + "** 的问题：\"" + request.getQuestion()
                    + "\"\n\n这里是 AI 根据知识点内容生成的回答。在真实环境中，这里会调用 GPT-4 模型进行深度解析。\n\n目前您可以配置 application.yml 中的 api-key 来启用真实模型。");
        } else {
            // Placeholder for real API call
            response.setAnswer("Testing: Real API call not implemented in this demo, but Key is present.");
        }

        return response;
    }
}
