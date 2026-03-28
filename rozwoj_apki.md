## Aktualizacja: Wdrożenie systemu logowania, metryk i poprawki CRUD
**Dodane technologie:** SLF4J, Logback, Logstash Encoder (Jackson).

**Zrealizowane zadania:**
1. **Profesjonalne logowanie (Wazuh/Splunk Ready):**
    - Zastąpienie `System.out.println` logami w standardzie branżowym (SLF4J).
    - Zapis logów w dwóch formach: czytelny tekst w konsoli IDE oraz strukturyzowany **JSON w pliku na dysku**.
    - Automatyczna rotacja logów co godzinę (`RollingFileAppender`).
2. **Metryki wydajnościowe (Observability):**
    - Mierzenie i logowanie czasu wykonania operacji bazodanowych i akcji GUI (`task completed in...`).
    - Globalne liczniki (Thread-safe `AtomicInteger`) śledzące ilość operacji oraz błędów/nieprawidłowych danych (Invalid Input).
    - Logowanie aktualnego zużycia pamięci RAM.
3. **Poprawki Logiki Biznesowej (CRUD):**
    - Naprawa metody `updateStudent`: usunięcie zahardkodowanych wartości i umożliwienie faktycznej edycji studenta z poziomu interfejsu graficznego.
    - Dodanie Shutdown Hooka w klasie `Main` gwarantującego poprawne zamknięcie procesu.