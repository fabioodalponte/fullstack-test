package com.fsl.quizapp.config;

import com.fsl.quizapp.entity.Question;
import com.fsl.quizapp.entity.QuestionOption;
import com.fsl.quizapp.entity.Quiz;
import com.fsl.quizapp.repository.QuizRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {
    private final QuizRepository quizRepository;

    public DataSeeder(QuizRepository quizRepository) {
        this.quizRepository = quizRepository;
    }

    @Override
    public void run(String... args) {
        if (quizRepository.count() > 0) {
            return;
        }
        quizRepository.save(agentFundamentals());
        quizRepository.save(ragApplications());
    }

    private Quiz agentFundamentals() {
        Quiz quiz = quiz("Agent Fundamentals", "Core concepts for building agentic AI systems.");
        addQuestion(quiz, "What is the primary role of a tool in an AI agent?",
                "A", "Expose external capabilities the model can invoke",
                "B", "Replace all model reasoning",
                "C", "Store application secrets",
                "D", "Disable planning",
                "A", "Tools let agents interact with systems such as APIs, databases, and calculators.");
        addQuestion(quiz, "Why is planning useful in multi-step agent workflows?",
                "A", "It guarantees every answer is correct",
                "B", "It breaks a goal into smaller actions",
                "C", "It removes the need for validation",
                "D", "It prevents use of memory",
                "B", "Planning helps organize complex goals into trackable, executable steps.");
        addQuestion(quiz, "What does memory usually provide to an agent?",
                "A", "A way to preserve useful context over time",
                "B", "A replacement for user input",
                "C", "A database schema migration engine",
                "D", "A mandatory chain-of-thought transcript",
                "A", "Memory stores useful facts, preferences, or prior outcomes for future interactions.");
        addQuestion(quiz, "What is a reasoning loop?",
                "A", "A CSS animation",
                "B", "A repeated cycle of deciding, acting, and observing",
                "C", "An email delivery queue",
                "D", "A database index",
                "B", "Many agents repeatedly choose an action, execute it, inspect results, and continue.");
        addQuestion(quiz, "What should production agents do with tool outputs?",
                "A", "Trust them blindly",
                "B", "Ignore them",
                "C", "Validate and use them as evidence",
                "D", "Convert them into passwords",
                "C", "Tool outputs should be checked and incorporated carefully into the final response.");
        return quiz;
    }

    private Quiz ragApplications() {
        Quiz quiz = quiz("RAG and LLM Applications", "Retrieval-augmented generation and application quality concepts.");
        addQuestion(quiz, "What are embeddings commonly used for in RAG?",
                "A", "Encoding text for semantic similarity search",
                "B", "Encrypting user passwords",
                "C", "Serving static images",
                "D", "Compiling Java code",
                "A", "Embeddings map content into vectors that can be compared by semantic similarity.");
        addQuestion(quiz, "What does vector search retrieve?",
                "A", "Only exact keyword matches",
                "B", "Semantically similar chunks or documents",
                "C", "HTTP status codes",
                "D", "Random database rows",
                "B", "Vector search finds nearby embeddings, often surfacing conceptually related content.");
        addQuestion(quiz, "Why add retrieval to an LLM application?",
                "A", "To ground answers in relevant external context",
                "B", "To remove all latency",
                "C", "To avoid writing tests",
                "D", "To disable citations",
                "A", "RAG supplies relevant context so generated answers can be grounded in source material.");
        addQuestion(quiz, "Which practice helps mitigate hallucinations?",
                "A", "Asking the model to invent missing facts",
                "B", "Grounding responses in retrieved evidence",
                "C", "Removing all context",
                "D", "Using only longer prompts",
                "B", "Retrieved evidence and answer constraints reduce unsupported claims.");
        addQuestion(quiz, "What should RAG evaluation measure?",
                "A", "Only the UI color palette",
                "B", "Retrieval quality and answer correctness",
                "C", "The number of database tables",
                "D", "Whether responses are always short",
                "B", "Useful RAG evaluation checks both whether the right context was retrieved and whether the answer is correct.");
        return quiz;
    }

    private Quiz quiz(String title, String description) {
        Quiz quiz = new Quiz();
        quiz.setTitle(title);
        quiz.setDescription(description);
        return quiz;
    }

    private void addQuestion(Quiz quiz, String text,
                             String key1, String text1,
                             String key2, String text2,
                             String key3, String text3,
                             String key4, String text4,
                             String correctAnswer,
                             String explanation) {
        Question question = new Question();
        question.setText(text);
        question.setCorrectAnswer(correctAnswer);
        question.setExplanation(explanation);
        question.addOption(option(key1, text1));
        question.addOption(option(key2, text2));
        question.addOption(option(key3, text3));
        question.addOption(option(key4, text4));
        quiz.addQuestion(question);
    }

    private QuestionOption option(String key, String text) {
        QuestionOption option = new QuestionOption();
        option.setLabelKey(key);
        option.setText(text);
        return option;
    }
}
