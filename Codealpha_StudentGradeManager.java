import java.util.*;


public class StudentGradeManager
 {

    // ---- Data Model -----------------------------------------------------

    static class SubjectGrade {
        String subject;
        double score;

        SubjectGrade(String subject, double score) {
            this.subject = subject;
            this.score   = score;
        }

        public String toString() {
            return String.format("%-20s  %.1f / 100", subject, score);
        }
    }

    static class Student {
        String id;
        String name;
        ArrayList<SubjectGrade> grades;

        Student(String id, String name) {
            this.id     = id;
            this.name   = name;
            this.grades = new ArrayList<SubjectGrade>();
        }

        void addGrade(String subject, double score) {
            grades.add(new SubjectGrade(subject, score));
        }

        double average() {
            if (grades.isEmpty()) return 0.0;
            double sum = 0;
            for (SubjectGrade g : grades) sum += g.score;
            return sum / grades.size();
        }

        double highest() {
            if (grades.isEmpty()) return 0.0;
            double max = grades.get(0).score;
            for (SubjectGrade g : grades)
                if (g.score > max) max = g.score;
            return max;
        }

        double lowest() {
            if (grades.isEmpty()) return 0.0;
            double min = grades.get(0).score;
            for (SubjectGrade g : grades)
                if (g.score < min) min = g.score;
            return min;
        }

        String letterGrade() {
            double avg = average();
            if (avg >= 90) return "A+";
            if (avg >= 80) return "A";
            if (avg >= 70) return "B";
            if (avg >= 60) return "C";
            if (avg >= 50) return "D";
            return "F";
        }

        boolean isPassing() {
            return average() >= 50;
        }

        public String toString() {
            return String.format("[%s] %s - Avg: %.1f (%s)", id, name, average(), letterGrade());
        }
    }

    // ---- Global State ---------------------------------------------------

    static ArrayList<Student> students = new ArrayList<Student>();
    static Scanner sc = new Scanner(System.in);

    // ---- Entry Point ----------------------------------------------------

    public static void main(String[] args) {
        loadSampleData();
        System.out.println("\n+======================================+");
        System.out.println("|     Student Grade Manager  v1.0      |");
        System.out.println("+======================================+");

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("Choice: ");
            switch (choice) {
                case 1:
                    addStudent();
                    break;
                case 2:
                    viewAllStudents();
                    break;
                case 3:
                    searchStudent();
                    break;
                case 4:
                    editStudent();
                    break;
                case 5:
                    removeStudent();
                    break;
                case 6:
                    printSummaryReport();
                    break;
                case 7:
                    printClassStatistics();
                    break;
                case 8:
                    System.out.println("\n  Goodbye!\n");
                    running = false;
                    break;
                default:
                    System.out.println("  Invalid choice. Try again.");
            }
        }
        sc.close();
    }

    // ---- Menus ----------------------------------------------------------

    static void printMainMenu() {
        System.out.println("\n+---------------------------------+");
        System.out.println("|           MAIN MENU             |");
        System.out.println("+---------------------------------+");
        System.out.println("|  1. Add Student                 |");
        System.out.println("|  2. View All Students           |");
        System.out.println("|  3. Search Student              |");
        System.out.println("|  4. Edit Student                |");
        System.out.println("|  5. Remove Student              |");
        System.out.println("|  6. Summary Report              |");
        System.out.println("|  7. Class Statistics            |");
        System.out.println("|  8. Exit                        |");
        System.out.println("+---------------------------------+");
    }

    // ---- Feature: Add Student -------------------------------------------

    static void addStudent() {
        System.out.println("\n-- Add New Student ---------------------");
        String id = readString("  Student ID : ");
        if (findById(id) != null) {
            System.out.println("  ERROR: ID already exists.");
            return;
        }
        String name = readString("  Full Name  : ");
        Student s = new Student(id, name);

        System.out.println("  Enter subjects and scores (type 'done' to finish):");
        while (true) {
            String sub = readString("  Subject name (or 'done'): ");
            if (sub.equalsIgnoreCase("done")) break;
            double score = readScore("  Score for " + sub + " (0-100): ");
            s.addGrade(sub, score);
            System.out.println("  OK: Added " + sub + " = " + score);
        }

        if (s.grades.isEmpty()) {
            System.out.println("  ERROR: No grades entered. Student not saved.");
            return;
        }

        students.add(s);
        System.out.println("\n  OK: Student added: " + s);
    }

    // ---- Feature: View All Students -------------------------------------

    static void viewAllStudents() {
        System.out.println("\n-- All Students (" + students.size() + ") -------------------");
        if (students.isEmpty()) {
            System.out.println("  No students yet.");
            return;
        }
        printTableHeader();
        for (int i = 0; i < students.size(); i++) {
            printTableRow(students.get(i));
        }
        printTableFooter();
    }

    // ---- Feature: Search ------------------------------------------------

    static void searchStudent() {
        System.out.println("\n-- Search Student ----------------------");
        String q = readString("  Search (name or ID): ").toLowerCase();
        boolean found = false;
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            if (s.name.toLowerCase().contains(q) || s.id.toLowerCase().contains(q)) {
                printStudentDetail(s);
                found = true;
            }
        }
        if (!found) System.out.println("  No results for: " + q);
    }

    // ---- Feature: Edit Student ------------------------------------------

    static void editStudent() {
        System.out.println("\n-- Edit Student ------------------------");
        String id = readString("  Student ID to edit: ");
        Student s = findById(id);
        if (s == null) {
            System.out.println("  ERROR: Student not found.");
            return;
        }

        System.out.println("  Found: " + s);
        System.out.println("  1. Edit name");
        System.out.println("  2. Add a subject/score");
        System.out.println("  3. Update a subject score");
        System.out.println("  4. Remove a subject");
        System.out.println("  0. Cancel");

        int choice = readInt("  Action: ");
        switch (choice) {
            case 1:
                String newName = readString("  New name: ");
                s.name = newName;
                System.out.println("  OK: Name updated.");
                break;
            case 2:
                String sub = readString("  Subject: ");
                double score = readScore("  Score  : ");
                s.addGrade(sub, score);
                System.out.println("  OK: Subject added.");
                break;
            case 3:
                if (s.grades.isEmpty()) {
                    System.out.println("  No subjects.");
                    break;
                }
                listGrades(s);
                int idxU = readInt("  Subject # to update (1-" + s.grades.size() + "): ") - 1;
                if (idxU < 0 || idxU >= s.grades.size()) {
                    System.out.println("  ERROR: Invalid selection.");
                    break;
                }
                double ns = readScore("  New score: ");
                s.grades.get(idxU).score = ns;
                System.out.println("  OK: Score updated.");
                break;
            case 4:
                if (s.grades.isEmpty()) {
                    System.out.println("  No subjects.");
                    break;
                }
                listGrades(s);
                int idxR = readInt("  Subject # to remove (1-" + s.grades.size() + "): ") - 1;
                if (idxR < 0 || idxR >= s.grades.size()) {
                    System.out.println("  ERROR: Invalid selection.");
                    break;
                }
                System.out.println("  OK: Removed: " + s.grades.remove(idxR).subject);
                break;
            case 0:
                System.out.println("  Cancelled.");
                break;
            default:
                System.out.println("  ERROR: Invalid choice.");
        }
    }

    // ---- Feature: Remove Student ----------------------------------------

    static void removeStudent() {
        System.out.println("\n-- Remove Student ----------------------");
        String id = readString("  Student ID to remove: ");
        Student s = findById(id);
        if (s == null) {
            System.out.println("  ERROR: Student not found.");
            return;
        }
        System.out.print("  Confirm remove \"" + s.name + "\"? (y/n): ");
        String confirm = sc.nextLine().trim();
        if (confirm.equalsIgnoreCase("y")) {
            students.remove(s);
            System.out.println("  OK: Student removed.");
        } else {
            System.out.println("  Cancelled.");
        }
    }

    // ---- Feature: Summary Report ----------------------------------------

    static void printSummaryReport() {
        System.out.println("\n+==================================================================+");
        System.out.println("|                  STUDENT SUMMARY REPORT                         |");
        System.out.println("+==================================================================+");

        if (students.isEmpty()) {
            System.out.println("|  No students enrolled.                                          |");
            System.out.println("+==================================================================+");
            return;
        }

        ArrayList<Student> sorted = new ArrayList<Student>(students);
        Collections.sort(sorted, new Comparator<Student>() {
            public int compare(Student a, Student b) {
                return Double.compare(b.average(), a.average());
            }
        });

        System.out.printf("|  %-4s  %-20s  %-8s  %-7s  %-7s  %-6s  %-5s |%n",
                "Rank", "Name", "ID", "Average", "Highest", "Lowest", "Grade");
        System.out.println("+==================================================================+");

        for (int i = 0; i < sorted.size(); i++) {
            Student s = sorted.get(i);
            System.out.printf("|  %-4d  %-20s  %-8s  %-7.1f  %-7.1f  %-7.1f  %-5s |%n",
                    i + 1,
                    truncate(s.name, 20),
                    truncate(s.id, 8),
                    s.average(),
                    s.highest(),
                    s.lowest(),
                    s.letterGrade());
        }

        System.out.println("+==================================================================+");
        printClassStatistics();
    }

    // ---- Feature: Class Statistics --------------------------------------

    static void printClassStatistics() {
        System.out.println("\n-- Class Statistics --------------------");
        if (students.isEmpty()) {
            System.out.println("  No data.");
            return;
        }

        double classAvg = 0;
        for (int i = 0; i < students.size(); i++) classAvg += students.get(i).average();
        classAvg /= students.size();

        double globalHigh = Double.MIN_VALUE, globalLow = Double.MAX_VALUE;
        String highStudent = "", lowStudent = "";
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            for (int j = 0; j < s.grades.size(); j++) {
                SubjectGrade g = s.grades.get(j);
                if (g.score > globalHigh) { globalHigh = g.score; highStudent = s.name; }
                if (g.score < globalLow)  { globalLow  = g.score; lowStudent  = s.name; }
            }
        }

        int ap = 0, a = 0, b = 0, c = 0, d = 0, f = 0;
        for (int i = 0; i < students.size(); i++) {
            String lg = students.get(i).letterGrade();
            if      (lg.equals("A+")) ap++;
            else if (lg.equals("A"))  a++;
            else if (lg.equals("B"))  b++;
            else if (lg.equals("C"))  c++;
            else if (lg.equals("D"))  d++;
            else                      f++;
        }

        int passing = 0;
        for (int i = 0; i < students.size(); i++)
            if (students.get(i).isPassing()) passing++;

        System.out.printf("  Total students    : %d%n", students.size());
        System.out.printf("  Class average     : %.2f%n", classAvg);
        System.out.printf("  Highest score     : %.1f  (%s)%n", globalHigh, highStudent);
        System.out.printf("  Lowest score      : %.1f  (%s)%n", globalLow,  lowStudent);
        System.out.printf("  Pass rate         : %.0f%% (%d/%d passing)%n",
                (passing * 100.0 / students.size()), passing, students.size());
        System.out.println();
        System.out.println("  Grade Distribution:");
        printBar("A+", ap, students.size());
        printBar("A ", a,  students.size());
        printBar("B ", b,  students.size());
        printBar("C ", c,  students.size());
        printBar("D ", d,  students.size());
        printBar("F ", f,  students.size());
    }

    // ---- Student Detail View --------------------------------------------

    static void printStudentDetail(Student s) {
        System.out.println("\n  +---------------------------------------+");
        System.out.printf("  |  %s  [%s]%n", s.name, s.id);
        System.out.println("  +---------------------------------------+");
        for (int i = 0; i < s.grades.size(); i++) {
            SubjectGrade g = s.grades.get(i);
            System.out.printf("  |  %d. %-20s  %5.1f  %s%n",
                    i + 1, g.subject, g.score, scoreBar(g.score));
        }
        System.out.println("  +---------------------------------------+");
        System.out.printf("  |  Average: %-6.1f | High: %-5.1f | Low: %-5.1f%n",
                s.average(), s.highest(), s.lowest());
        System.out.printf("  |  Grade  : %s  (%s)%n",
                s.letterGrade(), s.isPassing() ? "PASS" : "FAIL");
        System.out.println("  +---------------------------------------+");
    }

    // ---- Table Helpers --------------------------------------------------

    static void printTableHeader() {
        System.out.println("\n  +-----------+----------------------+---------+---------+---------+-------+");
        System.out.println("  |    ID     |       Name           | Average | Highest |  Lowest | Grade |");
        System.out.println("  +-----------+----------------------+---------+---------+---------+-------+");
    }

    static void printTableRow(Student s) {
        System.out.printf("  | %-9s | %-20s | %7.1f | %7.1f | %7.1f | %-5s |%n",
                truncate(s.id, 9),
                truncate(s.name, 20),
                s.average(),
                s.highest(),
                s.lowest(),
                s.letterGrade());
    }

    static void printTableFooter() {
        System.out.println("  +-----------+----------------------+---------+---------+---------+-------+");
    }

    static void listGrades(Student s) {
        for (int i = 0; i < s.grades.size(); i++) {
            System.out.printf("  %d. %s%n", i + 1, s.grades.get(i));
        }
    }

    // ---- Utility Helpers ------------------------------------------------

    static Student findById(String id) {
        for (int i = 0; i < students.size(); i++)
            if (students.get(i).id.equalsIgnoreCase(id)) return students.get(i);
        return null;
    }

    static String truncate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 1) + ".";
    }

    static String scoreBar(double score) {
        int filled = (int) (score / 10);
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < 10; i++) sb.append(i < filled ? "#" : "-");
        sb.append("]");
        return sb.toString();
    }

    static void printBar(String label, int count, int total) {
        int width = (total == 0) ? 0 : (count * 20 / total);
        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < width; i++) bar.append("#");
        System.out.printf("    %s  [%-20s] %d%n", label, bar.toString(), count);
    }

    static String readString(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("  ERROR: Enter a valid number.");
            }
        }
    }

    static double readScore(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double v = Double.parseDouble(sc.nextLine().trim());
                if (v >= 0 && v <= 100) return v;
                System.out.println("  ERROR: Score must be 0-100.");
            } catch (NumberFormatException e) {
                System.out.println("  ERROR: Enter a valid number.");
            }
        }
    }

    // ---- Sample Data ----------------------------------------------------

    static void loadSampleData() {
        Student s1 = new Student("STU001", "Arjun Sharma");
        s1.addGrade("Mathematics", 88);
        s1.addGrade("Physics",     92);
        s1.addGrade("Chemistry",   79);
        s1.addGrade("English",     85);
        students.add(s1);

        Student s2 = new Student("STU002", "Priya Patel");
        s2.addGrade("Mathematics", 95);
        s2.addGrade("Physics",     87);
        s2.addGrade("Chemistry",   91);
        s2.addGrade("English",     93);
        students.add(s2);

        Student s3 = new Student("STU003", "Rahul Verma");
        s3.addGrade("Mathematics", 72);
        s3.addGrade("Physics",     68);
        s3.addGrade("Chemistry",   75);
        s3.addGrade("English",     80);
        students.add(s3);

        Student s4 = new Student("STU004", "Sneha Gupta");
        s4.addGrade("Mathematics", 83);
        s4.addGrade("Physics",     76);
        s4.addGrade("Chemistry",   88);
        s4.addGrade("English",     90);
        students.add(s4);

        Student s5 = new Student("STU005", "Rohan Das");
        s5.addGrade("Mathematics", 61);
        s5.addGrade("Physics",     70);
        s5.addGrade("Chemistry",   65);
        s5.addGrade("English",     73);
        students.add(s5);
    }
}
