package questionbank.model;

import java.util.Arrays;
import java.util.List;

public class TrueFalseQuestion extends Question {
    private final String answer;

    public TrueFalseQuestion(
            String id,
            String topicId,
            String cloId,
            String difficulty,
            int marks,
            String stem,
            String answer
    ) {
        super(id, topicId, cloId, difficulty, marks, stem);
        this.answer = answer;
    }

    public String getAnswer() {
        return answer;
    }

    @Override
    public String typeName() {
        return "TF";
    }

    @Override
    public List<String> options() {
        String trueLine = "A) true";
        String falseLine = "B) false";
        if ("true".equals(answer)) {
            trueLine += " *";
        } else if ("false".equals(answer)) {
            falseLine += " *";
        }
        return Arrays.asList(trueLine, falseLine);
    }
}
