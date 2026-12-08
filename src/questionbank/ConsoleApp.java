package questionbank;


import java.util.Scanner;
import questionbank.controller.CommandController;
import questionbank.model.QuestionBank;
import questionbank.view.ConsoleView;

public class ConsoleApp {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        ConsoleView view = new ConsoleView(System.out, System.err);
        CommandController controller = new CommandController(
                new QuestionBank(),
                view,
                input
        );

        controller.run(System.console() != null);
    }
}
