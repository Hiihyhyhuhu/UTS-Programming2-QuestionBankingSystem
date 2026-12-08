package questionbank.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class McqQuestion extends Question {
    private final List<Option> options;
    private final String key;

    public McqQuestion(
            String id,
            String topicId,
            String cloId,
            String difficulty,
            int marks,
            String stem,
            List<String> optionTexts,
            String key
    ) {
        super(id, topicId, cloId, difficulty, marks, stem);
        this.options = new ArrayList<>();
        this.key = key;

        for (int i = 0; i < optionTexts.size(); i++) {
            String label = String.valueOf((char) ('A' + i));
            options.add(new Option(label, optionTexts.get(i)));
        }
    }

    public List<Option> getOptions() {
        return Collections.unmodifiableList(options);
    }

    public String getKey() {
        return key;
    }

    @Override
    public String typeName() {
        return "MCQ";
    }

    @Override
    public List<String> options() {
        List<String> lines = new ArrayList<>();
        for (Option option : options) {
            String line = option.getLabel() + ") " + option.getText();
            if (option.getLabel().equals(key)) {
                line += " *";
            }
            lines.add(line);
        }
        return Collections.unmodifiableList(lines);
    }
}
