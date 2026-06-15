package com.fsl.quizapp.service;

import com.fsl.quizapp.dto.AnswerRequest;
import com.fsl.quizapp.entity.Question;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class ScoringService {
    public Score calculate(List<Question> questions, List<AnswerRequest> answers) {
        Map<Long, AnswerRequest> answersByQuestion = answers.stream()
                .collect(Collectors.toMap(AnswerRequest::questionId, Function.identity(), (first, second) -> second));
        int correct = 0;
        for (Question question : questions) {
            AnswerRequest answer = answersByQuestion.get(question.getId());
            if (answer != null && question.getCorrectAnswer().equalsIgnoreCase(answer.selectedOptionKey())) {
                correct++;
            }
        }
        int total = questions.size();
        double percentage = total == 0 ? 0.0 : (correct * 100.0) / total;
        return new Score(correct, total, percentage);
    }

    public record Score(int correct, int total, double percentage) {
    }
}
