package questionbank.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.collections.transformation.FilteredList;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.stage.Modality;
import questionbank.model.Question;
import questionbank.model.QuestionBank;

public class QuestionBankController {
    private final QuestionBank bank;
    private final Stage primaryStage;
    private final QuestionBankLoader loader;

    @FXML
    private TableView<Question> questionTable;
    @FXML
    private TableColumn<Question, String> qcodeColumn;
    @FXML
    private TableColumn<Question, String> cloColumn;
    @FXML
    private TableColumn<Question, String> typeColumn;
    @FXML
    private TableColumn<Question, String> topicColumn;
    @FXML
    private TableColumn<Question, String> difficultyColumn;
    @FXML
    private TableColumn<Question, Number> marksColumn;
    @FXML
    private TextField topicFilter;
    @FXML
    private TextArea stemArea;
    @FXML
    private javafx.scene.control.ListView<String> optionsList;
    @FXML
    private Button addMcqButton;
    @FXML
    private Button addTfButton;
    @FXML
    private Button removeButton;
    @FXML
    private Button loadButton;
    @FXML
    private Label statusLabel;

    public QuestionBankController(QuestionBank bank, Stage primaryStage) {
        this.bank = bank;
        this.primaryStage = primaryStage;
        loader = new QuestionBankLoader();
    }

    @FXML
    private void initialize() {
        FilteredList<Question> visibleQuestions = new FilteredList<>(
                bank.getQuestions(),
                question -> true
        );
        questionTable.setItems(visibleQuestions);
        questionTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );
        qcodeColumn.setCellValueFactory(cell ->
                new javafx.beans.property.ReadOnlyStringWrapper(
                        cell.getValue().getId()
                ));
        cloColumn.setCellValueFactory(cell ->
                new javafx.beans.property.ReadOnlyStringWrapper(
                        cell.getValue().getCloId()
                ));
        typeColumn.setCellValueFactory(cell ->
                new javafx.beans.property.ReadOnlyStringWrapper(
                        cell.getValue().typeName()
                ));
        topicColumn.setCellValueFactory(cell ->
                new javafx.beans.property.ReadOnlyStringWrapper(
                        cell.getValue().getTopicId()
                ));
        difficultyColumn.setCellValueFactory(cell ->
                new javafx.beans.property.ReadOnlyStringWrapper(
                        cell.getValue().getDifficulty()
                ));
        marksColumn.setCellValueFactory(cell ->
                new javafx.beans.property.ReadOnlyIntegerWrapper(
                        cell.getValue().getMarks()
                ));
        removeButton.disableProperty().bind(
                questionTable.getSelectionModel().selectedItemProperty().isNull()
        );

        topicFilter.textProperty().addListener(
                (observable, oldValue, newValue) -> visibleQuestions.setPredicate(
                        question -> newValue.isEmpty()
                                || question.getTopicId().equals(newValue)
                )
        );
        questionTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, selected) -> showQuestion(selected)
        );

        addMcqButton.setOnAction(event -> openAddForm(true));
        addTfButton.setOnAction(event -> openAddForm(false));
        removeButton.setOnAction(event -> removeSelectedQuestion());
        loadButton.setOnAction(event -> setStatus(loader.load(bank)));
    }

    private void openAddForm(boolean mcq) {
        Stage formStage = new Stage();
        formStage.initOwner(primaryStage);
        formStage.initModality(Modality.WINDOW_MODAL);
        FXMLLoader loader = new FXMLLoader(
                QuestionBankController.class.getResource(
                        "/questionbank/view/question-form.fxml"
                )
        );
        loader.setControllerFactory(controllerType -> {
            if (controllerType == QuestionFormController.class) {
                return new QuestionFormController(bank, mcq, this::setStatus);
            }
            throw new IllegalArgumentException(
                    "Unsupported FXML controller: " + controllerType.getName()
            );
        });
        try {
            Parent root = loader.load();
            formStage.setTitle(mcq ? "Add MCQ" : "Add TF");
            formStage.setScene(new Scene(root));
            formStage.show();
        } catch (java.io.IOException exception) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Unable to open form");
            alert.setHeaderText("The question form could not be loaded.");
            alert.setContentText(exception.getMessage());
            alert.showAndWait();
        }
    }

    private void showQuestion(Question question) {
        if (question == null) {
            stemArea.clear();
            optionsList.getItems().clear();
            return;
        }
        stemArea.setText(question.getStem());
        optionsList.getItems().setAll(question.options());
    }

    private void setStatus(String message) {
        statusLabel.setText("Status: " + message);
    }

    private void removeSelectedQuestion() {
        Question selected = questionTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        setStatus(bank.removeQuestion(selected.getId()));
        questionTable.getSelectionModel().clearSelection();
    }
}
