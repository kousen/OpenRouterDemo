package com.kousenit.openrouterdemo;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.models.Model;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;

import java.util.List;

public class OpenRouterModels {
    private static final String BASE_URL = "https://openrouter.ai/api/v1";
    private static final String API_KEY = System.getenv("OPENROUTER_API_KEY");
    private static final OpenAIClient client = OpenAIOkHttpClient.builder()
                .baseUrl(BASE_URL)
                .apiKey(API_KEY)
                .build();

    public static List<Model> chatModels() {
        return client.models()
                .list()
                .data();
    }

    public static ChatModel createModel(String modelSlug) {
        return OpenAiChatModel.builder()
                .options(OpenAiChatOptions.builder()
                        .baseUrl(BASE_URL)
                        .apiKey(API_KEY)
                        .model(modelSlug)
                        .build())
                .build();
    }
}
