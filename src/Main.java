import rescue.model.*;
import rescue.service.IncidentManager;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        IncidentManager manager = new IncidentManager();
        manager.loadData("data/team.csv");

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n=== URBAN WILDLIFE RESCUE ===");
            System.out.println("1. Report a new incident");
            System.out.println("2. View all incidents");
            System.out.println("3. Match & Assign a Team");
            System.out.println("4. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    reportIncident(scanner, manager);
                    break;
                case "2":
                    viewIncidents(manager);
                    break;
                case "3":
                    matchAndAssignTeam(manager);
                    break;
                case "4":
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
            String type = scanner.nextLine().toUpperCase();
            Animal animal;
            if (type.equals("BIRD")) animal = new Bird();
            else if (type.equals("MAMMAL")) animal = new Mammal();
            else if (type.equals("REPTILE")) animal = new Reptile();
            else {
                System.out.println("Invalid animal type.");
                return;
            }

            System.out.print("Condition (injured/trapped/displaced/abandoned): ");
            String condition = scanner.nextLine();

            System.out.print("Location: ");
            String location = scanner.nextLine();

            System.out.print("Number of animals: ");
            int count = Integer.parseInt(scanner.nextLine());

            System.out.print("Immediate danger? (y/n): ");
            boolean danger = scanner.nextLine().equalsIgnoreCase("y");

            System.out.print("Special requirement (e.g., ladder, or press Enter to skip): ");
            String special = scanner.nextLine();

            System.out.print("Reporter contact: ");
            String reporter = scanner.nextLine();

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

    private static void matchAndAssignTeam(IncidentManager manager) {
        List<RescueIncident> incidents = manager.getIncidents();
        if (incidents.isEmpty()) {
            System.out.println("No incidents to match.");
            return;
        }

        // Match the most recently added incident
        RescueIncident latest = incidents.get(incidents.size() - 1);
        System.out.println("Matching team for Incident: " + latest.getIncidentId());

        // Use TeamMatcher via the Manager
        List<RescueTeam> teams = manager.findTeamsFor(latest);

        if (teams.isEmpty()) {
            System.out.println("No suitable teams available. Incident remains PENDING.");
        } else {
            System.out.println("Suitable teams found:");
            for (int i = 0; i < teams.size(); i++) {
                System.out.println(" " + (i + 1) + ". Team " + teams.get(i).getTeamId()
                        + " (Load: " + teams.get(i).getCurrentLoad() + "/" + teams.get(i).getMaxIncidents() + ")");
            }

            // Automatically assign the best team (the first one in the sorted list)
            RescueTeam bestTeam = teams.get(0);
            try {
                manager.assignTeam(latest, bestTeam);
            } catch (Exception e) {
                System.out.println("Could not assign team: " + e.getMessage());
            }
        }
    }
}
