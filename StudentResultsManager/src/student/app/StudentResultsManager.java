package student.app;



import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.List;

/**
 * StudentResultsManager.java
 * A self-contained Swing application for managing students, courses, and results.
 * 
 * Features implemented (see comments in code for where each is demonstrated):
 *  - (a) Student, Course, and Result classes using inheritance & interfaces
 *  - (b) Abstraction & encapsulation (private fields + getters/setters, abstract base)
 *  - (c) Method overloading & overriding
 *  - (d) Uses ArrayList, HashMap, LinkedList
 *  - (e) Two custom sorting algorithms (QuickSort by name, BubbleSort by CGPA)
 *  - (f) Linear & Binary search by ID
 *  - (g) Java Swing GUI
 *  - (h) ActionListener, ItemListener, MouseListener
 *  - (i) Displays in JTable and JList
 *  - (j) try-catch for input errors
 *  - (k) JOptionPane error/info messages
 */
public class StudentResultsManager {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new StudentManagerFrame().setVisible(true);
        });
    }
}

// (a,b) Abstraction via abstract Person, interface Identifiable
interface Identifiable {
    String getId();
}

abstract class Person implements Identifiable {
    private String id;
    private String name;

    public Person(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    @Override
    public String toString() { // (c) overriding
        return name + " (" + id + ")";
    }
}

class Student extends Person implements Comparable<Student> { // Comparable default by ID
    private int age;
    private String program;
    private double cgpa;
    private final LinkedList<Result> results = new LinkedList<>(); // (d) LinkedList

    public Student(String id, String name, int age, String program) {
        super(id, name);
        this.age = age;
        this.program = program;
    }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getProgram() { return program; }
    public void setProgram(String program) { this.program = program; }

    public double getCgpa() { return cgpa; }
    public void setCgpa(double cgpa) { this.cgpa = cgpa; }

    public List<Result> getResults() { return Collections.unmodifiableList(results); }

    // (c) Method overloading: addResult(Result) and addResult(Course, double)
    public void addResult(Result r) {
        results.add(r);
    }

    public void addResult(Course c, double score) {
        results.add(new Result(c, score));
    }

    public void recomputeCgpa() {
        if (results.isEmpty()) { setCgpa(0.0); return; }
        double totalQuality = 0.0;
        double totalUnits = 0.0;
        for (Result r : results) {
            totalQuality += r.getGradePoint() * r.getCourse().getUnits();
            totalUnits += r.getCourse().getUnits();
        }
        setCgpa(totalUnits == 0 ? 0.0 : totalQuality / totalUnits);
    }

    @Override
    public int compareTo(Student o) { // by ID for binary search default
        return this.getId().compareToIgnoreCase(o.getId());
    }
}

class Course {
    private String code;
    private String title;
    private int units;

    public Course(String code, String title, int units) {
        this.code = code;
        this.title = title;
        this.units = units;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public int getUnits() { return units; }
    public void setUnits(int units) { this.units = units; }

    @Override
    public String toString() { // (c) overriding
        return code + ": " + title + " (" + units + "u)";
    }
}

class Result {
    private Course course;
    private double score; // 0-100

    public Result(Course course, double score) {
        this.course = course;
        this.score = score;
    }

    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }

    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }

    public String getGrade() {
        double s = score;
        if (s >= 70) return "A";
        if (s >= 60) return "B";
        if (s >= 50) return "C";
        if (s >= 45) return "D";
        if (s >= 40) return "E";
        return "F";
    }

    public double getGradePoint() {
        switch (getGrade()) {
            case "A": return 5.0;
            case "B": return 4.0;
            case "C": return 3.0;
            case "D": return 2.0;
            case "E": return 1.0;
            default: return 0.0;
        }
    }

    @Override
    public String toString() {
        return course.getCode() + ": " + score + " (" + getGrade() + ")";
    }
}

// Repository/service layer
class StudentRepository {
    private final ArrayList<Student> students = new ArrayList<>(); // (d) ArrayList
    private final HashMap<String, Student> byId = new HashMap<>();   // (d) HashMap

    public List<Student> all() { return students; }

    // (c) overloading: add(Student) and add(params...)
    public void add(Student s) {
        byId.put(s.getId(), s);
        students.add(s);
    }

    public void add(String id, String name, int age, String program) {
        add(new Student(id, name, age, program));
    }

    public void update(Student s) {
        byId.put(s.getId(), s);
        // keep same list object for table model; nothing else needed
    }

    public Student getById(String id) { return byId.get(id); }

    public void recomputeAllCgpa() {
        for (Student s : students) {
            s.recomputeCgpa();
        }
    }

    // (f) Linear search by ID
    public Student linearSearchById(String id) {
        for (Student s : students) if (s.getId().equalsIgnoreCase(id)) return s;
        return null;
    }

    // (f) Binary search by ID (requires list sorted by ID)
    public Student binarySearchById(String id) {
        int lo = 0, hi = students.size() - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int cmp = students.get(mid).getId().compareToIgnoreCase(id);
            if (cmp == 0) return students.get(mid);
            if (cmp < 0) lo = mid + 1; else hi = mid - 1;
        }
        return null;
    }

    // (e) Custom QuickSort by name (ascending)
    public void quickSortByName() {
        quickSortByName(0, students.size() - 1);
    }

    private void quickSortByName(int low, int high) {
        if (low >= high) return;
        int i = low, j = high;
        String pivot = students.get(low + (high - low)/2).getName().toLowerCase();
        while (i <= j) {
            while (students.get(i).getName().toLowerCase().compareTo(pivot) < 0) i++;
            while (students.get(j).getName().toLowerCase().compareTo(pivot) > 0) j--;
            if (i <= j) {
                Collections.swap(students, i, j);
                i++; j--;
            }
        }
        if (low < j) quickSortByName(low, j);
        if (i < high) quickSortByName(i, high);
    }

    // (e) Custom BubbleSort by CGPA (descending)
    public void bubbleSortByCgpa() {
        int n = students.size();
        boolean swapped;
        do {
            swapped = false;
            for (int i = 1; i < n; i++) {
                if (students.get(i-1).getCgpa() < students.get(i).getCgpa()) {
                    Collections.swap(students, i-1, i);
                    swapped = true;
                }
            }
            n--;
        } while (swapped);
    }

    // Utility sort by ID (ascending) using Collections.sort via Comparable for preparing binary search
    public void sortById() {
        Collections.sort(students); // relies on Student.compareTo by ID
    }

    // Summaries
    public OptionalDouble classAverageCgpa() {
        return students.stream().mapToDouble(Student::getCgpa).average();
    }

    public Optional<Student> topPerformer() {
        return students.stream().max(Comparator.comparingDouble(Student::getCgpa));
    }
}

// Persistence: CSV save/load (single file) -> students.csv
class FileManager {
    private static final String HEADER = "id,name,age,program,cgpa,results";

    public static void saveToCsv(File file, List<Student> students) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.println(HEADER);
            for (Student s : students) {
                // encode results as courseCode:units:score|...
                StringBuilder rs = new StringBuilder();
                for (Result r : s.getResults()) {
                    if (rs.length() > 0) rs.append('|');
                    rs.append(escape(r.getCourse().getCode())).append(':')
                      .append(r.getCourse().getUnits()).append(':')
                      .append(r.getScore());
                }
                pw.printf("%s,%s,%d,%s,%.4f,%s%n",
                        escape(s.getId()), escape(s.getName()), s.getAge(),
                        escape(s.getProgram()), s.getCgpa(), escape(rs.toString()));
            }
        }
    }

    public static List<Student> loadFromCsv(File file) throws IOException {
        List<Student> list = new ArrayList<>();
        if (!file.exists()) return list;
        List<String> lines = Files.readAllLines(file.toPath());
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (i == 0 && line.startsWith("id,")) continue; // skip header
            String[] cols = splitCsv(line);
            if (cols.length < 6) continue;
            String id = unescape(cols[0]);
            String name = unescape(cols[1]);
            int age = safeInt(unescape(cols[2]), 0);
            String program = unescape(cols[3]);
            double cgpa = safeDouble(unescape(cols[4]), 0.0);
            String resultsStr = unescape(cols[5]);
            Student s = new Student(id, name, age, program);
            if (resultsStr != null && !resultsStr.isEmpty()) {
                String[] parts = resultsStr.split("\\|");
                for (String p : parts) {
                    String[] rparts = p.split(":");
                    if (rparts.length == 3) {
                        String ccode = rparts[0];
                        int units = safeInt(rparts[1], 3);
                        double score = safeDouble(rparts[2], 0.0);
                        s.addResult(new Course(ccode, ccode, units), score);
                    }
                }
            }
            s.recomputeCgpa();
            s.setCgpa(cgpa == 0.0 ? s.getCgpa() : cgpa); // prefer computed if present
            list.add(s);
        }
        return list;
    }

    private static int safeInt(String s, int def) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return def; }
    }
    private static double safeDouble(String s, double def) {
        try { return Double.parseDouble(s.trim()); } catch (Exception e) { return def; }
    }

    private static String escape(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("|")) {
            s = s.replace("\"", "\"\"");
            return '"' + s + '"';
        }
        return s;
    }

    private static String unescape(String s) {
        s = s.trim();
        if (s.startsWith("\"") && s.endsWith("\"")) {
            s = s.substring(1, s.length()-1).replace("\"\"", "\"");
        }
        return s;
    }

    // Basic CSV splitter supporting quotes
    private static String[] splitCsv(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                inQuotes = !inQuotes;
            } else if (ch == ',' && !inQuotes) {
                out.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(ch);
            }
        }
        out.add(cur.toString());
        return out.toArray(new String[0]);
    }
}

// GUI
class StudentManagerFrame extends JFrame {
    private final StudentRepository repo = new StudentRepository();

    // UI components
    private final StudentTableModel tableModel = new StudentTableModel(repo);
    private final JTable table = new JTable(tableModel);
    private final DefaultListModel<String> resultListModel = new DefaultListModel<>();
    private final JList<String> resultList = new JList<>(resultListModel);

    // Form fields
    private final JTextField idField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField ageField = new JTextField();
    private final JTextField programField = new JTextField();

    private final JTextField courseCodeField = new JTextField();
    private final JTextField courseUnitsField = new JTextField();
    private final JTextField scoreField = new JTextField();

    private final JComboBox<String> sortBox = new JComboBox<>(new String[]{
            "Sort by ID (prepare binary)",
            "QuickSort by Name (A→Z)",
            "BubbleSort by CGPA (high→low)"
    });

    private final JTextField searchIdField = new JTextField();
    private final JButton linearSearchBtn = new JButton("Linear Search");
    private final JButton binarySearchBtn = new JButton("Binary Search");

    private final JButton addStudentBtn = new JButton("Add Student");
    private final JButton updateStudentBtn = new JButton("Update Student");
    private final JButton addResultBtn = new JButton("Add Result");
    private final JButton recomputeBtn = new JButton("Compute Summaries");
    private final JButton saveBtn = new JButton("Save");
    private final JButton loadBtn = new JButton("Load");

    public StudentManagerFrame() {
        super("Student Results Manager");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(10,10));
        add(buildTopPanel(), BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);

        // (h) Listeners
        addStudentBtn.addActionListener(e -> onAddStudent());
        updateStudentBtn.addActionListener(e -> onUpdateStudent());
        addResultBtn.addActionListener(e -> onAddResult());
        recomputeBtn.addActionListener(e -> onComputeSummaries());
        saveBtn.addActionListener(e -> onSave());
        loadBtn.addActionListener(e -> onLoad());

        sortBox.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) onSortChanged();
        });

        linearSearchBtn.addActionListener(e -> onSearch(false));
        binarySearchBtn.addActionListener(e -> onSearch(true));

        table.addMouseListener(new MouseAdapter() { // (h) MouseListener
            @Override public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) fillFormFromRow(row);
            }
        });

        // Seed with a few demo rows
        seedDemoData();
    }

    private JPanel buildTopPanel() {
        JPanel p = new JPanel(new GridLayout(2,1,8,8));
        JPanel row1 = new JPanel(new GridLayout(1,8,8,8));
        row1.add(new JLabel("ID:"));
        row1.add(idField);
        row1.add(new JLabel("Name:"));
        row1.add(nameField);
        row1.add(new JLabel("Age:"));
        row1.add(ageField);
        row1.add(new JLabel("Program:"));
        row1.add(programField);
        p.add(row1);

        JPanel row2 = new JPanel(new GridLayout(1,8,8,8));
        row2.add(new JLabel("Course Code:"));
        row2.add(courseCodeField);
        row2.add(new JLabel("Units:"));
        row2.add(courseUnitsField);
        row2.add(new JLabel("Score:"));
        row2.add(scoreField);
        row2.add(addResultBtn);
        row2.add(recomputeBtn);
        p.add(row2);
        p.setBorder(BorderFactory.createEmptyBorder(10,10,0,10));
        return p;
    }

    private JSplitPane buildCenterPanel() {
        JScrollPane tablePane = new JScrollPane(table);
        table.setFillsViewportHeight(true);

        JPanel right = new JPanel(new BorderLayout(8,8));
        right.add(new JLabel("Selected Student Results:"), BorderLayout.NORTH);
        right.add(new JScrollPane(resultList), BorderLayout.CENTER);

        JPanel searchPanel = new JPanel(new GridLayout(1,3,8,8));
        searchPanel.add(searchIdField);
        searchPanel.add(linearSearchBtn);
        searchPanel.add(binarySearchBtn);
        right.add(searchPanel, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tablePane, right);
        split.setResizeWeight(0.7);
        split.setBorder(BorderFactory.createEmptyBorder(0,10,0,10));
        return split;
    }

    private JPanel buildBottomPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        p.add(addStudentBtn);
        p.add(updateStudentBtn);
        p.add(new JLabel(" | Sort:"));
        p.add(sortBox);
        p.add(saveBtn);
        p.add(loadBtn);
        return p;
    }

    private void fillFormFromRow(int row) {
        Student s = repo.all().get(row);
        idField.setText(s.getId());
        nameField.setText(s.getName());
        ageField.setText(String.valueOf(s.getAge()));
        programField.setText(s.getProgram());

        // Load results to JList
        resultListModel.clear();
        for (Result r : s.getResults()) resultListModel.addElement(r.toString());
    }

    // (j,k) Robust handlers with try-catch and JOptionPane
    private void onAddStudent() {
        try {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            if (id.isEmpty() || name.isEmpty()) throw new IllegalArgumentException("ID and Name are required.");
            int age = Integer.parseInt(ageField.getText().trim());
            String program = programField.getText().trim();
            if (program.isEmpty()) throw new IllegalArgumentException("Program is required.");

            if (repo.getById(id) != null) {
                JOptionPane.showMessageDialog(this, "Student with ID already exists.", "Duplicate ID", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Student s = new Student(id, name, age, program);
            repo.add(s); repo.recomputeAllCgpa();
            tableModel.fireTableDataChanged();
            JOptionPane.showMessageDialog(this, "Student added successfully.");
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Age must be a number.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException iae) {
            JOptionPane.showMessageDialog(this, iae.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Unexpected error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onUpdateStudent() {
        try {
            String id = idField.getText().trim();
            Student s = repo.getById(id);
            if (s == null) {
                JOptionPane.showMessageDialog(this, "Student not found.", "Not Found", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String name = nameField.getText().trim();
            int age = Integer.parseInt(ageField.getText().trim());
            String program = programField.getText().trim();
            if (name.isEmpty() || program.isEmpty()) throw new IllegalArgumentException("Name and Program required.");

            s.setName(name); s.setAge(age); s.setProgram(program);
            s.recomputeCgpa();
            repo.update(s);
            tableModel.fireTableDataChanged();
            JOptionPane.showMessageDialog(this, "Student updated.");
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Age must be a number.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException iae) {
            JOptionPane.showMessageDialog(this, iae.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Unexpected error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onAddResult() {
        try {
            String id = idField.getText().trim();
            Student s = repo.getById(id);
            if (s == null) throw new IllegalArgumentException("Select or enter a valid Student ID first.");

            String code = courseCodeField.getText().trim();
            if (code.isEmpty()) throw new IllegalArgumentException("Course code required.");
            int units = Integer.parseInt(courseUnitsField.getText().trim());
            if (units <= 0) throw new IllegalArgumentException("Units must be positive.");
            double score = Double.parseDouble(scoreField.getText().trim());
            if (score < 0 || score > 100) throw new IllegalArgumentException("Score must be 0-100.");

            Course c = new Course(code, code, units);
            s.addResult(c, score); // (c) overloading usage
            s.recomputeCgpa();
            tableModel.fireTableDataChanged();

            // refresh JList
            fillFormFromRow(repo.all().indexOf(s));
            JOptionPane.showMessageDialog(this, "Result added.");
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Units and Score must be numeric.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException iae) {
            JOptionPane.showMessageDialog(this, iae.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Unexpected error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onComputeSummaries() {
        repo.recomputeAllCgpa();
        tableModel.fireTableDataChanged();
        String avg = repo.classAverageCgpa().isPresent() ? String.format(Locale.US, "%.2f", repo.classAverageCgpa().getAsDouble()) : "N/A";
        String top = repo.topPerformer().map(s -> s.getName() + " (" + s.getId() + ") CGPA=" + String.format(Locale.US, "%.2f", s.getCgpa())).orElse("N/A");
        JOptionPane.showMessageDialog(this, "Class Average CGPA: " + avg + "\nTop Performer: " + top, "Result Summary", JOptionPane.INFORMATION_MESSAGE);
    }

    private void onSortChanged() {
        int idx = sortBox.getSelectedIndex();
        switch (idx) {
            case 0: repo.sortById(); break; // prepare for binary search
            case 1: repo.quickSortByName(); break; // (e) QuickSort
            case 2: repo.bubbleSortByCgpa(); break; // (e) BubbleSort
        }
        tableModel.fireTableDataChanged();
    }

    private void onSearch(boolean binary) {
        String id = searchIdField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter an ID to search.", "Input Needed", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Student s = binary ? repo.binarySearchById(id) : repo.linearSearchById(id);
        if (s == null) {
            JOptionPane.showMessageDialog(this, "Student not found.", "Search", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int row = repo.all().indexOf(s);
        table.getSelectionModel().setSelectionInterval(row, row);
        table.scrollRectToVisible(table.getCellRect(row, 0, true));
        fillFormFromRow(row);
    }

    private void onSave() {
        try {
            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new File("students.csv"));
            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                FileManager.saveToCsv(fc.getSelectedFile(), repo.all());
                JOptionPane.showMessageDialog(this, "Saved to " + fc.getSelectedFile().getAbsolutePath());
            }
        } catch (IOException ioe) {
            JOptionPane.showMessageDialog(this, "Failed to save: " + ioe.getMessage(), "I/O Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Unexpected error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onLoad() {
        try {
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                List<Student> loaded = FileManager.loadFromCsv(fc.getSelectedFile());
                repo.all().clear();
                repo.all().addAll(loaded);
                // rebuild byId map
                for (Student s : repo.all()) {
                    repo.update(s);
                }

                tableModel.fireTableDataChanged();
                JOptionPane.showMessageDialog(this, "Loaded " + repo.all().size() + " students.");
            }
        } catch (IOException ioe) {
            JOptionPane.showMessageDialog(this, "Failed to load: " + ioe.getMessage(), "I/O Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Unexpected error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void seedDemoData() {
        repo.add("20231391722", "UGOCHUKWU DAVID CHIBUEZE", 15, "IFT");
        repo.add("20231381122", "UGOCHUKWU VICTORY EMMANUEL", 16, "IFT");
        repo.add("20231383372", "UHUEGBU MICHAEL NZUBECHI", 17, "IFT");
        repo.add("20231379062", "UKACHI BRYANT UGWUMSINACHI", 18, "IFT");
        repo.add("20231396902", "UKELONU UZOCHUKWU MARK", 19, "IFT");
        repo.add("20231366802", "UMOH EMMANUEL BASSEY", 20, "IFT");
        repo.add("20231410902", "UNACHUKWU CHUKWUEZUTEM DANIEL", 21, "IFT");
        repo.add("20231375202", "URENYERE PROSPER CHIMEREMEZE", 22, "IFT");
        repo.add("20231379712", "UWAKWE EMMANUEL UGOCHUKWU", 23, "IFT");
        repo.add("20231376532", "UZOR-OKEREKE CHIMBUSONMA ALMOND", 24, "IFT");
        repo.add("20231414552", "VAMBE FESTUS TARVESHIMA", 25, "IFT");
        repo.add("20231375912", "VITALIS CHIJINDU VICTOR", 26, "IFT");
        repo.add("20242482702", "EMMANUEL VICTORY ERIKAN", 27, "IFT");
        repo.add("20231416062", "OMEIKA FAVOUR BENEDICT", 28, "IFT");
        
        repo.getById("20231391722").addResult(new Course("CSC201", "Intro CS", 3), 78);
        repo.getById("20231391722").addResult(new Course("MTH201", "Calculus I", 3), 65);
        repo.getById("20231381122").addResult(new Course("CSC201", "Intro CS", 3), 68);
        repo.getById("20231383372").addResult(new Course("GET201", "Intro SE", 3), 72);
        repo.getById("20231379062").addResult(new Course("MTH201", "Calculus I", 3), 60);
        repo.getById("20231396902").addResult(new Course("ENT201", "Intro ENT", 3), 80);
        repo.getById("20231366802").addResult(new Course("ILS201", "Intro ILS", 3), 65);
        repo.getById("20231410902").addResult(new Course("GET201", "Intro GET", 3), 89);
        repo.getById("20231375202").addResult(new Course("INS201", "Intro INS", 3), 73);
        repo.getById("20231379712").addResult(new Course("IFT201", "Intro IFT", 3), 74);
        repo.getById("20231376532").addResult(new Course("CSC201", "Intro CS", 3), 83);
        repo.getById("20231414552").addResult(new Course("IFT201", "Intro IFT", 3), 78);
        repo.getById("20231375912").addResult(new Course("IFT201", "Intro IFT", 3), 81);
        repo.getById("20242482702").addResult(new Course("ENS201", "Intro ENS", 3), 85);
        repo.getById("20231416062").addResult(new Course("COS201", "Intro SE", 3), 70);
        repo.recomputeAllCgpa();
        repo.sortById();
        tableModel.fireTableDataChanged();
    }
}

class StudentTableModel extends AbstractTableModel {
    private final StudentRepository repo;
    private final String[] cols = {"ID","Name","Age","Program","CGPA","#Courses"};

    public StudentTableModel(StudentRepository repo) { this.repo = repo; }

    @Override public int getRowCount() { return repo.all().size(); }
    @Override public int getColumnCount() { return cols.length; }
    @Override public String getColumnName(int col) { return cols[col]; }

    @Override public Object getValueAt(int rowIndex, int columnIndex) {
        Student s = repo.all().get(rowIndex);
        switch (columnIndex) {
            case 0: return s.getId();
            case 1: return s.getName();
            case 2: return s.getAge();
            case 3: return s.getProgram();
            case 4: return String.format(Locale.US, "%.2f", s.getCgpa());
            case 5: return s.getResults().size();
            default: return "";
        }
    }

    @Override public boolean isCellEditable(int rowIndex, int columnIndex) { return false; }
}
