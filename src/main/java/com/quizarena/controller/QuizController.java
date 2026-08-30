package com.quizarena.controller;

import com.quizarena.dto.AnswerResultResponse;
import com.quizarena.dto.AnswerSubmitRequest;
import com.quizarena.dto.ResultFinishRequest;
import com.quizarena.dto.ResultStartRequest;
import com.quizarena.model.QuizResult;
import com.quizarena.service.QuizService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/results")
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QuizResult startResult(@Valid @RequestBody ResultStartRequest request) {
        return quizService.startResult(request);
    }

    @GetMapping("/{resultId}")
    public QuizResult getResult(@PathVariable Long resultId) {
        return quizService.getResult(resultId);
    }

    @PostMapping("/{resultId}/answers")
    public AnswerResultResponse submitAnswer(@PathVariable Long resultId,
                                              @Valid @RequestBody AnswerSubmitRequest request) {
        return quizService.submitAnswer(resultId, request);
    }

    @PutMapping("/{resultId}/finish")
    public QuizResult finishResult(@PathVariable Long resultId,
                                    @RequestBody(required = false) ResultFinishRequest request) {
        return quizService.finishResult(resultId, request != null ? request : new ResultFinishRequest());
    }
}
