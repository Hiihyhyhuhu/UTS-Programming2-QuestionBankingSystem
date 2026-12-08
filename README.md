# QuestionBank Project

- **Subject:** 48024 - Programming 2
- **Student ID:** 26227342
- **Student Name:** Chanh Hy Tran

## Run on Part A console

This JavaFX application builds on the Part A bank and follows MVC:

- `questionbank.model` contains the course, catalogue, questions, and bank.
- `questionbank.view` builds the main window and question-entry forms.
- `questionbank.controller` handles the window actions and loads `data/questions.txt`.
- `questionbank.App` starts the JavaFX application.
- `questionbank.ConsoleApp` retains the Part A command-line application.

The project uses Java 17 and JavaFX. Set `JAVAFX_LIB` to the JavaFX `lib` directory on your computer, then run these commands from the project folder in Bash:

```bash
export JAVAFX_LIB=/path/to/javafx-sdk/lib
mkdir -p out
mapfile -d '' sources < <(find src -type f -name '*.java' -print0)
javac --module-path "$JAVAFX_LIB" --add-modules javafx.controls,javafx.fxml \
  -d out "${sources[@]}"
java --module-path "$JAVAFX_LIB" --add-modules javafx.controls,javafx.fxml \
  -cp "out:src" questionbank.App
```

The window opens with an empty bank. Press **Load** to load the sample records
from `data/questions.txt`. The loader checks the classpath resource
`/data/questions.txt` first, then the working-directory file.

## Sample validation testcases for Part A

```bash
java --module-path "$JAVAFX_LIB" --add-modules javafx.controls,javafx.fxml \
  -cp out questionbank.ConsoleApp <<'EOF'
course 48024 en |Programming 2|
add-topic lists |Linked lists|
add-clo L.O.3 |Use a list to store many items.|
add-mcq Q1 lists L.O.3 easy 2 |Which structure is fastest for index k?| ArrayList|LinkedList|HashMap |A
list-topic
list-clo
list
find Q1
remove-topic lists
remove Q1
remove-topic lists
exit
EOF
```

Expected output:

```text
OK
OK
OK
OK
lists |Linked lists|
L.O.3 |Use a list to store many items.|
Q1 MCQ lists L.O.3 easy 2 |Which structure is fastest for index k?| A
Q1 MCQ lists L.O.3 easy 2 |Which structure is fastest for index k?| ArrayList|LinkedList|HashMap |A
INVALID
OK
OK
```

## Run the Part B window

For the Part B window, the table is updated by the bank's observable question list. The topic filter is case-sensitive and does not remove questions from the bank. Select a row to display its stem and answer options.