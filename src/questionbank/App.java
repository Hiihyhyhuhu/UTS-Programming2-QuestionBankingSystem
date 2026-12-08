package questionbank;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import questionbank.controller.QuestionBankController;
import questionbank.model.QuestionBank;

import java.io.IOException;

public class App extends Application {
    @Override
    public void start(Stage primaryStage) throws IOException {
        QuestionBank bank = new QuestionBank();
        FXMLLoader loader = new FXMLLoader(
                App.class.getResource("/questionbank/view/question-bank.fxml")
        );
        loader.setControllerFactory(controllerType -> {
            if (controllerType == QuestionBankController.class) {
                return new QuestionBankController(bank, primaryStage);
            }
            throw new IllegalArgumentException(
                    "Unsupported FXML controller: " + controllerType.getName()
            );
        });
        Parent root = loader.load();

        primaryStage.setTitle("QuestionBank");
        Scene scene = new Scene(root, 1000, 700);
        scene.getStylesheets().add(
                App.class.getResource(
                        "/questionbank/view/question-bank.css"
                ).toExternalForm()
        );
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
