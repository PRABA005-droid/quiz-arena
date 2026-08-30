package com.quizarena.service;

import com.quizarena.exception.ResourceNotFoundException;
import com.quizarena.model.Question;
import com.quizarena.repository.QuestionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuestionService {

    private final QuestionRepository questionRepository;

    public QuestionService(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    /** Returns randomized questions with the correct answer stripped, ready for the client. */
    public List<Question> getQuestionsForQuiz(String category, String difficulty, int limit) {
        List<Question> pool = questionRepository.findByFilters(category, difficulty);
        List<Question> selected = pool.size() > limit ? pool.subList(0, limit) : pool;
        selected.forEach(q -> q.setCorrectAnswer(null));
        return selected;
    }

    public Question getByIdSanitized(Long id) {
        Question q = questionRepository.findById(id);
        if (q == null) {
            throw new ResourceNotFoundException("Question not found with id " + id);
        }
        q.setCorrectAnswer(null);
        return q;
    }

    public Question getByIdInternal(Long id) {
        Question q = questionRepository.findById(id);
        if (q == null) {
            throw new ResourceNotFoundException("Question not found with id " + id);
        }
        return q;
    }

    public List<String> getCategories() {
        return questionRepository.findAllCategories();
    }
}
