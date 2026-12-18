
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;

public class StudentManagementApp extends JFrame {

    JTextField name = new JTextField();
    JTextField enroll = new JTextField();
    JTextField course = new JTextField();
    JTextField[] marks = new JTextField[5];

    ArrayList<String[]> students = new ArrayList<>();
    DefaultTableModel model;
    JTable table;

    final String FILE = "students.txt";

    StudentManagementApp() {
        setTitle("Student Management System");
        setSize(900, 550);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Student Details"));

        form.add(new JLabel("Student Name:"));
        form.add(name);

        form.add(new JLabel("Enrollment Number:"));
        form.add(enroll);

        form.add(new JLabel("Course:"));
        form.add(course);

        for (int i = 0; i < 5; i++) {
            marks[i] = new JTextField();
            form.add(new JLabel("Subject " + (i + 1) + " Marks:"));
            form.add(marks[i]);
        }

        String[] columns = {
            "Enrollment", "Name", "Course",
            "Total", "Percentage", "Grade", "Result"
        };

        model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        table = new JTable(model);

        JButton add = new JButton("Add Student");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Delete");
        JButton search = new JButton("Search");
        JButton show = new JButton("Show All");
        JButton clear = new JButton("Clear");

        JPanel buttons = new JPanel();
        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);
        buttons.add(search);
        buttons.add(show);
        buttons.add(clear);

        add.addActionListener(e -> addStudent());
        update.addActionListener(e -> updateStudent());
        delete.addActionListener(e -> deleteStudent());
        search.addActionListener(e -> searchStudent());
        show.addActionListener(e -> refreshTable(students));
        clear.addActionListener(e -> clearFields());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSelected();
        });

        setLayout(new BorderLayout(10, 10));
        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        loadStudents();
        refreshTable(students);
        setVisible(true);
    }

    void addStudent() {
        try {
            String[] s = readForm();

            for (String[] old : students) {
                if (old[0].equalsIgnoreCase(s[0])) {
                    JOptionPane.showMessageDialog(this,
                        "Enrollment number already exists!");
                    return;
                }
            }

            students.add(s);
            saveStudents();
            refreshTable(students);
            clearFields();

            JOptionPane.showMessageDialog(this, "Student Added Successfully!");

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    String[] readForm() {
        String[] s = new String[8];

        s[0] = enroll.getText().trim();
        s[1] = name.getText().trim();
        s[2] = course.getText().trim();

        if (s[0].isEmpty() || s[1].isEmpty() || s[2].isEmpty())
            throw new IllegalArgumentException("Enter all student details.");

        for (int i = 0; i < 5; i++) {
            int mark = Integer.parseInt(marks[i].getText().trim());

            if (mark < 0 || mark > 100)
                throw new IllegalArgumentException("Marks must be between 0 and 100.");

            s[i + 3] = String.valueOf(mark);
        }

        return s;
    }

    void updateStudent() {
        int row = table.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a student first.");
            return;
        }

        try {
            String[] s = readForm();
            String oldEnrollment = (String) model.getValueAt(row, 0);

            for (String[] old : students) {
                if (old[0].equalsIgnoreCase(s[0])
                        && !old[0].equalsIgnoreCase(oldEnrollment)) {
                    JOptionPane.showMessageDialog(this,
                        "Enrollment number already exists!");
                    return;
                }
            }

            for (int i = 0; i < students.size(); i++) {
                if (students.get(i)[0].equals(oldEnrollment)) {
                    students.set(i, s);
                    break;
                }
            }

            saveStudents();
            refreshTable(students);
            clearFields();

            JOptionPane.showMessageDialog(this, "Student Updated!");

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Enter valid details and marks.");
        }
    }

    void deleteStudent() {
        int row = table.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a student first.");
            return;
        }

        String id = (String) model.getValueAt(row, 0);

        int choice = JOptionPane.showConfirmDialog(
            this, "Delete this student?", "Confirm",
            JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            students.removeIf(s -> s[0].equals(id));
            saveStudents();
            refreshTable(students);
            clearFields();
        }
    }

    void searchStudent() {
        String query = JOptionPane.showInputDialog(
            this, "Enter name or enrollment number:"
        );

        if (query == null) return;

        ArrayList<String[]> result = new ArrayList<>();

        for (String[] s : students) {
            if (s[0].toLowerCase().contains(query.toLowerCase())
                    || s[1].toLowerCase().contains(query.toLowerCase())) {
                result.add(s);
            }
        }

        refreshTable(result);
    }

    void loadSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        String id = (String) model.getValueAt(row, 0);

        for (String[] s : students) {
            if (s[0].equals(id)) {
                enroll.setText(s[0]);
                name.setText(s[1]);
                course.setText(s[2]);

                for (int i = 0; i < 5; i++)
                    marks[i].setText(s[i + 3]);

                break;
            }
        }
    }

    void refreshTable(ArrayList<String[]> list) {
        model.setRowCount(0);

        for (String[] s : list) {
            int total = 0;
            boolean pass = true;

            for (int i = 3; i < 8; i++) {
                int mark = Integer.parseInt(s[i]);
                total += mark;
                if (mark < 40) pass = false;
            }

            double percentage = total / 5.0;
            String result = pass ? "PASS" : "FAIL";
            String grade;

            if (!pass) grade = "F";
            else if (percentage >= 90) grade = "A+";
            else if (percentage >= 80) grade = "A";
            else if (percentage >= 70) grade = "B";
            else if (percentage >= 60) grade = "C";
            else if (percentage >= 50) grade = "D";
            else grade = "E";

            model.addRow(new Object[]{
                s[0], s[1], s[2], total,
                percentage + "%", grade, result
            });
        }
    }

    void saveStudents() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE))) {
            for (String[] s : students) {
                writer.println(String.join("|", s));
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Unable to save student data.");
        }
    }

    void loadStudents() {
        File file = new File(FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] s = line.split("\\|", -1);
                if (s.length == 8) students.add(s);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Unable to load student data.");
        }
    }

    void clearFields() {
        name.setText("");
        enroll.setText("");
        course.setText("");

        for (JTextField field : marks)
            field.setText("");

        table.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(StudentManagementApp::new);
    }
}
