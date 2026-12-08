package questionbank.view;

import java.io.PrintWriter;
import java.util.List;
import questionbank.model.Clo;
import questionbank.model.Course;
import questionbank.model.McqQuestion;
import questionbank.model.Question;
import questionbank.model.Option;
import questionbank.model.Topic;

public class ConsoleView {
    private final PrintWriter output;
    private final PrintWriter error;

    public ConsoleView(java.io.OutputStream output, java.io.OutputStream error) {
        this.output = new PrintWriter(output, true);
        this.error = new PrintWriter(error, true);
    }

    public void printStatus(String status) {
        output.println(status);
    }

    public void printTopics(List<Topic> topics) {
        for (Topic topic : topics) {
            output.println(formatTopic(topic));
        }
    }

    public void printClos(List<Clo> clos) {
        for (Clo clo : clos) {
            output.println(formatClo(clo));
        }
    }

    public void printQuestions(List<? extends Question> questions) {
        for (Question question : questions) {
            output.println(formatQuestion(question, false));
        }
    }

    public void printQuestion(Question question) {
        output.println(formatQuestion(question, true));
    }

    public void printCourse(Course course) {
        output.println(formatCourse(course));
    }

    public void printMenu(String menuName, String courseLine, String[] choices) {
        error.println(menuName);
        if (courseLine != null) {
            error.println(courseLine);
        }
        for (String choice : choices) {
            error.println(choice);
        }
    }

    public void printChoicePrompt() {
        error.print("Choice: ");
        error.flush();
    }

    public void printPrompt(String label) {
        error.print(label + ": ");
        error.flush();
    }

    public void printMenuSeparator() {
        error.println("------------------------------------------------------------");
        error.println();
    }

    private String formatCourse(Course course) {
        return course.getCode() + " " + course.getLanguage() + " |" + course.getName() + "|";
    }

    private String formatTopic(Topic topic) {
        return topic.getCode() + " |" + topic.getTitle() + "|";
    }

    private String formatClo(Clo clo) {
        return clo.getCode() + " |" + clo.getText() + "|";
    }

    private String formatQuestion(Question question, boolean includeOptions) {
        StringBuilder line = new StringBuilder();
        line.append(question.getId())
                .append(" ")
                .append(question.typeName())
        .append(" ")
                .append(question.getTopicId())
                .append(" ")
                .append(question.getCloId())
                .append(" ")
                .append(question.getDifficulty())
                .append(" ")
                .append(question.getMarks())
                .append(" |")
                .append(question.getStem())
                .append("| ");

        if (includeOptions) {
            if (question instanceof McqQuestion) {
                List<Option> options = ((McqQuestion) question).getOptions();
                for (int i = 0; i < options.size(); i++) {
                    if (i > 0) {
                        line.append("|");
                    }
                    line.append(options.get(i).getText());
                }
            } else {
                List<String> options = question.options();
                for (int i = 0; i < options.size(); i++) {
                    if (i > 0) {
                        line.append("|");
                    }
                    line.append(options.get(i));
                }
            }
            line.append(" |");
        }

        if (question instanceof McqQuestion) {
            return line.append(((McqQuestion) question).getKey()).toString();
        }
        return line.append(" ").append(question.options().get(0)).toString();
    }
}
