package questionbank.model;

import java.util.List;

public abstract class Question {
    private final String id;
    private final String topicId;
    private final String cloId;
    private final String difficulty;
    private final int marks;
    private final String stem;

    protected Question(
            String id,
            String topicId,
            String cloId,
            String difficulty,
            int marks,
            String stem
    ) {
        this.id = id;
        this.topicId = topicId;
        this.cloId = cloId;
        this.difficulty = difficulty;
        this.marks = marks;
        this.stem = stem;
    }

    public String getId() {
        return id;
    }

    public String getTopicId() {
        return topicId;
    }

    public String getCloId() {
        return cloId;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public int getMarks() {
        return marks;
    }

    public String getStem() {
        return stem;
    }

    public boolean hasId(String id) {
        return this.id.equals(id);
    }

    public boolean hasTopic(String topicId) {
        return this.topicId.equals(topicId);
    }

    public boolean hasClo(String cloId) {
        return this.cloId.equals(cloId);
    }

    public abstract String typeName();

    public abstract List<String> options();
}
