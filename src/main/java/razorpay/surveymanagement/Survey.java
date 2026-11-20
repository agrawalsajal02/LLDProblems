package razorpay.surveymanagement;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class Survey {
    private final String id;
    private final String title;
    private final List<Question> questions = new ArrayList<>();
    private final Map<String, Question> questionsById = new ConcurrentHashMap<>();
    private final AtomicInteger questionSequence = new AtomicInteger(1);

    public Survey(String id, String title) {
        this.id = id;
        this.title = title;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public synchronized Question addQuestion(String text, List<Option> options) {
        Question question = new Question(id + "-Q" + questionSequence.getAndIncrement(), text, options);
        questions.add(question);
        questionsById.put(question.getId(), question);
        return question;
    }

    public List<Question> getQuestions() {
        return questions;
    }

    public Question getQuestion(String questionId) {
        Question q = questionsById.get(questionId);
        if (q == null) {
            throw new IllegalArgumentException("No such question " + questionId + " in survey " + id);
        }
        return q;
    }

    /** Overall survey rating = mean of each question's average rating. */
    public double overallRating() {
        if (questions.isEmpty()) {
            return 0.0;
        }
        return questions.stream().mapToDouble(Question::averageRating).average().orElse(0.0);
    }
}
