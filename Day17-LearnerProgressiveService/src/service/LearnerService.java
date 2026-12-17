package service;

import dao.LearnerDao;
import model.LearnerProgress;

import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.*;

public class LearnerService {

    private final LearnerDao dao;

    public LearnerService(LearnerDao dao) {
        this.dao = dao;
    }

    public List<LearnerProgress> loadFiftyLearners()
            throws Exception {

        ExecutorService executor =
                Executors.newFixedThreadPool(10);

        List<Future<LearnerProgress>> futures =
                new ArrayList<>();

        try {

            // Submit 50 tasks
            for (int id = 1; id <= 50; id++) {

                final int learnerId = id;

                Callable<LearnerProgress> task = () ->
                        dao.findProgressById(learnerId);

                Future<LearnerProgress> future =
                        executor.submit(task);

                futures.add(future);
            }

            List<LearnerProgress> results =
                    new ArrayList<>();

            // Collect results
            for (Future<LearnerProgress> future : futures) {

                try {
                    LearnerProgress progress =
                            future.get(10, TimeUnit.SECONDS);

                    if (progress != null) {
                        results.add(progress);
                    }

                } catch (TimeoutException e) {

                    future.cancel(true);

                    throw new SQLException(
                            "Learner progress loading timed out.", e
                    );

                } catch (ExecutionException e) {

                    throw new SQLException(
                            "Concurrent learner loading failed.",
                            e.getCause()
                    );
                }
            }

            return results;

        } catch (Exception e) {

            for (Future<?> future : futures) {
                future.cancel(true);
            }

            throw e;

        } finally {

            executor.shutdown();

            try {
                if (!executor.awaitTermination(
                        10, TimeUnit.SECONDS)) {

                    executor.shutdownNow();
                }

            } catch (InterruptedException e) {

                executor.shutdownNow();
                Thread.currentThread().interrupt();

                throw new SQLException(
                        "Executor shutdown interrupted.", e
                );
            }
        }
    }
}