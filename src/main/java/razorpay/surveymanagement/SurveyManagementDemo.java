package razorpay.surveymanagement;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Demo for: "Survey Management Service" (SDE-2 Bangalore, Nov 2024 — Round 1 Machine Coding).
 * Spec from the post: admin creates a survey, adds questions with weighted options
 * (good/very good/poor), users submit responses concurrently, admin computes the
 * overall survey rating and the average rating for a specific question.
 */
public class SurveyManagementDemo {
    public static void main(String[] args) throws InterruptedException {
        SurveyService service = new SurveyService();

        Survey survey = service.createSurvey("Cafeteria Feedback - Q3");
        List<Option> options = List.of(new Option("Poor", 1), new Option("Good", 3), new Option("Very good", 5));
        Question q1 = service.addQuestion(survey.getId(), "How was the food quality?", options);
        Question q2 = service.addQuestion(survey.getId(), "How was the seating availability?", options);

        // Simulate many users submitting responses to the SAME question concurrently.
        int users = 100;
        ExecutorService pool = Executors.newFixedThreadPool(10);
        CountDownLatch latch = new CountDownLatch(users);
        String[] choices = {"Poor", "Good", "Very good"};
        for (int i = 0; i < users; i++) {
            String choice = choices[i % choices.length];
            pool.submit(() -> {
                try {
                    service.submitResponse(survey.getId(), q1.getId(), "user-" + Thread.currentThread().getId(), choice);
                } finally {
                    latch.countDown();
                }
            });
        }
        latch.await(10, TimeUnit.SECONDS);
        pool.shutdown();

        // q2 gets a smaller, sequential set of responses.
        service.submitResponse(survey.getId(), q2.getId(), "u1", "Very good");
        service.submitResponse(survey.getId(), q2.getId(), "u2", "Good");
        service.submitResponse(survey.getId(), q2.getId(), "u3", "Good");

        System.out.println("Q1 total responses (must be exactly " + users + "): " + q1.totalResponses());
        System.out.printf("Q1 average rating: %.2f%n", service.averageRatingForQuestion(survey.getId(), q1.getId()));
        System.out.printf("Q2 average rating: %.2f%n", service.averageRatingForQuestion(survey.getId(), q2.getId()));
        System.out.printf("Overall survey rating: %.2f%n", service.overallRating(survey.getId()));
    }
}
