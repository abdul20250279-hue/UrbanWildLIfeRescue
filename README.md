# Urban Wildlife Rescue Coordination System

**Module:** CM2601 Object Oriented Development  
**Assessment:** Individual Coursework  
**Student ID:** [Put your RGU ID here]  
**Name:** [Put your Name here]

---

## 1. Project Overview

This is a Java console-based application designed for an urban wildlife rescue organisation. The organisation receives reports of injured, trapped, or displaced animals. This system allows a coordinator to:

1. Record incoming incidents.
2. Automatically calculate the urgency of each incident.
3. Match incidents with the most suitable available rescue team based on animal type, required skills, equipment, and current workload.
4. Persist all data to CSV files.
5. Generate summary reports.
6. Process multiple incidents concurrently using threads.

---

## 2. Features Implemented (Mapped to Brief)

- **Incident Reporting (Brief Section 1):** Captures animal type, condition, location, number of animals, immediate danger, special requirements, and reporter contact. Generates a unique incident ID automatically.
- **Rescue Team Profiles (Brief Section 2):** Loaded from `team.csv`. Includes team ID, members, animal types handled, skills, equipment, status, and maximum simultaneous incidents.
- **Priority Classification (Brief Section 3):** Uses a weighted scoring algorithm in `PriorityCalculator` to classify incidents as CRITICAL, HIGH, MEDIUM, or LOW.
- **Team Matching (Brief Section 4):** `TeamMatcher` filters teams by capacity, animal type, required skill, and equipment. Shows the best available team and allows the coordinator to choose. If no team is available, the incident remains in the **Pending Assignment** state.
- **File Handling (Brief Section 5):** Reads and writes CSV files via `FileManager`. Uses quote-escaping to safely handle commas in text fields. Rejects and logs malformed rows to `data/rejected_rows.txt`.
- **Exception Handling (Brief Section 6):** Uses custom exceptions:
    - `InvalidIncidentException`
    - `InvalidFileException`
    - `TeamAssignmentException`
- **Concurrency (Brief Section 7):** `ConcurrentProcessor` uses Java Threads to recalculate priorities for all loaded incidents simultaneously.

---

## 3. Project Structure
```
UrbanWildLifeRescue/
├── data/
│   ├── team.csv                   # Input: rescue teams
│   ├── incidents.csv              # Input/Output: reported incidents
│   ├── rescue_report.txt          # Output: generated report
│   └── rejected_rows.txt          # Output: invalid rows logged during load
├── src/
│   ├── rescue/
│   │   ├── exception/
│   │   │   ├── InvalidFileException.java
│   │   │   ├── InvalidIncidentException.java
│   │   │   └── TeamAssignmentException.java
│   │   ├── file/
│   │   │   └── FileManager.java
│   │   ├── model/
│   │   │   ├── Animal.java
│   │   │   ├── Bird.java
│   │   │   ├── Mammal.java
│   │   │   ├── Reptile.java
│   │   │   ├── RescueIncident.java
│   │   │   └── RescueTeam.java
│   │   └── service/
│   │       ├── ConcurrentProcessor.java
│   │       ├── IncidentManager.java
│   │       ├── PriorityCalculator.java
│   │       └── TeamMatcher.java
│   ├── Main.java                  # Console UI entry point
│   └── Test.java                  # Manual integration test script
└── test/                          # JUnit 5 automated test suite
    ├── FileManagerTest.java
    ├── IncidentManagerTest.java
    ├── PriorityCalculatorTest.java
    ├── RescueIncidentTest.java
    ├── RescueTeamTest.java
    └── TeamMatcherTest.java
```

## 4. How to Run the Application

1. Open the project in IntelliJ IDEA (or any Java IDE).
2. Ensure a JDK is configured (Java 11 or higher recommended).
3. Navigate to `src/Main.java`.
4. Right-click and select **Run 'Main.main()'**.
5. Use the console menu:

| Option | Action |
|--------|--------|
| 1 | Report a new incident |
| 2 | View all incidents |
| 3 | Match & Assign a Team |
| 4 | Mark incident as completed |
| 5 | Generate Rescue Report |
| 6 | Run Concurrent Batch process |
| 7 | Exit |

**Note:** The application expects `data/team.csv` and `data/incidents.csv` to exist relative to the project root. If `data/incidents.csv` is empty or missing, the application will create it automatically on the first save.

---

## 5. How to Run the Tests

The project uses **JUnit 5** for automated testing.

1. In IntelliJ, locate the green `test` folder in the Project panel.
2. Right-click the `test` folder and select **Run 'All Tests'**.
3. The suite verifies:
    - Priority calculation across all levels (CRITICAL, HIGH, MEDIUM, LOW).
    - Team matching rules (skills, equipment, capacity).
    - Incident validation and custom exceptions.
    - File integrity (CSV round-trip, comma handling, rejected rows).
    - IncidentManager workflows (report, assign, complete, concurrency).

All tests are designed to run in isolation using temporary files where appropriate.

---

## 6. OO Concepts Demonstrated

- **Abstraction:** `Animal` is an abstract class.
- **Inheritance:** `Bird`, `Mammal`, and `Reptile` extend `Animal`.
- **Polymorphism:** `basePriorityPoints()` and `requiredSkill()` are overridden per subclass.
- **Encapsulation:** All model fields are private with controlled getters/setters; `RescueTeam` returns unmodifiable lists.
- **Access Specifiers:** `protected` constructor in `Animal`, `private` fields, `public` methods.
- **Exception Handling:** Custom checked exceptions for domain-specific errors.
- **Concurrency:** `ConcurrentProcessor` uses `Thread` with `join()` to synchronise results.
- **File I/O:** `BufferedReader`, `BufferedWriter`, `FileReader`, `FileWriter` with try-with-resources.

---

## 7. Version Control

The project was developed incrementally with 44+ commits documenting the design, implementation, bug fixing, and testing phases. This history serves as evidence for the appendix of the coursework report.