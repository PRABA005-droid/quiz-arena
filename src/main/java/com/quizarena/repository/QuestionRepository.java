package com.quizarena.repository;

import com.quizarena.model.Question;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

@Repository
public class QuestionRepository {

    private final JdbcTemplate jdbcTemplate;

    public QuestionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<Question> ROW_MAPPER = (rs, rowNum) -> new Question(
            rs.getLong("id"),
            rs.getString("question_text"),
            rs.getString("option_a"),
            rs.getString("option_b"),
            rs.getString("option_c"),
            rs.getString("option_d"),
            rs.getString("correct_answer"),
            rs.getString("explanation"),
            rs.getString("category"),
            rs.getString("difficulty"),
            rs.getInt("points")
    );

    public List<Question> findByFilters(String category, String difficulty) {
        StringBuilder sql = new StringBuilder("SELECT * FROM questions WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (category != null && !category.isBlank() && !category.equalsIgnoreCase("all")) {
            sql.append(" AND category = ?");
            params.add(category);
        }
        if (difficulty != null && !difficulty.isBlank() && !difficulty.equalsIgnoreCase("all")) {
            sql.append(" AND difficulty = ?");
            params.add(difficulty);
        }
        sql.append(" ORDER BY RAND()");

        return jdbcTemplate.query(sql.toString(), ROW_MAPPER, params.toArray());
    }

    public Question findById(Long id) {
        List<Question> results = jdbcTemplate.query(
                "SELECT * FROM questions WHERE id = ?", ROW_MAPPER, id);
        return results.isEmpty() ? null : results.get(0);
    }

    public List<String> findAllCategories() {
        return jdbcTemplate.queryForList(
                "SELECT DISTINCT category FROM questions ORDER BY category", String.class);
    }

    public Long insert(Question q) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO questions (question_text, option_a, option_b, option_c, option_d, " +
                            "correct_answer, explanation, category, difficulty, points) VALUES (?,?,?,?,?,?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, q.getQuestionText());
            ps.setString(2, q.getOptionA());
            ps.setString(3, q.getOptionB());
            ps.setString(4, q.getOptionC());
            ps.setString(5, q.getOptionD());
            ps.setString(6, q.getCorrectAnswer());
            ps.setString(7, q.getExplanation());
            ps.setString(8, q.getCategory());
            ps.setString(9, q.getDifficulty());
            ps.setInt(10, q.getPoints());
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }
}
