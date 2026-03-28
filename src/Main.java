import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javax.swing.SwingUtilities;

public class Main {
    // Inicjalizacja loggera dla głównej klasy
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    // Zmienna do mierzenia całkowitego czasu działania programu
    private static long appStartTime;

    public static void main(String[] args) {
        appStartTime = System.currentTimeMillis();

        // 1. LOG: Start programu + pomiar RAM
        logger.info("=== START APLIKACJI SMS (Student Management System) ===");
        logMemoryUsage("APP_START");

        // 2. LOG: Zabezpieczenie na wypadek zamknięcia programu (Shutdown Hook)
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            long uptime = System.currentTimeMillis() - appStartTime;
            logger.info("=== ZAMKNIĘCIE APLIKACJI ===");
            logger.info("Czas działania programu: task completed in {} seconds", uptime / 1000.0);
            logMemoryUsage("APP_SHUTDOWN");
        }));

        // Uruchomienie GUI na odpowiednim wątku
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    long guiStartTime = System.currentTimeMillis();
                    logger.info("Inicjalizacja komponentów i łączenie z bazą danych...");

                    // Tworzenie instancji managera i GUI
                    StudentManager manager = new StudentManagerImpl();
                    new StudentManagementApp(manager); // Tworzenie aplikacji z GUI

                    long duration = System.currentTimeMillis() - guiStartTime;
                    logger.info("Interfejs graficzny został załadowany pomyślnie. Task completed in {} seconds", duration / 1000.0);
                    logMemoryUsage("GUI_LOADED");

                } catch (Exception e) {
                    // LOG: Błąd startu
                    logger.error("Krytyczny błąd podczas uruchamiania interfejsu graficznego! error: exception detected", e);
                }
            }
        });
    }

    // Metoda pomocnicza do sprawdzania i logowania pamięci RAM
    private static void logMemoryUsage(String context) {
        Runtime runtime = Runtime.getRuntime();
        long usedMemoryMB = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024);
        logger.info("[{}] INFO memory usage: {} MB", context, usedMemoryMB);
    }
}