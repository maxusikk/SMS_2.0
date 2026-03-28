import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class StudentManagementApp {
    private static final Logger logger = LoggerFactory.getLogger(StudentManagementApp.class);

    // Liczniki operacji i błędów specyficzne dla interfejsu użytkownika
    private static final AtomicInteger totalUIOperations = new AtomicInteger(0);
    private static final AtomicInteger totalUIErrors = new AtomicInteger(0);

    private StudentManager manager;

    public StudentManagementApp(StudentManager manager) {
        this.manager = manager;
        createAndShowGUI();
    }

    // --- METODY POMOCNICZE DO METRYK GUI ---

    private void logUIPerformance(String actionName, long startTime) {
        long duration = System.currentTimeMillis() - startTime;
        int currentOps = totalUIOperations.incrementAndGet();
        Runtime runtime = Runtime.getRuntime();
        long usedMemoryMB = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024);

        logger.info("UI Task '{}' completed in {} ms | total UI operations: {} | INFO memory usage: {} MB",
                actionName, duration, currentOps, usedMemoryMB);
    }

    private void logUIError(String contextMessage, Throwable t) {
        int currentErrors = totalUIErrors.incrementAndGet();
        if (t != null) {
            logger.error("{} | error: invalid input/exception detected | total UI errors: {}", contextMessage, currentErrors, t);
        } else {
            logger.warn("{} | error: invalid input detected | total UI errors: {}", contextMessage, currentErrors);
        }
    }

    // --- TWORZENIE GUI ---

    private void createAndShowGUI() {
        JFrame frame = new JFrame("System Zarzadzania Studentami");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 400);

        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        JLabel idLabel = new JLabel("Numer studenta:");
        JTextField idField = new JTextField();
        JLabel nameLabel = new JLabel("Imie:");
        JTextField nameField = new JTextField();
        JLabel ageLabel = new JLabel("Wiek:");
        JTextField ageField = new JTextField();
        JLabel gradeLabel = new JLabel("Ocena:");
        JTextField gradeField = new JTextField();

        inputPanel.add(idLabel); inputPanel.add(idField);
        inputPanel.add(nameLabel); inputPanel.add(nameField);
        inputPanel.add(ageLabel); inputPanel.add(ageField);
        inputPanel.add(gradeLabel); inputPanel.add(gradeField);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 5, 5, 5));
        JButton addButton = new JButton("Dodaj studenta");
        JButton removeButton = new JButton("Usun studenta");
        JButton updateButton = new JButton("Zaaktualizuj studenta");
        JButton displayButton = new JButton("Wyswietl wszystkich studentow");
        JButton averageButton = new JButton("Oblicz srednia");

        buttonPanel.add(addButton); buttonPanel.add(removeButton);
        buttonPanel.add(updateButton); buttonPanel.add(displayButton);
        buttonPanel.add(averageButton);

        JTextArea outputArea = new JTextArea();
        outputArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(outputArea);

        // --- OBSŁUGA PRZYCISKÓW ---

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                long startTime = System.currentTimeMillis(); // Start pomiaru
                logger.info("Użytkownik kliknął przycisk 'Dodaj studenta'");

                try {
                    String id = idField.getText();
                    String name = nameField.getText();
                    int age = Integer.parseInt(ageField.getText());
                    double grade = Double.parseDouble(gradeField.getText());

                    manager.addStudent(new Student(name, age, grade, id));

                    outputArea.append("Dodano studenta: " + name + "\n");
                    JOptionPane.showMessageDialog(frame, "Student dodany poprawnie: " + name, "Sukces!", JOptionPane.INFORMATION_MESSAGE);

                    idField.setText(""); nameField.setText("");
                    ageField.setText(""); gradeField.setText("");

                    logUIPerformance("Add_Student_Click", startTime);

                } catch (NumberFormatException ex) {
                    logUIError("Nieudane dodanie studenta: Użytkownik podał tekst zamiast liczby", ex);
                    outputArea.append("Błąd wprowadzania: Wiek i ocena muszą być liczbami dodatnimi.\n");
                    JOptionPane.showMessageDialog(frame, "Wiek i ocena muszą być liczbami!", "Błąd", JOptionPane.ERROR_MESSAGE);
                } catch (IllegalArgumentException ex) {
                    logUIError("Nieudane dodanie studenta: Naruszenie reguł walidacji. " + ex.getMessage(), null);
                    outputArea.append("Błąd: " + ex.getMessage() + "\n");
                    JOptionPane.showMessageDialog(frame, ex.getMessage(), "Błąd", JOptionPane.ERROR_MESSAGE);
                } catch (Exception ex) {
                    logUIError("Wystąpił niespodziewany błąd podczas dodawania studenta.", ex);
                    outputArea.append("Wystąpił nieznany błąd: " + ex.getMessage() + "\n");
                    JOptionPane.showMessageDialog(frame, "Wystąpił błąd: " + ex.getMessage(), "Błąd", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        removeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                long startTime = System.currentTimeMillis();
                String id = idField.getText();
                logger.info("Użytkownik kliknął przycisk 'Usuń studenta' dla ID={}", id);

                if (manager.isStudentExist(id)) {
                    manager.removeStudent(id);
                    outputArea.append("Student o ID " + id + " usunieto.\n");
                    JOptionPane.showMessageDialog(frame, "Student o numerze: " + id + " zostal pomyslnie usuniety.", "Sukces!", JOptionPane.INFORMATION_MESSAGE);
                    logUIPerformance("Remove_Student_Click", startTime);
                } else {
                    logUIError("Próba usunięcia nieistniejącego studenta ID=" + id, null);
                    JOptionPane.showMessageDialog(frame, "Student o numerze: " + id + " nie istnieje!", "Błąd", JOptionPane.ERROR_MESSAGE);
                }

                idField.setText(""); nameField.setText("");
                ageField.setText(""); gradeField.setText("");
            }
        });

        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                long startTime = System.currentTimeMillis();
                String id = idField.getText();
                logger.info("Użytkownik kliknął przycisk 'Zaaktualizuj studenta' dla ID={}", id);

                if (manager.isStudentExist(id)) {
                    manager.updateStudent(id);
                    outputArea.append("Aktualizowanie studenta o ID: " + id + "\n");
                    JOptionPane.showMessageDialog(frame, "Student o numerze: " + id + " zostal zaaktualizowany pomyslnie.", "Sukces!", JOptionPane.INFORMATION_MESSAGE);
                    logUIPerformance("Update_Student_Click", startTime);
                } else {
                    logUIError("Próba aktualizacji nieistniejącego studenta ID=" + id, null);
                    JOptionPane.showMessageDialog(frame, "Student o numerze: " + id + " nie istnieje!.", "Błąd", JOptionPane.ERROR_MESSAGE);
                }

                idField.setText(""); nameField.setText("");
                ageField.setText(""); gradeField.setText("");
            }
        });

        displayButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                long startTime = System.currentTimeMillis();
                logger.info("Użytkownik kliknął przycisk 'Wyświetl wszystkich studentów'");

                List<Student> students = manager.displayAllStudents();
                String[] studentNames = new String[students.size()];

                for (int i = 0; i < students.size(); i++) {
                    studentNames[i] = students.get(i).getName() + " (ID: " + students.get(i).getStudentID() + ")";
                }

                JList<String> studentList = new JList<>(studentNames);
                JScrollPane listScrollPane = new JScrollPane(studentList);

                logUIPerformance("Display_All_Click_Data_Fetch", startTime);

                JOptionPane.showMessageDialog(frame, listScrollPane, "Lista studentow", JOptionPane.INFORMATION_MESSAGE);

                studentList.addListSelectionListener(new ListSelectionListener() {
                    @Override
                    public void valueChanged(ListSelectionEvent e) {
                        if (!e.getValueIsAdjusting()) {
                            long selectionStartTime = System.currentTimeMillis();
                            int index = studentList.getSelectedIndex();

                            if (index != -1) {
                                Student selectedStudent = students.get(index);
                                JOptionPane.showMessageDialog(frame,
                                        "Student ID: " + selectedStudent.getStudentID() + "\n" +
                                                "Name: " + selectedStudent.getName() + "\n" +
                                                "Age: " + selectedStudent.getAge() + "\n" +
                                                "Grade: " + selectedStudent.getGrade(),
                                        "Student Details",
                                        JOptionPane.INFORMATION_MESSAGE);
                                logUIPerformance("List_Item_Selected", selectionStartTime);
                            }
                        }
                    }
                });
            }
        });

        averageButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                long startTime = System.currentTimeMillis();
                logger.info("Użytkownik kliknął przycisk 'Oblicz średnią'");

                double average = manager.calculateAverageGrade();
                outputArea.append("Srednia wszystkich studentow: " + average + "\n");
                JOptionPane.showMessageDialog(frame, "Srednia wszystkich studentow wynosi: " + average, "Srednia ocen", JOptionPane.INFORMATION_MESSAGE);

                idField.setText(""); nameField.setText("");
                ageField.setText(""); gradeField.setText("");

                logUIPerformance("Calculate_Average_Click", startTime);
            }
        });

        frame.setLayout(new BorderLayout());
        frame.add(inputPanel, BorderLayout.NORTH);
        frame.add(buttonPanel, BorderLayout.CENTER);
        frame.add(scrollPane, BorderLayout.SOUTH);

        frame.setVisible(true);
    }
}