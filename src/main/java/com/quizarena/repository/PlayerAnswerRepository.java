package com.quizarena.repository;

import com.quizarena.model.PlayerAnswer;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class PlayerAnswerRepository {

    private final JdbcTemplate jdbcTemplate;

    public PlayerAnswerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<PlayerAnswer> ROW_MAPPER = (rs, rowNum) -> {
        PlayerAnswer a = new PlayerAnswer();
        a.setId(rs.getLong("id"));
        a.setResultId(rs.getLong("result_id"));
        a.setQuestionId(rs.getLong("question_id"));
        a.setSelectedAnswer(rs.getString("selected_answer"));
        a.setCorrectAnswer(rs.getString("correct_answer"));
        a.setCorrect(rs.getBoolean("is_correct"));
        a.setPointsEarned(rs.getInt("points_earned"));
        a.setResponseTime(rs.getInt("response_time"));
        a.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return a;
    };

    public void insert(PlayerAnswer a) {
        jdbcTemplate.update(
                "INSERT INTO player_answers (result_id, question_id, selected_answer, correct_answer, " +
                        "is_correct, points_earned, response_time) VALUES (?,?,?,?,?,?,?)",
                a.getResultId(), a.getQuestionId(), a.getSelectedAnswer(), a.getCorrectAnswer(),
                a.isCorrect(), a.getPointsEarned(), a.getResponseTime());
    }

    /** Answers for a result, most recent first — used to compute the current streak. */
    public List<PlayerAnswer> findByResultIdOrderByIdDesc(Long resultId) {
        return jdbcTemplate.query(
                "SELECT * FROM player_answers WHERE result_id = ? ORDER BY id DESC",
                ROW_MAPPER, resultId);
    }

    public List<PlayerAnswer> findByResultId(Long resultId) {
        return jdbcTemplate.query(
                "SELECT * FROM player_answers WHERE result_id = ? ORDER BY id ASC",
                ROW_MAPPER, resultId);
    }

    public int countByResultId(Long resultId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM player_answers WHERE result_id = ?", Integer.class, resultId);
        return count == null ? 0 : count;
    }
}
