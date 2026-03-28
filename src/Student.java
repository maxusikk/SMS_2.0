import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.concurrent.atomic.AtomicInteger;

public class Student {
    // Logger dla klasy modelu
    private static final Logger logger = LoggerFactory.getLogger(Student.class);

    // Licznik błędów wprowadzania danych (statyczny, wspólny dla wszystkich obiektów Student)
    private static final AtomicInteger validationErrors = new AtomicInteger(0);

    // Atrybuty
    private String name;
    private int age;
    private double grade;
    private String studentID;

    // Konstruktor
    public Student(String name, int age, double grade, String studentID) {
        if (age <= 0) {
            int currentErrors = validationErrors.incrementAndGet();
            logger.error("error: invalid input detected (wiek={}) | total errors: {}", age, currentErrors);
            throw new IllegalArgumentException("Wiek musi byc liczba dodatnia!");
        }
        if (grade < 0.0 || grade > 100.0) {
            int currentErrors = validationErrors.incrementAndGet();
            logger.error("error: invalid input detected (ocena={}) | total errors: {}", grade, currentErrors);
            throw new IllegalArgumentException("Ocena musi byc w przedziale miedzy 0.0 a 100.0.");
        }
        this.name = name;
        this.age = age;
        this.grade = grade;
        this.studentID = studentID;
    }

    // Gettery i settery
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        if (age <= 0) {
            int currentErrors = validationErrors.incrementAndGet();
            logger.error("error: invalid input detected (aktualizacja na wiek={}) | total errors: {}", age, currentErrors);
            throw new IllegalArgumentException("Wiek musi byc liczba dodatnia!");
        }
        this.age = age;
    }

    public double getGrade() {
        return grade;
    }

    public void setGrade(double grade) {
        if (grade < 0.0 || grade > 100.0) {
            int currentErrors = validationErrors.incrementAndGet();
            logger.error("error: invalid input detected (aktualizacja na ocena={}) | total errors: {}", grade, currentErrors);
            throw new IllegalArgumentException("Ocena musi byc w przedziale miedzy 0.0 a 100.0.");
        }
        this.grade = grade;
    }

    public String getStudentID() {
        return studentID;
    }

    public void setStudentID(String studentID) {
        this.studentID = studentID;
    }

    // Metoda do wyświetlania informacji
    public void displayInfo() {
        long startTime = System.currentTimeMillis();

        // Zastąpienie System.out.println odpowiednio sformatowanym logiem INFO
        logger.info("Dane studenta -> ID: {}, Imie: {}, Wiek: {}, Ocena: {}", studentID, name, age, grade);

        // Opcjonalne: pomiar czasu i pamięci przy wyświetlaniu
        long duration = System.currentTimeMillis() - startTime;
        Runtime runtime = Runtime.getRuntime();
        long usedMemoryMB = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024);

        logger.info("displayInfo task completed in {} ms | INFO memory usage: {} MB", duration, usedMemoryMB);
    }
}