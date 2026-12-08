package questionbank.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class QuestionBank {
    private Course course;
    private final ObservableList<Question> questions;
    private final ObservableList<Question> questionsView;

    public QuestionBank() {
        questions = FXCollections.observableArrayList();
        questionsView = FXCollections.unmodifiableObservableList(questions);
    }

    public Course getCourse() {
        return course;
    }

    public ObservableList<Question> getQuestions() {
        return questionsView;
    }

    public String addCourse(String code, String name, String language) {
        if (course != null) {
            return "DUPLICATE";
        }
        course = new Course(code, name, language);
        return "OK";
    }

    public String addTopic(String code, String title) {
        if (course == null) {
            return "INVALID";
        }
        return course.addTopic(code, title);
    }

    public String addClo(String code, String text) {
        if (course == null) {
            return "INVALID";
        }
        return course.addClo(code, text);
    }

    public Topic lookupTopic(String code) {
        if (course == null) {
            return null;
        }
        return course.lookupTopic(code);
    }

    public Clo lookupClo(String code) {
        if (course == null) {
            return null;
        }
        return course.lookupClo(code);
    }

    public Question lookup(String id) {
        for (Question question : questions) {
            if (question.hasId(id)) {
                return question;
            }
        }
        return null;
    }

    public String addQuestion(Question question) {
        if (question == null) {
            return "INVALID";
        }
        if (lookup(question.getId()) != null) {
            return "DUPLICATE";
        }
        if (lookupTopic(question.getTopicId()) == null
                || lookupClo(question.getCloId()) == null) {
            return "INVALID";
        }
        questions.add(question);
        return "OK";
    }

    public String removeQuestion(String id) {
        Question question = lookup(id);
        if (question == null) {
            return "NOT FOUND";
        }
        questions.remove(question);
        return "OK";
    }

    public String removeTopic(String code) {
        if (course == null) {
            return "INVALID";
        }
        for (Question question : questions) {
            if (question.hasTopic(code)) {
                return "INVALID";
            }
        }
        return course.removeTopic(code);
    }

    public String removeClo(String code) {
        if (course == null) {
            return "INVALID";
        }
        for (Question question : questions) {
            if (question.hasClo(code)) {
                return "INVALID";
            }
        }
        return course.removeClo(code);
    }
}
