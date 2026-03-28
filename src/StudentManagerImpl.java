import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class StudentManagerImpl implements StudentManager {
    // Inicjalizacja loggera dla tej klasy
    private static final Logger logger = LoggerFactory.getLogger(StudentManagerImpl.class);

    private static final String DATABASE_URL = "jdbc:sqlite:students.db"; // Adres bazy danych

    // Globalne liczniki dla bazy danych (bezpieczne dla wątków)
    private static final AtomicInteger totalOperations = new AtomicInteger(0);
    private static final AtomicInteger totalErrors = new AtomicInteger(0);

    // --- METODY POMOCNICZE DO METRYK ---

    private void logPerformance(String operationName, long startTime) {
        long duration = System.currentTimeMillis() - startTime;
        int currentOps = totalOperations.incrementAndGet();
        Runtime runtime = Runtime.getRuntime();
        long usedMemoryMB = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024);

        logger.info("Task '{}' completed in {} ms | total operations: {} | INFO memory usage: {} MB",
                operationName, duration, currentOps, usedMemoryMB);
    }

    private void logErrorMetrics(String errorMessage, Exception e) {
        int currentErrors = totalErrors.incrementAndGet();
        logger.error("{} | error: exception detected | total errors: {}",
                errorMessage, currentErrors, e);
    }

    // --- LOGIKA BAZY DANYCH ---

    // Metoda do dodawania studenta
    @Override
    public void addStudent(Student student) {
        long startTime = System.currentTimeMillis();
        logger.info("Próba dodania nowego studenta: ID={}, Imię={}", student.getStudentID(), student.getName());
        String sql = "INSERT INTO students (studentID, name, age, grade) VALUES (?, ?, ?, ?)";

        try (Connection connection = DriverManager.getConnection(DATABASE_URL);
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, student.getStudentID());
            preparedStatement.setString(2, student.getName());
            preparedStatement.setInt(3, student.getAge());
            preparedStatement.setDouble(4, student.getGrade());
            preparedStatement.executeUpdate();

            logger.info("Sukces: Student ID={} został dodany do bazy.", student.getStudentID());
            logPerformance("addStudent", startTime);

        } catch (SQLException e) {
            logErrorMetrics("Błąd SQL podczas dodawania studenta ID=" + student.getStudentID(), e);
        }
    }

    // Metoda do usuwania studenta
    @Override
    public void removeStudent(String studentID) {
        long startTime = System.currentTimeMillis();

        // Logika dla WARNING - sprawdzamy, czy student w ogóle istnieje
        if (!isStudentExist(studentID)) {
            logger.warn("Próba usunięcia nieistniejącego studenta. Akcja przerwana. ID={}", studentID);
            return;
        }

        logger.info("Usuwanie studenta o ID={}", studentID);
        String sql = "DELETE FROM students WHERE studentID = ?";

        try (Connection connection = DriverManager.getConnection(DATABASE_URL);
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, studentID);
            preparedStatement.executeUpdate();

            logger.info("Sukces: Student ID={} został usunięty z bazy.", studentID);
            logPerformance("removeStudent", startTime);

        } catch (SQLException e) {
            logErrorMetrics("Błąd SQL podczas usuwania studenta ID=" + studentID, e);
        }
    }

    // Metoda do aktualizowania studenta
    @Override
    public void updateStudent(String studentID) {
        long startTime = System.currentTimeMillis();

        // Logika dla WARNING
        if (!isStudentExist(studentID)) {
            logger.warn("Próba modyfikacji nieistniejącego studenta. Akcja przerwana. ID={}", studentID);
            return;
        }

        logger.info("Rozpoczęto aktualizację danych studenta o ID={}", studentID);
        String sql = "UPDATE students SET name = ?, age = ?, grade = ? WHERE studentID = ?";

        try (Connection connection = DriverManager.getConnection(DATABASE_URL);
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, "Updated Name");  // Można zmieniać dane studenta na dowolne
            preparedStatement.setInt(2, 25);  // Przykładowy wiek
            preparedStatement.setDouble(3, 95.0);  // Przykładowa ocena
            preparedStatement.setString(4, studentID);
            preparedStatement.executeUpdate();

            logger.info("Sukces: Zaktualizowano dane studenta ID={}", studentID);
            logPerformance("updateStudent", startTime);

        } catch (SQLException e) {
            logErrorMetrics("Błąd SQL podczas aktualizacji danych studenta ID=" + studentID, e);
        }
    }

    // Metoda do wyświetlania wszystkich studentów
    @Override
    public List<Student> displayAllStudents() {
        long startTime = System.currentTimeMillis();
        logger.info("Pobieranie listy wszystkich studentów z bazy.");
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students";

        try (Connection connection = DriverManager.getConnection(DATABASE_URL);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next()) {
                String id = resultSet.getString("studentID");
                String name = resultSet.getString("name");
                int age = resultSet.getInt("age");
                double grade = resultSet.getDouble("grade");
                students.add(new Student(name, age, grade, id));
            }
            logger.info("Pobrano {} studentów z bazy danych.", students.size());
            logPerformance("displayAllStudents", startTime);

        } catch (SQLException e) {
            logErrorMetrics("Błąd SQL podczas pobierania listy studentów.", e);
        }
        return students;
    }

    // Metoda do sprawdzania, czy student istnieje w bazie
    @Override
    public boolean isStudentExist(String studentID) {
        long startTime = System.currentTimeMillis();
        String sql = "SELECT COUNT(*) FROM students WHERE studentID = ?";
        try (Connection connection = DriverManager.getConnection(DATABASE_URL);
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, studentID);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                int count = resultSet.getInt(1);
                logPerformance("isStudentExist", startTime);
                return count > 0;
            }
        } catch (SQLException e) {
            logErrorMetrics("Błąd SQL podczas sprawdzania istnienia studenta ID=" + studentID, e);
        }
        return false;
    }

    // Metoda do obliczania średniej ocen wszystkich studentów w bazie
    @Override
    public double calculateAverageGrade() {
        long startTime = System.currentTimeMillis();
        logger.info("Rozpoczęto obliczanie średniej ocen wszystkich studentów.");
        double sum = 0;
        int count = 0;
        String sql = "SELECT grade FROM students";

        try (Connection connection = DriverManager.getConnection(DATABASE_URL);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next()) {
                sum += resultSet.getDouble("grade");
                count++;
            }
            logPerformance("calculateAverageGrade", startTime);

        } catch (SQLException e) {
            logErrorMetrics("Błąd SQL podczas obliczania średniej ocen.", e);
        }

        double average = count > 0 ? sum / count : 0;
        logger.info("Zakończono obliczanie średniej ocen. Wynik: {} (na podstawie {} studentów)", average, count);
        return average;
    }
}