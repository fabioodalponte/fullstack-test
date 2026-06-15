package com.fsl.quizapp.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fsl.quizapp.dto.QuestionDto;
import com.fsl.quizapp.dto.QuizDetailDto;
import com.fsl.quizapp.service.QuizService;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class NotificationFailureAcceptanceTest {
    private static final String FAILURE_EMAIL = "test-fail-notification@example.com";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private QuizService quizService;

    @Test
    @DisplayName("Submission succeeds, attempt completes, and notification stores FAILED when mocked email fails")
    void submissionSucceedsEvenWhenNotificationFails() throws Exception {
        QuizDetailDto quiz = quizService.listQuizzes().stream()
                .findFirst()
                .map(summary -> quizService.getQuiz(summary.id()))
                .orElseThrow();

        MvcResult startResult = mockMvc.perform(post("/api/quizzes/{quizId}/attempts", quiz.id())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Notification Failure Acceptance","email":"%s"}
                                """.formatted(FAILURE_EMAIL)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode startJson = objectMapper.readTree(startResult.getResponse().getContentAsString());
        long attemptId = startJson.get("attemptId").asLong();
        long userId = startJson.get("userId").asLong();

        MvcResult submitResult = mockMvc.perform(post("/api/attempts/{attemptId}/submit", attemptId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(submitPayload(quiz)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attemptId").value((int) attemptId))
                .andExpect(jsonPath("$.scoreCorrect").exists())
                .andExpect(jsonPath("$.feedback").exists())
                .andReturn();

        JsonNode submitJson = objectMapper.readTree(submitResult.getResponse().getContentAsString());
        assertThat(submitJson.get("attemptId").asLong()).isEqualTo(attemptId);

        mockMvc.perform(get("/api/users/{userId}/attempts", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].attemptId").value((int) attemptId))
                .andExpect(jsonPath("$[0].status").value("COMPLETED"));

        JsonNode notification = waitForFailedNotification(attemptId);
        assertThat(notification.get("status").asText()).isEqualTo("FAILED");
        assertThat(notification.get("errorMessage").asText()).contains("Mock notification failure");
        assertThat(notification.get("failedAt").isNull()).isFalse();

        System.out.printf(
                "ACCEPTANCE: submit returned 200, attempt %d completed, notification FAILED, error stored: %s%n",
                attemptId,
                notification.get("errorMessage").asText()
        );
    }

    private String submitPayload(QuizDetailDto quiz) {
        String answers = quiz.questions().stream()
                .map(QuestionDto::id)
                .map(questionId -> """
                        {"questionId":%d,"selectedOptionKey":"A"}
                        """.formatted(questionId).trim())
                .collect(Collectors.joining(","));
        return """
                {"answers":[%s]}
                """.formatted(answers);
    }

    private JsonNode waitForFailedNotification(long attemptId) throws Exception {
        long deadline = System.currentTimeMillis() + 3000;
        JsonNode latest = null;
        while (System.currentTimeMillis() < deadline) {
            MvcResult result = mockMvc.perform(get("/api/attempts/{attemptId}/notification", attemptId))
                    .andExpect(status().isOk())
                    .andReturn();
            latest = objectMapper.readTree(result.getResponse().getContentAsString());
            if ("FAILED".equals(latest.get("status").asText())) {
                return latest;
            }
            Thread.sleep(50);
        }
        return latest;
    }
}
