package com.quizarena.repository;

import com.quizarena.model.QuizResult;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class QuizResultRepository {

    private final JdbcTemplate jdbcTemplate;

    public QuizResultRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<QuizResult> ROW_MAPPER = (rs, rowNum) -> {
        QuizResult r = new QuizResult();
        r.setId(rs.getLong("id"));
        r.setPlayerId(rs.getLong("player_id"));
        r.setScore(rs.getInt("score"));
        r.setTotalQuestions(rs.getInt("total_questions"));
        r.setCorrectAnswers(rs.getInt("correct_answers"));
        r.setWrongAnswers(rs.getInt("wrong_answers"));
        r.setUnanswered(rs.getInt("unanswered"));
        r.setBestStreak(rs.getInt("best_streak"));
        r.setTimeTaken(rs.getInt("time_taken"));
        r.setCategory(rs.getString("category"));
        r.setDifficulty(rs.getString("difficulty"));
        r.setStatus(rs.getString("status"));
        r.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        try {
            r.setPlayerName(rs.getString("player_name"));
        } catch (Exception ignored) {
            // player_name only present on joined queries
        }
        return r;
    };

    public Long insert(QuizResult r) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO quiz_results (player_id, total_questions, category, difficulty, status) " +
                            "VALUES (?,?,?,?,'IN_PROGRESS')",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, r.getPlayerId());
            ps.setInt(2, r.getTotalQuestions());
            ps.setString(3, r.getCategory());
            ps.setString(4, r.getDifficulty());
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public QuizResult findById(Long id) {
        List<QuizResult> results = jdbcTemplate.query(
                "SELECT * FROM quiz_results WHERE id = ?", ROW_MAPPER, id);
        return results.isEmpty() ? null : results.get(0);
    }

    public void updateProgress(Long id, int score, int correct, int wrong, int bestStreak) {
        jdbcTemplate.update(
                "UPDATE quiz_results SET score = ?, correct_answers = ?, wrong_answers = ?, best_streak = ? WHERE id = ?",
                score, correct, wrong, bestStreak, id);
    }

    public void finish(Long id, int unanswered, int timeTaken) {
        jdbcTemplate.update(
                "UPDATE quiz_results SET unanswered = ?, time_taken = ?, status = 'COMPLETED' WHERE id = ?",
                unanswered, timeTaken, id);
    }

    public List<QuizResult> findLeaderboard(String range, int limit) {
        String dateFilter = switch (range == null ? "all" : range.toLowerCase()) {
            case "today" -> " AND qr.created_at >= CURDATE()";
            case "week" -> " AND qr.created_at >= DATE_SUB(CURDATE(), INTERVAL 7 DAY)";
            default -> "";
        };
        String sql = "SELECT qr.*, p.name AS player_name FROM quiz_results qr " +
                "JOIN players p ON p.id = qr.player_id " +
                "WHERE qr.status = 'COMPLETED'" + dateFilter +
                " ORDER BY qr.score DESC, qr.time_taken ASC LIMIT ?";
        return jdbcTemplate.query(sql, ROW_MAPPER, limit);
    }

    public List<QuizResult> findByPlayerId(Long playerId) {
        return jdbcTemplate.query(
                "SELECT qr.*, p.name AS player_name FROM quiz_results qr " +
                        "JOIN players p ON p.id = qr.player_id " +
                        "WHERE qr.player_id = ? AND qr.status = 'COMPLETED' ORDER BY qr.created_at DESC",
                ROW_MAPPER, playerId);
    }
}
