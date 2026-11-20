package razorpay.surveymanagement;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Implements the prompt exactly as asked:
 *  - admin creates surveys and adds questions with weighted options
 *  - users submit responses (race-safe for concurrent submissions to the same question)
 *  - admin can compute the overall rating for a survey
 *  - admin can compute the average rating of a particular question
 */
public class SurveyService {
    private final Map<String, Survey> surveys = new ConcurrentHashMap<>();
    private final AtomicInteger surveySequence = new AtomicInteger(1);

    public Survey createSurvey(String title) {
        Survey survey = new Survey("SURV-" + surveySequence.getAndIncrement(), title);
        surveys.put(survey.getId(), survey);
        return survey;
    }

    public Question addQuestion(String surveyId, String text, List<Option> options) {
        return getSurvey(surveyId).addQuestion(text, options);
    }

    /** Called concurrently by many users; Question.recordResponse is internally race-free. */
    public void submitResponse(String surveyId, String questionId, String userId, String chosenOptionLabel) {
        Survey survey = getSurvey(surveyId);
        Question question = survey.getQuestion(questionId);
        question.recordResponse(chosenOptionLabel);
    }

    public double overallRating(String surveyId) {
        return getSurvey(surveyId).overallRating();
    }

    public double averageRatingForQuestion(String surveyId, String questionId) {
        return getSurvey(surveyId).getQuestion(questionId).averageRating();
    }

    private Survey getSurvey(String surveyId) {
        Survey survey = surveys.get(surveyId);
        if (survey == null) {
            throw new IllegalArgumentException("No such survey " + surveyId);
        }
        return survey;
    }
}
