package questionbank.controller;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import questionbank.model.McqQuestion;
import questionbank.model.Question;
import questionbank.model.QuestionBank;
import questionbank.model.TrueFalseQuestion;

public class QuestionBankLoader {
    public String load(QuestionBank bank) {
        List<Record> records;
        try (InputStream input = openQuestionFile()) {
            if (input == null) {
                return "NOT FOUND";
            }
            records = readRecords(input);
        } catch (IOException exception) {
            return "NOT FOUND";
        }

        if (records.isEmpty()) {
            return "INVALID";
        }

        int added = 0;
        for (Record record : records) {
            String status = addRecord(record, bank);
            if ("OK".equals(status)) {
                added++;
            }
        }

        return added > 0 ? "OK" : "DUPLICATE";
    }

    private InputStream openQuestionFile() throws IOException {
        InputStream resource = QuestionBankLoader.class.getResourceAsStream(
                "/data/questions.txt"
        );
        if (resource != null) {
            return resource;
        }

        Path file = Paths.get("data", "questions.txt");
        if (!Files.isRegularFile(file)) {
            return null;
        }
        return Files.newInputStream(file);
    }

    private List<Record> readRecords(InputStream input) throws IOException {
        List<Record> records = new ArrayList<>();
        Record current = null;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(input, StandardCharsets.UTF_8)
        )) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }

                String type = recordType(trimmed);
                if (type != null) {
                    if (current != null) {
                        records.add(current);
                    }
                    current = new Record(type);
                } else if (current != null) {
                    current.addLine(trimmed);
                }
            }
        }
        if (current != null) {
            records.add(current);
        }
        return records;
    }

    private String recordType(String line) {
        if ("COURSE".equalsIgnoreCase(line)
                || "TOPIC".equalsIgnoreCase(line)
                || "CLO".equalsIgnoreCase(line)
                || "QUESTION".equalsIgnoreCase(line)) {
            return line.toUpperCase(Locale.ROOT);
        }
        return null;
    }

    private String addRecord(Record record, QuestionBank bank) {
        if ("COURSE".equals(record.type)) {
            return addCourse(record, bank);
        }
        if ("TOPIC".equals(record.type)) {
            return addTopic(record, bank);
        }
        if ("CLO".equals(record.type)) {
            return addClo(record, bank);
        }
        return addQuestion(record, bank);
    }

    private String addCourse(Record record, QuestionBank bank) {
        RecordData data = parseFields(record, new String[] {"code", "name", "language"});
        if (!data.valid || !data.stemLines.isEmpty()) {
            return "INVALID";
        }
        String code = data.one("code");
        String name = data.one("name");
        String language = data.one("language");
        if (!isToken(code) || !isText(name)
                || !("en".equals(language) || "vi".equals(language))) {
            return "INVALID";
        }
        return bank.addCourse(code, name, language);
    }

    private String addTopic(Record record, QuestionBank bank) {
        RecordData data = parseFields(record, new String[] {"code", "title"});
        if (!data.valid || !data.stemLines.isEmpty()) {
            return "INVALID";
        }
        String code = data.one("code");
        String title = data.one("title");
        if (!isToken(code) || !isText(title)) {
            return "INVALID";
        }
        return bank.addTopic(code, title);
    }

    private String addClo(Record record, QuestionBank bank) {
        RecordData data = parseFields(record, new String[] {"code", "text"});
        if (!data.valid || !data.stemLines.isEmpty()) {
            return "INVALID";
        }
        String code = data.one("code");
        String text = data.one("text");
        if (!isToken(code) || !isText(text)) {
            return "INVALID";
        }
        return bank.addClo(code, text);
    }

    private String addQuestion(Record record, QuestionBank bank) {
        RecordData data = parseFields(record, new String[] {
                "qcode", "topic", "clo", "difficulty", "marks", "type"
        });
        if (!data.valid || data.stemLines.isEmpty()) {
            return "INVALID";
        }

        String id = data.one("qcode");
        String topicId = data.one("topic");
        String cloId = data.one("clo");
        String difficulty = data.one("difficulty");
        String marksText = data.one("marks");
        String type = data.one("type");
        String stem = String.join(" ", data.stemLines);
        if (!isToken(id) || !isToken(topicId) || !isToken(cloId)
                || !isDifficulty(difficulty)
                || !("MCQ".equals(type) || "TF".equals(type))
                || !isText(stem)) {
            return "INVALID";
        }

        int marks;
        try {
            marks = Integer.parseInt(marksText);
        } catch (NumberFormatException exception) {
            return "INVALID";
        }
        if (marks <= 0) {
            return "INVALID";
        }

        Question question;
        if ("MCQ".equals(type)) {
            if (data.choices.size() != 4 || data.markedChoices != 1) {
                return "INVALID";
            }
            List<String> optionTexts = new ArrayList<>();
            int keyIndex = -1;
            for (int i = 0; i < data.choices.size(); i++) {
                Choice choice = data.choices.get(i);
                if (!isText(choice.text)) {
                    return "INVALID";
                }
                optionTexts.add(choice.text);
                if (choice.marked) {
                    keyIndex = i;
                }
            }
            question = new McqQuestion(
                    id, topicId, cloId, difficulty, marks, stem, optionTexts,
                    String.valueOf((char) ('A' + keyIndex))
            );
        } else {
            if (data.choices.size() != 2 || data.markedChoices != 1) {
                return "INVALID";
            }
            String markedText = null;
            for (Choice choice : data.choices) {
                if (!isText(choice.text)) {
                    return "INVALID";
                }
                if (choice.marked) {
                    markedText = choice.text;
                }
            }
            if (!"true".equalsIgnoreCase(markedText)
                    && !"false".equalsIgnoreCase(markedText)) {
                return "INVALID";
            }
            question = new TrueFalseQuestion(
                    id,
                    topicId,
                    cloId,
                    difficulty,
                    marks,
                    stem,
                    markedText.toLowerCase(Locale.ROOT)
            );
        }

        return bank.addQuestion(question);
    }

    private RecordData parseFields(Record record, String[] allowedFields) {
        RecordData data = new RecordData();
        boolean choicesStarted = false;
        for (String line : record.lines) {
            int colon = line.indexOf(':');
            String fieldName = colon < 0
                    ? ""
                    : line.substring(0, colon).trim().toLowerCase(Locale.ROOT);
            String value = colon < 0 ? "" : line.substring(colon + 1).trim();

            if ("QUESTION".equals(record.type)
                    && ("choice".equals(fieldName) || "choice!".equals(fieldName))) {
                choicesStarted = true;
                boolean marked = "choice!".equals(fieldName);
                data.choices.add(new Choice(value, marked));
                if (marked) {
                    data.markedChoices++;
                }
                continue;
            }

            if (contains(allowedFields, fieldName)) {
                data.fields.computeIfAbsent(fieldName, ignored -> new ArrayList<>()).add(value);
            } else if ("QUESTION".equals(record.type) && !choicesStarted) {
                data.stemLines.add(line);
            } else {
                data.valid = false;
            }
        }

        for (String field : allowedFields) {
            List<String> values = data.fields.get(field);
            if (values == null || values.size() != 1) {
                data.valid = false;
            }
        }
        return data;
    }

    private boolean contains(String[] values, String expected) {
        for (String value : values) {
            if (value.equals(expected)) {
                return true;
            }
        }
        return false;
    }

    private boolean isToken(String value) {
        return value != null && !value.isEmpty()
                && !value.contains("|") && !value.matches(".*\\s+.*");
    }

    private boolean isText(String value) {
        return value != null && !value.isEmpty() && !value.contains("|");
    }

    private boolean isDifficulty(String value) {
        return "easy".equals(value) || "medium".equals(value) || "hard".equals(value);
    }

    private class Record {
        private final String type;
        private final List<String> lines;

        private Record(String type) {
            this.type = type;
            lines = new ArrayList<>();
        }

        private void addLine(String line) {
            lines.add(line);
        }
    }

    private class RecordData {
        private final Map<String, List<String>> fields;
        private final List<String> stemLines;
        private final List<Choice> choices;
        private int markedChoices;
        private boolean valid;

        private RecordData() {
            fields = new HashMap<>();
            stemLines = new ArrayList<>();
            choices = new ArrayList<>();
            valid = true;
        }

        private String one(String field) {
            List<String> values = fields.get(field);
            return values == null || values.size() != 1 ? null : values.get(0);
        }
    }

    private class Choice {
        private final String text;
        private final boolean marked;

        private Choice(String text, boolean marked) {
            this.text = text;
            this.marked = marked;
        }
    }
}
