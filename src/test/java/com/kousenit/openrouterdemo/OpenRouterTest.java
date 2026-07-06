package com.kousenit.openrouterdemo;

import com.openai.models.models.Model;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class OpenRouterTest {
    private static final Logger logger = LoggerFactory.getLogger(OpenRouterTest.class);

    @Autowired
    private ChatModel chatModel;

    private ChatClient chatClient;

    private static final List<String> validIds = OpenRouterModels.chatModels().stream()
            .map(Model::id)
            .toList();

    @BeforeEach
    void setUp() {
        assertNotNull(chatModel);
        chatClient = ChatClient.builder(chatModel).build();
    }

    @Test
    void listAllModels() {
        assertThat(validIds).isNotEmpty();
        validIds.stream()
                .sorted()
                .forEach(System.out::println);
    }

    @Test
    void listLatestModels() {
        validIds.stream()
                .filter(id -> id.startsWith("~") && id.endsWith("-latest"))
                .forEach(System.out::println);
    }

    @Test
    void testChatModel() {
        var chatResponse = chatClient.prompt()
                //.advisors(new SimpleLoggerAdvisor())
                .user("Write a haiku about Spring Boot and OpenRouter")
                .call()
                .chatResponse();
        assert chatResponse != null;
        System.out.println(chatResponse.getMetadata()
                .getModel());
        System.out.println(Objects.requireNonNull(chatResponse.getResult())
                .getOutput()
                .getText());
    }

    @Test
    void testChatModelWithOptions() {
        ChatResponse response = chatModel.call(
                new Prompt(
                        "Explain quantum computing in simple terms.",
                        OpenAiChatOptions.builder()
                                .model("z-ai/glm-5.2")
                                .build()
                ));
        assertNotNull(response);
        System.out.println(response.getMetadata()
                .getModel());
        System.out.println(Objects.requireNonNull(response.getResult())
                .getOutput()
                .getText());
    }

    @Test
    void testSeveralModels() throws ExecutionException, InterruptedException {
        String prompt = "What is the capital of France?";

        var modelSlugs = List.of(
                "deepseek/deepseek-v4-pro",
                "google/gemini-3.5-flash",
                "minimax/minimax-m3",
                "moonshotai/kimi-k2.7-code",
                "nvidia/nemotron-3-ultra-550b-a55b",
                "qwen/qwen3.7-max",
                "xiaomi/mimo-v2.5-pro",
                "z-ai/glm-5.2"
        );

        assertTrue(validIds.containsAll(modelSlugs), () -> "Some model slugs are not valid: " + modelSlugs);

        var models = modelSlugs.stream().map(OpenRouterModels::createModel).toList();

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var futures = models.stream()
                    .map(model -> executor.submit(() -> callModel(model, prompt)))
                    .toList();

            for (var future : futures) {
                future.get();
            }
        }
    }

    private ChatResponse callModel(ChatModel model, String prompt) {
        var chatClient = ChatClient.create(model);
        ChatResponse response = chatClient.prompt(prompt).call().chatResponse();
        assert response != null;
        String text = Objects.requireNonNull(response.getResult())
                .getOutput().getText();
        assert text != null;
        assertTrue(text.toLowerCase().contains("paris"),
                () -> "Expected 'Paris' in response, got: " + text);
        logger.info("{}: {}", response.getMetadata().getModel(), text);
        return response;
    }

}
