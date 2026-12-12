import rescue.exception.InvalidIncidentException;
import rescue.model.*;
import rescue.service.IncidentManager;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        new java.io.File("data").mkdirs();
        IncidentManager manager = new IncidentManager();
        manager.loadData("data/team.csv","data/incidents.csv");

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n=== URBAN WILDLIFE RESCUE ===");
            System.out.println("1. Report a new incident");
            System.out.println("2. View all incidents");
            System.out.println("3. Match & Assign a Team");
            System.out.println("4. Mark incident as completed");
            System.out.println("5. Generate Rescue Report");
            System.out.println("6. Run Concurrent Batch process");
            System.out.println("7. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    reportIncident(scanner, manager);
                    break;
                case "2":
                    viewIncidents(manager);
                    break;
                case "3":
                    matchAndAssignTeam(scanner,manager);
                    break;
                case"4":
                    completeIncident(scanner,manager);
                    break;

                case "5":
                    try {
                        manager.generateReport();
                    } catch (Exception e) {
                        System.out.println("Error generating report: " + e.getMessage());
                    }
                    break;
                case"6":
                    runConcurrentBatch(manager);
                    break;

                case "7":
                    running = false;
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
        scanner.close();
    }

    // --- METHOD 1: REPORT INCIDENT ---
    private static void reportIncident(Scanner scanner, IncidentManager manager) {
        try {
            System.out.print("Animal type (BIRD/MAMMAL/REPTILE): ");
            String type = scanner.nextLine().trim().toUpperCase();
            Animal animal;
            if (type.equals("BIRD")) animal = new Bird();
            else if (type.equals("MAMMAL")) animal = new Mammal();
            else if (type.equals("REPTILE")) animal = new Reptile();
            else {
                throw new InvalidIncidentException("Invalid animal type."+ type);
            }

            System.out.print("Condition (injured/trapped/displaced/abandoned): ");
            String condition = scanner.nextLine().trim();

            System.out.print("Location: ");
            String location = scanner.nextLine().trim();

            System.out.print("Number of animals: ");
            int count = Integer.parseInt(scanner.nextLine().trim());

            boolean danger;
            while (true) {
                System.out.print("Immediate danger? (y/n): ");
                String a = scanner.nextLine().trim();
                if (a.equalsIgnoreCase("y")) { danger = true; break; }
                if (a.equalsIgnoreCase("n")) { danger = false; break; }
                System.out.println("Please enter y or n.");
            }

            System.out.print("Special requirement (e.g., ladder, or press Enter to skip): ");
            String special = scanner.nextLine().trim();

            System.out.print("Reporter contact: ");
            String reporter = scanner.nextLine().trim();

            RescueIncident inc = manager.reportIncident(animal, condition, location, count, danger, special, reporter);

            System.out.println("\n>>> SUCCESS! Incident ID: " + inc.getIncidentId());
            System.out.println(">>> Calculated Priority: " + inc.getPriority());

        } catch (Exception e) {
            System.out.println("Error reporting incident: " + e.getMessage());
        }
    }

    // --- METHOD 2: VIEW INCIDENTS ---
    private static void viewIncidents(IncidentManager manager) {
        List<RescueIncident> incidents = manager.getIncidents();
        if (incidents.isEmpty()) {
            System.out.println("No incidents reported yet.");
            return;
        }

        System.out.println("\n--- ALL INCIDENTS ---");
        for (RescueIncident inc : incidents) {
            System.out.println(inc.toString());
        }
    }

    // --- METHOD 3 3: MATCH & ASSIGN TEAM (UPDATED) ---
    private static void matchAndAssignTeam(Scanner scanner, IncidentManager manager) {
        List<RescueIncident> incidents = manager.getIncidents();
        if (incidents.isEmpty()) {
            System.out.println("No incidents to match.");
            return;
        }

        // 1. Find the highest priority PENDING incident
        RescueIncident highestPriorityInc = null;
        for (RescueIncident inc : incidents) {
            if (inc.getStatus().equals(RescueIncident.PENDING) && !manager.findTeamsFor(inc).isEmpty()) {
                if (highestPriorityInc == null || isHigherPriority(inc, highestPriorityInc)) {
                    highestPriorityInc = inc;
                }
            }
        }

        if (highestPriorityInc == null) {
            System.out.println("No PENDING incident has a suitable team.");
            return;
        }

        System.out.println("Matching team for " + highestPriorityInc.getPriority()
                + " Incident: " + highestPriorityInc.getIncidentId());

        List<RescueTeam> teams = manager.findTeamsFor(highestPriorityInc);

        if (teams.isEmpty()) {
            System.out.println("No suitable teams available. Incident remains PENDING.");
        } else {
            System.out.println("Suitable teams found:");
            for (int i = 0; i < teams.size(); i++) {
                System.out.println(" " + (i + 1) + ". Team " + teams.get(i).getTeamId());
            }

            // 2. Let the coordinator choose!
            System.out.print("Select a team to assign (1-" + teams.size() + "): ");
            try {
                int choice = Integer.parseInt(scanner.nextLine().trim());
                if (choice >= 1 && choice <= teams.size()) {
                    RescueTeam chosenTeam = teams.get(choice - 1);
                    manager.assignTeam(highestPriorityInc, chosenTeam);
                } else {
                    System.out.println("Invalid choice. Assignment cancelled.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Assignment cancelled.");
            } catch (Exception e) {
                System.out.println("Could not assign team: " + e.getMessage());
            }
        }
    }

    // Helper to compare priority
    private static boolean isHigherPriority(RescueIncident inc1, RescueIncident inc2) {
        String[] ranks = {"CRITICAL", "HIGH", "MEDIUM", "LOW"};
        int rank1 = 3, rank2 = 3;
        for (int i = 0; i < 4; i++) {
            if (inc1.getPriority().equals(ranks[i])) rank1 = i;
            if (inc2.getPriority().equals(ranks[i])) rank2 = i;
        }
        return rank1 < rank2;
    }
    private static void completeIncident(Scanner scanner, IncidentManager manager) {
        System.out.print("Enter Incident ID to mark as completed: ");
        String id = scanner.nextLine().trim();
        try {
            manager.completeIncident(id);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    //concurrend
    private static void runConcurrentBatch(IncidentManager manager) {
        System.out.println("\n--- RUNNING CONCURRENT BATCH PROCESSING ---");
        try {
            // This processes the REAL incidents loaded in memory
            manager.processPrioritiesConcurrently();
        } catch (Exception e) {
            System.out.println("Error during concurrent processing: " + e.getMessage());
        }
    }
}
