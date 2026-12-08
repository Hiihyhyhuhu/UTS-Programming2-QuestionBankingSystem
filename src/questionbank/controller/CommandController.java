package questionbank.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import questionbank.model.Clo;
import questionbank.model.Course;
import questionbank.model.McqQuestion;
import questionbank.model.Question;
import questionbank.model.QuestionBank;
import questionbank.model.Topic;
import questionbank.view.ConsoleView;

public class CommandController {
    private final QuestionBank bank;
    private final ConsoleView view;
    private final Scanner input;
    private Menu menu;
    private boolean stopped;

    public CommandController(QuestionBank bank, ConsoleView view, Scanner input) {
        this.bank = bank;
        this.view = view;
        this.input = input;
        menu = Menu.QUESTION_BANK;
    }

    public void run(boolean interactive) {
        if (interactive) {
            showMenu();
        }

        while (!stopped && input.hasNextLine()) {
            String line = input.nextLine();
            if (interactive) {
                handleMenuInput(line);
                if (!stopped) {
                    view.printMenuSeparator();
                    showMenu();
                }
            } else if (!line.trim().isEmpty()) {
                processCommand(line);
            }
        }
    }

    private void handleMenuInput(String line) {
        String trimmed = line.trim();
        if (trimmed.isEmpty()) {
            return;
        }

        String[] tokens = trimmed.split("\\s+");
        if ("exit".equals(tokens[0])) {
            stopped = true;
            return;
        }

        if (tokens.length != 1) {
            processCommand(line);
            return;
        }

        String choice = tokens[0];
        if ("quit".equals(choice)) {
            stopped = true;
            return;
        }

        switch (menu) {
            case QUESTION_BANK:
                if ("course".equals(choice)) {
                    menu = Menu.COURSE;
                } else {
                    processCommand(line);
                }
                break;
            case COURSE:
                handleCourseMenu(choice);
                break;
            case SELECTED_COURSE:
                handleSelectedCourseMenu(choice);
                break;
            case TOPIC:
                handleTopicMenu(choice);
                break;
            case CLO:
                handleCloMenu(choice);
                break;
            case QUESTION:
                handleQuestionMenu(choice);
                break;
            default:
                processCommand(line);
                break;
        }
    }

    private void handleCourseMenu(String choice) {
        if ("add".equals(choice)) {
            addCourseFromPrompts();
        } else if ("list".equals(choice)) {
            Course course = bank.getCourse();
            if (course == null) {
                view.printStatus("NOT FOUND");
            } else {
                view.printCourse(course);
            }
        } else if ("remove".equals(choice)) {
            view.printStatus("INVALID");
        } else if ("find".equals(choice)) {
            String code = ask("course-code");
            if (code != null) {
                Course course = bank.getCourse();
                if (course == null || !course.hasCode(code)) {
                    view.printStatus("NOT FOUND");
                } else {
                    view.printCourse(course);
                }
            }
        } else if ("select".equals(choice)) {
            String code = ask("course-code");
            if (code != null) {
                Course course = bank.getCourse();
                if (course == null || !course.hasCode(code)) {
                    view.printStatus("NOT FOUND");
                } else {
                    menu = Menu.SELECTED_COURSE;
                }
            }
        } else if ("x".equals(choice)) {
            menu = Menu.QUESTION_BANK;
        } else {
            processCommand(choice);
        }
    }

    private void handleSelectedCourseMenu(String choice) {
        if ("topic".equals(choice)) {
            menu = Menu.TOPIC;
        } else if ("clo".equals(choice)) {
            menu = Menu.CLO;
        } else if ("question".equals(choice)) {
            menu = Menu.QUESTION;
        } else if ("x".equals(choice)) {
            menu = Menu.COURSE;
        } else {
            processCommand(choice);
        }
    }

    private void handleTopicMenu(String choice) {
        if ("add".equals(choice)) {
            String code = ask("topic-code");
            String title = ask("title");
            if (code != null && title != null) {
                processCommand("add-topic " + code + " |" + title + "|");
            }
        } else if ("list".equals(choice)) {
            view.printTopics(bank.getCourse().getTopics());
        } else if ("remove".equals(choice)) {
            String code = ask("topic-code");
            if (code != null) {
                processCommand("remove-topic " + code);
            }
        } else if ("find".equals(choice)) {
            String code = ask("topic-code");
            if (code != null) {
                Topic topic = bank.lookupTopic(code);
                if (topic == null) {
                    view.printStatus("NOT FOUND");
                } else {
                    view.printTopics(java.util.Collections.singletonList(topic));
                }
            }
        } else if ("x".equals(choice)) {
            menu = Menu.SELECTED_COURSE;
        } else {
            processCommand(choice);
        }
    }

    private void handleCloMenu(String choice) {
        if ("add".equals(choice)) {
            String code = ask("clo-code");
            String text = ask("text");
            if (code != null && text != null) {
                processCommand("add-clo " + code + " |" + text + "|");
            }
        } else if ("list".equals(choice)) {
            view.printClos(bank.getCourse().getClos());
        } else if ("remove".equals(choice)) {
            String code = ask("clo-code");
            if (code != null) {
                processCommand("remove-clo " + code);
            }
        } else if ("find".equals(choice)) {
            String code = ask("clo-code");
            if (code != null) {
                Clo clo = bank.lookupClo(code);
                if (clo == null) {
                    view.printStatus("NOT FOUND");
                } else {
                    view.printClos(java.util.Collections.singletonList(clo));
                }
            }
        } else if ("x".equals(choice)) {
            menu = Menu.SELECTED_COURSE;
        } else {
            processCommand(choice);
        }
    }

    private void handleQuestionMenu(String choice) {
        if ("add".equals(choice)) {
            addQuestionFromPrompts();
        } else if ("list".equals(choice)) {
            view.printQuestions(bank.getQuestions());
        } else if ("remove".equals(choice)) {
            String id = ask("question-id");
            if (id != null) {
                processCommand("remove " + id);
            }
        } else if ("find".equals(choice)) {
            String id = ask("question-id");
            if (id != null) {
                Question question = bank.lookup(id);
                if (question == null) {
                    view.printStatus("NOT FOUND");
                } else {
                    view.printQuestion(question);
                }
            }
        } else if ("x".equals(choice)) {
            menu = Menu.SELECTED_COURSE;
        } else {
            processCommand(choice);
        }
    }

    private void addCourseFromPrompts() {
        String code = ask("course-code");
        String language = ask("language en|vi");
        String name = ask("course-name");
        if (code != null && language != null && name != null) {
            processCommand("course " + code + " " + language + " |" + name + "|");
        }
    }

    private void addQuestionFromPrompts() {
        String id = ask("question-id");
        String topicId = ask("topic-id");
        String cloId = ask("clo-id");
        String difficulty = ask("difficulty easy|medium|hard");
        String marks = ask("marks");
        String stem = ask("stem");
        if (id == null || topicId == null || cloId == null
                || difficulty == null || marks == null || stem == null) {
            return;
        }

        List<String> options = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            String option = ask("option");
            if (option == null) {
                return;
            }
            if (option.isEmpty()) {
                break;
            }
            options.add(option);
        }

        String key = ask("key");
        if (key == null) {
            return;
        }

        StringBuilder command = new StringBuilder("add-mcq ")
                .append(id).append(" ")
                .append(topicId).append(" ")
                .append(cloId).append(" ")
                .append(difficulty).append(" ")
                .append(marks).append(" |")
                .append(stem).append("|");
        for (String option : options) {
            command.append(" ").append(option).append("|");
        }
        command.append(" ").append(key);
        processCommand(command.toString());
    }

    private String ask(String label) {
        view.printPrompt(label);
        if (!input.hasNextLine()) {
            stopped = true;
            return null;
        }
        return input.nextLine().trim();
    }

    private void processCommand(String line) {
        String trimmed = line.trim();
        if (trimmed.isEmpty()) {
            return;
        }

        String[] commandTokens = trimmed.split("\\s+");
        String command = commandTokens[0];
        if ("exit".equals(command)) {
            stopped = true;
            return;
        }

        if ("course".equals(command)) {
            processCourseCommand(trimmed);
            return;
        }

        if (bank.getCourse() == null) {
            view.printStatus("INVALID");
            return;
        }

        if ("add-topic".equals(command)) {
            processTopicCommand(trimmed);
        } else if ("add-clo".equals(command)) {
            processCloCommand(trimmed);
        } else if ("add-mcq".equals(command)) {
            processQuestionCommand(trimmed);
        } else if ("list-topic".equals(command) && commandTokens.length == 1) {
            view.printTopics(bank.getCourse().getTopics());
        } else if ("list-clo".equals(command) && commandTokens.length == 1) {
            view.printClos(bank.getCourse().getClos());
        } else if ("list".equals(command) && commandTokens.length == 1) {
            view.printQuestions(bank.getQuestions());
        } else if ("find".equals(command)) {
            processFindCommand(commandTokens);
        } else if ("remove-topic".equals(command)) {
            processRemoveTopicCommand(commandTokens);
        } else if ("remove-clo".equals(command)) {
            processRemoveCloCommand(commandTokens);
        } else if ("remove".equals(command)) {
            processRemoveQuestionCommand(commandTokens);
        } else {
            view.printStatus("INVALID");
        }
    }

    private void processCourseCommand(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length != 3 || !parts[2].trim().isEmpty()) {
            view.printStatus("INVALID");
            return;
        }

        String[] tokens = parts[0].trim().split("\\s+");
        String name = parts[1].trim();
        if (tokens.length != 3 || !isToken(tokens[1])
                || !("en".equals(tokens[2]) || "vi".equals(tokens[2]))
                || name.isEmpty()) {
            view.printStatus("INVALID");
            return;
        }

        view.printStatus(bank.addCourse(tokens[1], name, tokens[2]));
    }

    private void processTopicCommand(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length != 3 || !parts[2].trim().isEmpty()) {
            view.printStatus("INVALID");
            return;
        }

        String[] tokens = parts[0].trim().split("\\s+");
        String title = parts[1].trim();
        if (tokens.length != 2 || !isToken(tokens[1]) || title.isEmpty()) {
            view.printStatus("INVALID");
            return;
        }

        view.printStatus(bank.addTopic(tokens[1], title));
    }

    private void processCloCommand(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length != 3 || !parts[2].trim().isEmpty()) {
            view.printStatus("INVALID");
            return;
        }

        String[] tokens = parts[0].trim().split("\\s+");
        String text = parts[1].trim();
        if (tokens.length != 2 || !isToken(tokens[1]) || text.isEmpty()) {
            view.printStatus("INVALID");
            return;
        }

        view.printStatus(bank.addClo(tokens[1], text));
    }

    private void processQuestionCommand(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length < 5 || parts.length > 7) {
            view.printStatus("INVALID");
            return;
        }

        String[] tokens = parts[0].trim().split("\\s+");
        String stem = parts[1].trim();
        int optionCount = parts.length - 3;
        String key = parts[parts.length - 1].trim();
        if (tokens.length != 6 || !isToken(tokens[1]) || !isToken(tokens[2])
                || !isToken(tokens[3]) || !isToken(tokens[4])
                || !isToken(tokens[5]) || stem.isEmpty()
                || optionCount < 2 || optionCount > 4
                || !isDifficulty(tokens[4]) || !key.matches("[A-D]")) {
            view.printStatus("INVALID");
            return;
        }

        int marks;
        try {
            marks = Integer.parseInt(tokens[5]);
        } catch (NumberFormatException exception) {
            view.printStatus("INVALID");
            return;
        }
        if (marks <= 0 || key.charAt(0) - 'A' >= optionCount) {
            view.printStatus("INVALID");
            return;
        }

        List<String> optionTexts = new ArrayList<>();
        for (int i = 2; i < parts.length - 1; i++) {
            String option = parts[i].trim();
            if (option.isEmpty()) {
                view.printStatus("INVALID");
                return;
            }
            optionTexts.add(option);
        }

        Question existing = bank.lookup(tokens[1]);
        if (existing != null) {
            view.printStatus("DUPLICATE");
            return;
        }
        if (bank.lookupTopic(tokens[2]) == null || bank.lookupClo(tokens[3]) == null) {
            view.printStatus("INVALID");
            return;
        }

        McqQuestion question = new McqQuestion(
                tokens[1],
                tokens[2],
                tokens[3],
                tokens[4],
                marks,
                stem,
                optionTexts,
                key
        );
        view.printStatus(bank.addQuestion(question));
    }

    private void processFindCommand(String[] tokens) {
        if (tokens.length != 2 || !isToken(tokens[1])) {
            view.printStatus("INVALID");
            return;
        }

        Question question = bank.lookup(tokens[1]);
        if (question == null) {
            view.printStatus("NOT FOUND");
        } else {
            view.printQuestion(question);
        }
    }

    private void processRemoveTopicCommand(String[] tokens) {
        if (tokens.length != 2 || !isToken(tokens[1])) {
            view.printStatus("INVALID");
            return;
        }
        view.printStatus(bank.removeTopic(tokens[1]));
    }

    private void processRemoveCloCommand(String[] tokens) {
        if (tokens.length != 2 || !isToken(tokens[1])) {
            view.printStatus("INVALID");
            return;
        }
        view.printStatus(bank.removeClo(tokens[1]));
    }

    private void processRemoveQuestionCommand(String[] tokens) {
        if (tokens.length != 2 || !isToken(tokens[1])) {
            view.printStatus("INVALID");
            return;
        }
        view.printStatus(bank.removeQuestion(tokens[1]));
    }

    private boolean isToken(String value) {
        return !value.isEmpty() && !value.matches(".*\\s+.*");
    }

    private boolean isDifficulty(String value) {
        return "easy".equals(value) || "medium".equals(value) || "hard".equals(value);
    }

    private void showMenu() {
        if (menu == Menu.QUESTION_BANK) {
            Course course = bank.getCourse();
            String courseLine = course == null
                    ? "course: none"
                    : "course: " + course.getCode() + " " + course.getLanguage()
                            + " |" + course.getName() + "|";
            view.printMenu("QuestionBank Menu", courseLine, new String[] {"course", "quit"});
        } else if (menu == Menu.COURSE) {
            view.printMenu("Course Menu", null,
                    new String[] {"add", "list", "remove", "find", "select", "x", "quit"});
        } else if (menu == Menu.SELECTED_COURSE) {
            view.printMenu("Course Menu", formatSelectedCourse(),
                    new String[] {"topic", "clo", "question", "x", "quit"});
        } else if (menu == Menu.TOPIC) {
            view.printMenu("Topic Menu", null,
                    new String[] {"add", "list", "remove", "find", "x", "quit"});
        } else if (menu == Menu.CLO) {
            view.printMenu("CLO Menu", null,
                    new String[] {"add", "list", "remove", "find", "x", "quit"});
        } else if (menu == Menu.QUESTION) {
            view.printMenu("Question Menu", null,
                    new String[] {"add", "list", "remove", "find", "x", "quit"});
        }
        view.printChoicePrompt();
    }

    private String formatSelectedCourse() {
        Course course = bank.getCourse();
        return course.getCode() + " " + course.getLanguage() + " |" + course.getName() + "|";
    }

    private enum Menu {
        QUESTION_BANK,
        COURSE,
        SELECTED_COURSE,
        TOPIC,
        CLO,
        QUESTION
    }
}
