package dao;

import connection.ConnectionFactory;
import model.Learner;
import model.LearnerProgress;

import java.sql.*;
import java.util.*;

public class LearnerDao {

    private final ConnectionFactory factory;

    public LearnerDao(ConnectionFactory factory) {
        this.factory = factory;
    }

    // Retry mechanism
    private <T> T executeWithRetry(SqlTask<T> task)
            throws SQLException {

        int maxRetries = 3;

        for (int attempt = 1; attempt <= maxRetries; attempt++) {

            try {
                return task.execute();

            } catch (SQLTransientException |
                     SQLRecoverableException e) {

                if (attempt == maxRetries) {
                    throw new SQLException(
                            "Database operation failed after retries.", e
                    );
                }

                try {
                    Thread.sleep(500L * attempt);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    throw new SQLException(
                            "Database retry interrupted.", ex
                    );
                }
            }
        }

        throw new SQLException("Database operation failed.");
    }

    @FunctionalInterface
    private interface SqlTask<T> {
        T execute() throws SQLException;
    }

    // CREATE
    public boolean createLearner(Learner learner)
            throws SQLException {

        return executeWithRetry(() -> {

            String sql = """
                INSERT INTO learners
                (learner_name, email, progress_percent)
                VALUES (?, ?, ?)
                """;

            try (Connection con = factory.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, learner.getLearnerName());
                ps.setString(2, learner.getEmail());
                ps.setDouble(3, learner.getProgressPercent());

                return ps.executeUpdate() > 0;
            }
        });
    }

    // READ BY ID
    public Learner findById(int id) throws SQLException {

        return executeWithRetry(() -> {

            String sql =
                    "SELECT * FROM learners WHERE learner_id = ?";

            try (Connection con = factory.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setQueryTimeout(5);
                ps.setInt(1, id);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        return new Learner(
                                rs.getInt("learner_id"),
                                rs.getString("learner_name"),
                                rs.getString("email"),
                                rs.getDouble("progress_percent")
                        );
                    }
                    return null;
                }
            }
        });
    }

    // READ ALL
    public List<Learner> findAll() throws SQLException {

        return executeWithRetry(() -> {

            List<Learner> learners = new ArrayList<>();

            String sql = "SELECT * FROM learners";

            try (Connection con = factory.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    learners.add(new Learner(
                            rs.getInt("learner_id"),
                            rs.getString("learner_name"),
                            rs.getString("email"),
                            rs.getDouble("progress_percent")
                    ));
                }
            }

            return learners;
        });
    }

    // UPDATE
    public boolean updateLearner(Learner learner)
            throws SQLException {

        return executeWithRetry(() -> {

            String sql = """
                UPDATE learners
                SET learner_name = ?,
                    email = ?,
                    progress_percent = ?
                WHERE learner_id = ?
                """;

            try (Connection con = factory.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, learner.getLearnerName());
                ps.setString(2, learner.getEmail());
                ps.setDouble(3, learner.getProgressPercent());
                ps.setInt(4, learner.getLearnerId());

                return ps.executeUpdate() > 0;
            }
        });
    }

    // DELETE
    public boolean deleteLearner(int id) throws SQLException {

        return executeWithRetry(() -> {

            String sql =
                    "DELETE FROM learners WHERE learner_id = ?";

            try (Connection con = factory.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, id);

                return ps.executeUpdate() > 0;
            }
        });
    }

    // READ FROM MYSQL VIEW
    public LearnerProgress findProgressById(int id)
            throws SQLException {

        return executeWithRetry(() -> {

            String sql = """
                SELECT * FROM vw_learner_progress
                WHERE learner_id = ?
                """;

            try (Connection con = factory.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setQueryTimeout(5);
                ps.setInt(1, id);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        Timestamp timestamp =
                                rs.getTimestamp("last_updated");

                        return new LearnerProgress(
                                rs.getInt("learner_id"),
                                rs.getString("learner_name"),
                                rs.getString("email"),
                                rs.getDouble("progress_percent"),
                                timestamp.toLocalDateTime()
                        );
                    }

                    return null;
                }
            }
        });
    }

    // READ COMPLETE VIEW
    public List<LearnerProgress> findAllProgress()
            throws SQLException {

        return executeWithRetry(() -> {

            List<LearnerProgress> list = new ArrayList<>();

            String sql = "SELECT * FROM vw_learner_progress";

            try (Connection con = factory.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    list.add(new LearnerProgress(
                            rs.getInt("learner_id"),
                            rs.getString("learner_name"),
                            rs.getString("email"),
                            rs.getDouble("progress_percent"),
                            rs.getTimestamp("last_updated")
                                    .toLocalDateTime()
                    ));
                }
            }

            return list;
        });
    }

    // BATCH UPDATE
    public int updateProgressBatch(List<Learner> learners)
            throws SQLException {

        return executeWithRetry(() -> {

            String sql = """
                UPDATE learners
                SET progress_percent = ?
                WHERE learner_id = ?
                """;

            try (Connection con = factory.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                con.setAutoCommit(false);

                try {
                    for (Learner learner : learners) {

                        ps.setDouble(
                                1, learner.getProgressPercent()
                        );

                        ps.setInt(2, learner.getLearnerId());

                        ps.addBatch();
                    }

                    int[] results = ps.executeBatch();

                    con.commit();

                    return results.length;

                } catch (SQLException e) {

                    con.rollback();
                    throw e;
                }
            }
        });
    }

    // NORMAL UPDATE FOR PERFORMANCE COMPARISON
    public int updateProgressIndividually(List<Learner> learners)
            throws SQLException {

        return executeWithRetry(() -> {

            String sql = """
                UPDATE learners
                SET progress_percent = ?
                WHERE learner_id = ?
                """;

            try (Connection con = factory.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                con.setAutoCommit(false);

                try {
                    int count = 0;

                    for (Learner learner : learners) {

                        ps.setDouble(
                                1, learner.getProgressPercent()
                        );

                        ps.setInt(2, learner.getLearnerId());

                        count += ps.executeUpdate();
                    }

                    con.commit();
                    return count;

                } catch (SQLException e) {

                    con.rollback();
                    throw e;
                }
            }
        });
    }
}