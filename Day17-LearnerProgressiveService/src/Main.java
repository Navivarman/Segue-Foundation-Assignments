
import connection.ConnectionFactory;
import dao.LearnerDao;
import model.Learner;
import model.LearnerProgress;
import service.LearnerService;

import java.util.*;

public class Main {

    public static void main(String[] args) {

        try {

            ConnectionFactory factory =
                    new ConnectionFactory();

            LearnerDao dao = new LearnerDao(factory);

            LearnerService service =
                    new LearnerService(dao);

            // 1. CRUD OPERATIONS
            System.out.println("=== CRUD OPERATIONS ===");

            Learner learner = new Learner(
                    0, "Navi", "navi@gmail.com", 50
            );

            dao.createLearner(learner);
            System.out.println("Learner created.");

            List<Learner> learners = dao.findAll();

            System.out.println("Total learners: "
                    + learners.size());

            // Update and delete demonstration
            if (!learners.isEmpty()) {

                Learner first = learners.get(0);

                first.setProgressPercent(75);

                dao.updateLearner(first);

                System.out.println("Learner updated.");

                // Use a separate temporary learner for deletion
            }

            // 2. READ MYSQL VIEW
            System.out.println("\n=== MYSQL VIEW ===");

            List<LearnerProgress> progressList =
                    dao.findAllProgress();

            for (int i = 0; i < Math.min(5,
                    progressList.size()); i++) {

                System.out.println(progressList.get(i));
            }

            // 3. BATCH UPDATE PERFORMANCE
            System.out.println("\n=== BATCH UPDATE ===");

            List<Learner> updates = new ArrayList<>();

            for (int id = 1; id <= 500; id++) {

                updates.add(new Learner(
                        id, "", "", (id % 100)
                ));
            }

            long start = System.nanoTime();

            int individualCount =
                    dao.updateProgressIndividually(updates);

            long individualTime =
                    (System.nanoTime() - start) / 1_000_000;

            start = System.nanoTime();

            int batchCount =
                    dao.updateProgressBatch(updates);

            long batchTime =
                    (System.nanoTime() - start) / 1_000_000;

            System.out.println(
                    "Individual updates: " + individualCount
            );

            System.out.println(
                    "Individual time: " + individualTime + " ms"
            );

            System.out.println(
                    "Batch updates: " + batchCount
            );

            System.out.println(
                    "Batch time: " + batchTime + " ms"
            );

            // 4. CONCURRENT LOADING
            System.out.println("\n=== CONCURRENT LOADING ===");

            List<LearnerProgress> results =
                    service.loadFiftyLearners();

            System.out.println(
                    "Successfully loaded: " + results.size()
            );

            for (LearnerProgress progress : results) {
                System.out.println(progress);
            }

            System.out.println("\nApplication completed.");

        } catch (Exception e) {

            System.err.println(
                    "Application error: " + e.getMessage()
            );
        }
    }
}