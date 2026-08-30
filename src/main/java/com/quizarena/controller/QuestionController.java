package com.quizarena.controller;

import com.quizarena.model.Question;
import com.quizarena.service.QuestionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @GetMapping
    public List<Question> getQuestions(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false, defaultValue = "10") int limit) {
        return questionService.getQuestionsForQuiz(category, difficulty, limit);
    }

    @GetMapping("/{id}")
    public Question getQuestion(@PathVariable Long id) {
        return questionService.getByIdSanitized(id);
    }

    @GetMapping("/categories")
    public Map<String, Object> getCategories() {
        return Map.of("categories", questionService.getCategories());
    }
}
