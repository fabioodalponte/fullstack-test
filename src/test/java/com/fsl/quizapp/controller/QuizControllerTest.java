package com.fsl.quizapp.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fsl.quizapp.dto.QuestionDto;
import com.fsl.quizapp.dto.QuizDetailDto;
import com.fsl.quizapp.service.QuizService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class QuizControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private QuizService quizService;

    private QuizDetailDto seedQuiz;

    @BeforeEach
    void setUp() {
        seedQuiz = quizService.listQuizzes().stream()
                .findFirst()
                .map(summary -> quizService.getQuiz(summary.id()))
                .orElseThrow();
    }

    @Test
    void listQuizzesReturnsSeedSummaries() throws Exception {
        mockMvc.perform(get("/api/quizzes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].questions").doesNotExist());
    }

    @Test
    void submitResultDoesNotExposeCorrectAnswerIndicator() throws Exception {
        MvcResult started = mockMvc.perform(post("/api/quizzes/{quizId}/attempts", seedQuiz.id())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Contract Reviewer","email":"contract-reviewer@example.com"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String startResponse = started.getResponse().getContentAsString();
        String attemptId = startResponse.replaceAll(".*\"attemptId\":(\\d+).*", "$1");

        StringBuilder answersJson = new StringBuilder("{\"answers\":[");
        for (int i = 0; i < seedQuiz.questions().size(); i++) {
            QuestionDto question = seedQuiz.questions().get(i);
            if (i > 0) {
                answersJson.append(",");
            }
            answersJson.append("{\"questionId\":").append(question.id()).append(",\"selectedOptionKey\":\"A\"}");
        }
        answersJson.append("]}");

        mockMvc.perform(post("/api/attempts/{attemptId}/submit", attemptId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(answersJson.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.questions[0].selectedAnswer").exists())
                .andExpect(jsonPath("$.questions[0].correct").exists())
                .andExpect(jsonPath("$.questions[0].explanation").exists())
                .andExpect(jsonPath("$.questions[0].correctAnswerIndicator").doesNotExist());
    }
}
