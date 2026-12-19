import java.util.ArrayList;
import java.util.Scanner;

// Interface: any class that can print its own details
interface Displayable {
    void display();
}

// Abstract class: common structure of every question type
abstract class Question {
    private final String text;
    private final int marks;

    Question(String text, int marks) {
        this.text = text;
        this.marks = marks;
    }

    public String getText() { return text; }
    public int getMarks() { return marks; }

    // Each question type decides these behaviours itself (polymorphism)
    public abstract String getType();
    public abstract boolean isValidAnswer(String answer);
    public abstract boolean isCorrect(String answer);
    public abstract void print(int number);

    // Heading line shared by every question type
    protected void printHeading(int number) {
        System.out.println("Q" + number + ". [" + getType() + " | " + marks
                + (marks == 1 ? " mark] " : " marks] ") + text);
    }
}

// Inheritance: three concrete question types extend Question
class McqQuestion extends Question {
    private final String[] options;
    private final char correct;

    McqQuestion(String text, int marks, String[] options, char correct) {
        super(text, marks);
        this.options = options;
        this.correct = correct;
    }

    public String getType() { return "MCQ"; }

    public boolean isValidAnswer(String answer) {
        return answer.length() == 1

               && "ABCD".indexOf(answer.toUpperCase().charAt(0)) >= 0;
    }

    public boolean isCorrect(String answer) {
        return answer.toUpperCase().charAt(0) == correct;
    }

    public void print(int number) {
        printHeading(number);
        StringBuilder line = new StringBuilder("   ");
        for (int i = 0; i < options.length; i++) {
            line.append((char) ('A' + i)).append(") ");
            line.append(options[i]).append(" ");
        }
        System.out.println(line.toString().stripTrailing());
    }
}

class TrueFalseQuestion extends Question {
    private final boolean correct;

    TrueFalseQuestion(String text, int marks, boolean correct) {
        super(text, marks);
        this.correct = correct;
    }

    public String getType() { return "T/F"; }

    public boolean isValidAnswer(String answer) {
        return answer.equalsIgnoreCase("T") || answer.equalsIgnoreCase("F");
    }

    public boolean isCorrect(String answer) {
        return answer.equalsIgnoreCase("T") == correct;
    }

    public void print(int number) {
        printHeading(number);
        System.out.println("   Enter T for True or F for False");
    }
}

class FillBlankQuestion extends Question {
    private final String correct;

    FillBlankQuestion(String text, int marks, String correct) {
        super(text, marks);
        this.correct = correct;
    }

    public String getType() { return "FILL"; }

    public boolean isValidAnswer(String answer) { return !answer.isEmpty(); }

    public boolean isCorrect(String answer) {
        return answer.equalsIgnoreCase(correct);
    }

    public void print(int number) {
        printHeading(number);
        System.out.println("   Type the missing word");
    }
}

class Student {
    private final String name;
    private final String rollNo;

    Student(String name, String rollNo) {
        this.name = name;
        this.rollNo = rollNo;
    }

    public String getName() { return name; }
    public String getRollNo() { return rollNo; }
}

class Exam implements Displayable {
    private final int examId;
    private final String title, subject;
    private final int duration;
    private final double negativeMark;
    private final ArrayList<Question> questions = new ArrayList<>();

    Exam(int examId, String title, String subject, int duration,
         double negativeMark) {
        this.examId = examId;
        this.title = title;
        this.subject = subject;
        this.duration = duration;
        this.negativeMark = negativeMark;
    }

    public int getExamId() { return examId; }
    public String getTitle() { return title; }
    public String getSubject() { return subject; }
    public int getDuration() { return duration; }
    public double getNegativeMark() { return negativeMark; }
    public ArrayList<Question> getQuestions() { return questions; }

    public void addQuestion(Question q) { questions.add(q); }

    public int getTotalMarks() {
        int total = 0;
        for (Question q : questions) {
            total += q.getMarks();
        }
        return total;
    }

    public static void printHeader() {
        System.out.printf("%-7s %-23s %-16s %-8s %3s %5s %4s%n",
                "ExamID", "Title", "Subject", "Time", "Qs", "Marks", "Neg");
    }

    public void display() {

        System.out.printf("%-7d %-23s %-16s %-8s %3d %5d %4.2f%n", examId, title,
                subject, duration + " min", questions.size(),
                getTotalMarks(), negativeMark);
    }
}

class Result implements Displayable {
    private static int counter = 1000;      // shared by all results
    private final String resultId;
    private final Student student;
    private final Exam exam;
    private final int correct, wrong, skipped;
    private final double score;

    Result(Student student, Exam exam, int correct, int wrong, int skipped,
           double score) {
        this.resultId = "RES" + (++counter);
        this.student = student;
        this.exam = exam;
        this.correct = correct;
        this.wrong = wrong;
        this.skipped = skipped;
        this.score = score;
    }

    public String getResultId() { return resultId; }
    public Student getStudent() { return student; }
    public Exam getExam() { return exam; }
    public double getScore() { return score; }

    public double getPercentage() { return score * 100 / exam.getTotalMarks(); }

    public String getGrade() {
        double p = getPercentage();
        if (p >= 90) return "A+";
        else if (p >= 75) return "A";
        else if (p >= 60) return "B";
        else if (p >= 50) return "C";
        else if (p >= 40) return "D";
        else return "F";
    }

    public boolean isPassed() { return getPercentage() >= 40; }

    public void display() {
        System.out.println("=".repeat(50));
        System.out.printf(" %-27s RESULT ID: %s%n", "RESULT CARD", resultId);
        System.out.println("=".repeat(50));
        System.out.println(" Student : " + student.getName()
                + " (" + student.getRollNo() + ")");
        System.out.println(" Exam    : " + exam.getExamId()
                + " - " + exam.getTitle());
        System.out.println(" Subject : " + exam.getSubject());
        System.out.println("-".repeat(50));
        System.out.printf(" Correct : %d    Wrong : %d  Skipped : %d%n",
                correct, wrong, skipped);
        System.out.printf(" Score   : %.2f / %d%n", score, exam.getTotalMarks());
        System.out.printf(" Percent : %.2f %%%n", getPercentage());

        System.out.println(" Grade   : " + getGrade());
        System.out.println(" Status : " + (isPassed() ? "PASS" : "FAIL"));
        System.out.println("=".repeat(50));
    }
}

class ExamSystem {
    private final ArrayList<Exam> exams = new ArrayList<>();
    private final ArrayList<Result> results = new ArrayList<>();

    ExamSystem() {
        Exam e1 = new Exam(101, "Java Fundamentals", "Java Programming", 10, 0.25);
        e1.addQuestion(new McqQuestion(
                "Which keyword is used to inherit a class in Java?", 2,
                new String[]{"implements", "extends", "inherits", "super"}, 'B'));
        e1.addQuestion(new TrueFalseQuestion(
                "Java supports multiple inheritance of classes.", 2, false));
        e1.addQuestion(new McqQuestion(
                "Which of these is NOT a primitive data type?", 2,
                new String[]{"int", "boolean", "String", "double"}, 'C'));
        e1.addQuestion(new FillBlankQuestion(
                "The method that starts a Java program is ______.", 2, "main"));
        e1.addQuestion(new McqQuestion(
                "Which keyword is used to create an object in Java?", 2,
                new String[]{"this", "new", "class", "static"}, 'B'));

        Exam e2 = new Exam(102, "Cyber Security Basics", "Cyber Security", 10, 0.50);
        e2.addQuestion(new McqQuestion(
                "What does the letter C in the CIA triad stand for?", 2,
                new String[]{"Control", "Confidentiality", "Cryptography",
                             "Compliance"}, 'B'));
        e2.addQuestion(new TrueFalseQuestion(
                "A firewall monitors and filters network traffic.", 2, true));
        e2.addQuestion(new McqQuestion(
                "Which attack tries every possible password?", 2,
                new String[]{"Phishing", "Brute force", "Spoofing", "Sniffing"}, 'B'));
        e2.addQuestion(new FillBlankQuestion(
                "Converting plain text to cipher text is called ______.", 2,
                "encryption"));
        e2.addQuestion(new McqQuestion(
                "Which of the following is a symmetric algorithm?", 2,
                new String[]{"RSA", "ECC", "AES", "DSA"}, 'C'));

        Exam e3 = new Exam(103, "Data Structures Basics", "Data Structures", 10, 0.0);
        e3.addQuestion(new McqQuestion(
                "Which data structure works on the LIFO principle?", 2,
                new String[]{"Queue", "Stack", "Array", "Tree"}, 'B'));
        e3.addQuestion(new TrueFalseQuestion(
                "A queue follows the FIFO principle.", 1, true));
        e3.addQuestion(new McqQuestion(
                "What is the time complexity of binary search?", 2,
                new String[]{"O(n)", "O(n log n)", "O(log n)", "O(1)"}, 'C'));
        e3.addQuestion(new FillBlankQuestion(
                "A tree with at most two children is a ______ tree.", 2, "binary"));
        e3.addQuestion(new McqQuestion(
                "Which of these is a non-linear data structure?", 3,
                new String[]{"Array", "Stack", "Queue", "Tree"}, 'D'));

    exams.add(e1);
    exams.add(e2);
    exams.add(e3);
}

public ArrayList<Exam> getExams() { return exams; }

public ArrayList<Exam> search(String keyword) {
    ArrayList<Exam> found = new ArrayList<>();
    for (Exam e : exams) {
        if (e.getSubject().toLowerCase().contains(keyword.toLowerCase())
                || e.getTitle().toLowerCase().contains(keyword.toLowerCase())) {
            found.add(e);
        }
    }
    return found;
}

public Exam findExam(int examId) {
    for (Exam e : exams) {
        if (e.getExamId() == examId) return e;
    }
    return null;
}

public Result findResult(String resultId) {
    for (Result r : results) {
        if (r.getResultId().equalsIgnoreCase(resultId)) return r;
    }
    return null;
}

public boolean hasAttempted(String rollNo, int examId) {
    for (Result r : results) {
        if (r.getStudent().getRollNo().equals(rollNo)
                && r.getExam().getExamId() == examId) {
            return true;
        }
    }
    return false;
}

public Result evaluate(Student student, Exam exam, ArrayList<String> answers) {
    int correct = 0, wrong = 0, skipped = 0;
    double score = 0;
    for (int i = 0; i < exam.getQuestions().size(); i++) {
        Question q = exam.getQuestions().get(i);
        String answer = answers.get(i);
        if (answer.equalsIgnoreCase("S")) {
            skipped++;
        } else if (q.isCorrect(answer)) {
            correct++;
            score += q.getMarks();
        } else {
            wrong++;
            score -= exam.getNegativeMark();     // negative marking
        }
    }

        if (score < 0) score = 0;                    // score is never below zero
        Result result = new Result(student, exam, correct, wrong, skipped, score);
        results.add(result);
        return result;
    }

    public ArrayList<Result> getLeaderboard(Exam exam) {
        ArrayList<Result> list = new ArrayList<>();
        for (Result r : results) {
            if (r.getExam() == exam) list.add(r);
        }
        list.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));
        return list;
    }
}

public class OnlineExaminationSystem {
    static Scanner sc = new Scanner(System.in);

    static int readInt(String message) {
        while (true) {
            System.out.print(message);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a number.");
            }
        }
    }

    static String readText(String message) {
        System.out.print(message);
        return sc.nextLine().trim();
    }

    static void searchExams(ExamSystem system) {
        ArrayList<Exam> found = system.search(readText("Enter subject or title: "));
        if (found.isEmpty()) {
            System.out.println("No exams found!");
        } else {
            Exam.printHeader();
            for (Exam e : found) e.display();
        }
    }

    static void attemptExam(ExamSystem system) {
        Exam exam = system.findExam(readInt("Enter exam ID: "));
        if (exam == null) {
            System.out.println("Exam not found!");
            return;
        }
        String name = readText("Student name: ");
        String rollNo = readText("Roll number: ").toUpperCase();
        if (!name.matches("[A-Za-z ]+")
                || !rollNo.matches("[0-9]{2}[A-Z][0-9]{2}[A-Z][0-9]{4}")) {
            System.out.println("Invalid student details!");
            return;
        }

    if (system.hasAttempted(rollNo, exam.getExamId())) {
        System.out.println("You have already attempted this exam!");
        return;
    }
    System.out.println("\nStarting exam: " + exam.getTitle()
            + " (" + exam.getDuration() + " min)");
    System.out.printf("Negative marking: %.2f per wrong answer%n",
            exam.getNegativeMark());

    ArrayList<String> answers = new ArrayList<>();
    int number = 1;
    for (Question q : exam.getQuestions()) {
        q.print(number++);
        String answer;
        while (true) {
            answer = readText("Your answer (S to skip): ");
            if (answer.equalsIgnoreCase("S") || q.isValidAnswer(answer)) break;
            System.out.println("Invalid answer! Please try again.");
        }
        answers.add(answer);
    }
    Result result = system.evaluate(new Student(name, rollNo), exam, answers);
    System.out.println("\nExam submitted successfully!");
    result.display();
}

static void showLeaderboard(ExamSystem system) {
    Exam exam = system.findExam(readInt("Enter exam ID: "));
    if (exam == null) {
        System.out.println("Exam not found!");
        return;
    }
    ArrayList<Result> top = system.getLeaderboard(exam);
    if (top.isEmpty()) {
        System.out.println("No attempts yet for this exam!");
        return;
    }
    System.out.printf("%-5s %-9s %-16s %-11s %6s %-5s%n",
            "Rank", "ResultID", "Name", "Roll No", "Score", "Grade");
    int rank = 1;
    for (Result r : top) {
        System.out.printf("%-5d %-9s %-16s %-11s %6.2f %-5s%n", rank++,
                r.getResultId(), r.getStudent().getName(),
                r.getStudent().getRollNo(), r.getScore(), r.getGrade());
    }
}

public static void main(String[] args) {
    ExamSystem system = new ExamSystem();
    int choice;
    do {
         System.out.println();
         System.out.println("===== ONLINE EXAMINATION SYSTEM =====");
         System.out.println("1. View all exams");
         System.out.println("2. Search exams");
         System.out.println("3. Attempt exam");
         System.out.println("4. View result by ID");
         System.out.println("5. View leaderboard");

           System.out.println("0. Exit");
           choice = readInt("Enter your choice: ");

            if (choice == 1) {
                Exam.printHeader();
                for (Exam e : system.getExams()) e.display();
            } else if (choice == 2) {
                searchExams(system);
            } else if (choice == 3) {
                attemptExam(system);
            } else if (choice == 4) {
                Result r = system.findResult(readText("Enter result ID: "));
                if (r == null) System.out.println("Result ID not found!");
                else r.display();
            } else if (choice == 5) {
                showLeaderboard(system);
            } else if (choice != 0) {
                System.out.println("Invalid choice!");
            }
        } while (choice != 0);
        System.out.println("\nThank you for using the system. All the best!");
        sc.close();
    }
}
