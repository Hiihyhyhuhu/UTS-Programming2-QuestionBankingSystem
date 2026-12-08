package questionbank.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Course {
    private final String code;
    private final String name;
    private final String language;
    private final List<Topic> topics;
    private final List<Clo> clos;

    public Course(String code, String name, String language) {
        this.code = code;
        this.name = name;
        this.language = language;
        topics = new ArrayList<>();
        clos = new ArrayList<>();
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getLanguage() {
        return language;
    }

    public List<Topic> getTopics() {
        return Collections.unmodifiableList(topics);
    }

    public List<Clo> getClos() {
        return Collections.unmodifiableList(clos);
    }

    public Topic lookupTopic(String code) {
        for (Topic topic : topics) {
            if (topic.hasCode(code)) {
                return topic;
            }
        }
        return null;
    }

    public Clo lookupClo(String code) {
        for (Clo clo : clos) {
            if (clo.hasCode(code)) {
                return clo;
            }
        }
        return null;
    }

    public String addTopic(String code, String title) {
        if (lookupTopic(code) != null) {
            return "DUPLICATE";
        }
        topics.add(new Topic(code, title));
        return "OK";
    }

    public String addClo(String code, String text) {
        if (lookupClo(code) != null) {
            return "DUPLICATE";
        }
        clos.add(new Clo(code, text));
        return "OK";
    }

    public String removeTopic(String code) {
        Topic topic = lookupTopic(code);
        if (topic == null) {
            return "NOT FOUND";
        }
        topics.remove(topic);
        return "OK";
    }

    public String removeClo(String code) {
        Clo clo = lookupClo(code);
        if (clo == null) {
            return "NOT FOUND";
        }
        clos.remove(clo);
        return "OK";
    }

    public boolean hasCode(String code) {
        return this.code.equals(code);
    }
}
