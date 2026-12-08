package questionbank.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import questionbank.model.McqQuestion;
import questionbank.model.Question;
import questionbank.model.QuestionBank;
import questionbank.model.TrueFalseQuestion;

public class QuestionFormController {
    private final QuestionBank bank;
    private final boolean mcq;
    private final Consumer<String> statusHandler;
    private final ToggleGroup answerGroup;

    @FXML
    private Label heading;
    @FXML
    private TextField idField;
    @FXML
    private TextField cloField;
    @FXML
    private TextField topicField;
    @FXML
    private TextField difficultyField;
    @FXML
    private TextField marksField;
    @FXML
    private TextArea stemField;
    @FXML
    private TextField optionAField;
    @FXML
    private TextField optionBField;
    @FXML
    private TextField optionCField;
    @FXML
    private TextField optionDField;
    @FXML
    private TextField keyField;
    @FXML
    private RadioButton trueAnswer;
    @FXML
    private RadioButton falseAnswer;
    @FXML
    private GridPane mcqFields;
    @FXML
    private HBox tfAnswerFields;
    @FXML
    private Button addButton;
    @FXML
    private Label statusLabel;

    public QuestionFormController(
            QuestionBank bank,
            boolean mcq,
            Consumer<String> statusHandler
    ) {
        this.bank = bank;
        this.mcq = mcq;
        this.statusHandler = statusHandler;
        answerGroup = new ToggleGroup();
    }

    @FXML
    private void initialize() {
        heading.setText(mcq ? "Add MCQ" : "Add TF");
        mcqFields.setVisible(mcq);
        mcqFields.setManaged(mcq);
        tfAnswerFields.setVisible(!mcq);
        tfAnswerFields.setManaged(!mcq);
        trueAnswer.setToggleGroup(answerGroup);
        falseAnswer.setToggleGroup(answerGroup);

        // Add is available only when qcode is non-empty and the stem has at least four characters.
        Runnable updateAddAvailability = () -> {
            boolean missingRequiredInput = idField.getText().trim().isEmpty()
                    || stemField.getText().trim().length() < 4;
            addButton.setDisable(missingRequiredInput);
            if (missingRequiredInput) {
                String guidance = idField.getText().trim().isEmpty()
                        ? "qcode: required. "
                        : "";
                if (stemField.getText().trim().length() < 4) {
                    guidance += "Stem: enter at least 4 characters.";
                }
                statusLabel.setText(guidance.trim());
            } else {
                statusLabel.setText("");
            }
        };
        idField.textProperty().addListener((observable, oldValue, newValue) ->
                updateAddAvailability.run());
        stemField.textProperty().addListener((observable, oldValue, newValue) ->
                updateAddAvailability.run());
        updateAddAvailability.run();
    }

    @FXML
    private void addQuestion() {
        String id = idField.getText().trim();
        String topicId = topicField.getText().trim();
        String cloId = cloField.getText().trim();
        String difficulty = difficultyField.getText().trim();
        String marksText = marksField.getText().trim();
        String stem = stemField.getText().trim();

        if (!isToken(id)) {
            showValidationError("qcode", tokenError(id));
            return;
        }
        if (!isToken(topicId)) {
            showValidationError("Topic", tokenError(topicId));
            return;
        }
        if (!isToken(cloId)) {
            showValidationError("CLO", tokenError(cloId));
            return;
        }
        if (!isDifficulty(difficulty)) {
            showValidationError(
                    "Difficulty",
                    "choose easy, medium, or hard."
            );
            return;
        }
        if (stem.length() < 4) {
            showValidationError("Stem", "enter at least 4 characters.");
            return;
        }
        if (!isText(stem)) {
            showValidationError("Stem", "is required and must not contain |.");
            return;
        }
        if (bank.lookupTopic(topicId) == null) {
            showValidationError("Topic", "no topic has code " + topicId + ".");
            return;
        }
        if (bank.lookupClo(cloId) == null) {
            showValidationError("CLO", "no CLO has code " + cloId + ".");
            return;
        }
        if (bank.lookup(id) != null) {
            showDuplicateError("qcode", "this code is already in use.");
            return;
        }

        int marks;
        try {
            marks = Integer.parseInt(marksText);
        } catch (NumberFormatException exception) {
            showValidationError("Marks", "enter a whole number greater than 0.");
            return;
        }
        if (marks <= 0) {
            showValidationError("Marks", "must be greater than 0.");
            return;
        }

        Question question;
        if (mcq) {
            List<String> optionTexts = new ArrayList<>();
            List<TextField> fields = optionFields();
            for (int i = 0; i < fields.size(); i++) {
                TextField optionField = fields.get(i);
                String option = optionField.getText().trim();
                if (!option.isEmpty()) {
                    if (!isText(option)) {
                        showValidationError(
                                "Option " + (char) ('A' + i),
                                "must not contain |."
                        );
                        return;
                    }
                    optionTexts.add(option);
                }
            }
            if (optionTexts.size() < 2) {
                showValidationError("Options", "enter at least two options.");
                return;
            }
            String key = keyField.getText().trim();
            if (!key.matches("[A-D]")) {
                showValidationError(
                        "Answer key",
                        "enter A, B, C, or D."
                );
                return;
            }
            if (key.charAt(0) - 'A' >= optionTexts.size()) {
                showValidationError(
                        "Answer key",
                        "must refer to one of the entered options."
                );
                return;
            }
            question = new McqQuestion(
                    id, topicId, cloId, difficulty, marks, stem, optionTexts, key
            );
        } else {
            question = new TrueFalseQuestion(
                    id,
                    topicId,
                    cloId,
                    difficulty,
                    marks,
                    stem,
                    trueAnswer.isSelected() ? "true" : "false"
            );
        }

        String result = bank.addQuestion(question);
        if ("OK".equals(result)) {
            showStatus(result);
            ((Stage) addButton.getScene().getWindow()).close();
        } else if ("DUPLICATE".equals(result)) {
            showDuplicateError("qcode", "this code is already in use.");
        } else {
            showValidationError(
                    "Question",
                    "check that the topic and CLO codes exist."
            );
        }
    }

    private List<TextField> optionFields() {
        List<TextField> fields = new ArrayList<>();
        fields.add(optionAField);
        fields.add(optionBField);
        fields.add(optionCField);
        fields.add(optionDField);
        return fields;
    }

    private void showStatus(String message) {
        statusLabel.setText(message);
        statusHandler.accept(message);
    }

    private void showValidationError(String field, String reason) {
        statusLabel.setText("INVALID - " + field + ": " + reason);
        statusHandler.accept("INVALID");
    }

    private void showDuplicateError(String field, String reason) {
        statusLabel.setText("DUPLICATE - " + field + ": " + reason);
        statusHandler.accept("DUPLICATE");
    }

    private boolean isToken(String value) {
        return !value.isEmpty() && !value.contains("|")
                && !value.matches(".*\\s+.*");
    }

    private String tokenError(String value) {
        if (value.isEmpty()) {
            return "is required.";
        }
        return "must not contain spaces or |.";
    }

    private boolean isText(String value) {
        return !value.isEmpty() && !value.contains("|");
    }

    private boolean isDifficulty(String value) {
        return "easy".equals(value) || "medium".equals(value) || "hard".equals(value);
    }
}
