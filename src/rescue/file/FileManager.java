package rescue.file;

import rescue.exception.InvalidFileException;
import rescue.model.*;

import java.io.*;
import java.util.*;

public class FileManager {

    // 1. LOAD TEAMS FROM CSV
    public List<RescueTeam> loadTeams(String filePath) {
        List<RescueTeam> teams = new ArrayList<>();
        File file = new File(filePath);
        Set<String> seenIds = new HashSet<>();

        if (!file.exists()) {
            System.out.println("Warning: " + filePath + " not found.");
            return teams;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // Skip header

            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = line.split(",", -1);
                if (parts.length < 7) continue;

                try {
                    List<String> members = Arrays.asList(parts[1].split(";"));
                    List<String> animals = Arrays.asList(parts[2].split(";"));
                    List<String> skills  = Arrays.asList(parts[3].split(";"));
                    List<String> equip   = Arrays.asList(parts[4].split(";"));
                    String teamId = parts[0].trim();
                    if (seenIds.contains(teamId)) {
                        System.out.println("Skipping duplicate team ID: " + teamId);
                        continue;
                    }

                    RescueTeam team = new RescueTeam(
                            parts[0].trim(), members, animals, skills, equip,
                            parts[5].trim(), Integer.parseInt(parts[6].trim())
                    );
                    teams.add(team);
                    seenIds.add(teamId);
                } catch (Exception e) {
                    System.out.println("Skipping bad team row: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading teams file: " + e.getMessage());
        }
        return teams;
    }

    // LOAD INCIDENTS FROM CSV
    public List<RescueIncident> loadIncidents(String filePath) {
        List<RescueIncident> incidents = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) return incidents;
        Set<String> seenIds = new HashSet<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // Skip header
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;

                // Simple quote aware split
                String[] parts = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
                if (parts.length < 11) continue;

                try {
                    String animalType = parts[1].trim().toUpperCase();
                    Animal animal;
                    if (animalType.equals("BIRD")) animal = new Bird();
                    else if (animalType.equals("MAMMAL")) animal = new Mammal();
                    else if (animalType.equals("REPTILE")) animal = new Reptile();
                    else throw new IllegalArgumentException("Unknown animal type");

                    String incidentId = parts[0].trim();
                    if (seenIds.contains(incidentId)) {
                        throw new IllegalArgumentException("Duplicate incident ID");
                    }

                    String dangerStr = parts[5].trim().toLowerCase();
                    if (!dangerStr.equals("true") && !dangerStr.equals("false")) {
                        throw new IllegalArgumentException("Invalid boolean value");
                    }
                    boolean danger = Boolean.parseBoolean(dangerStr);

                    RescueIncident inc = new RescueIncident(
                            incidentId, animal, unquote(parts[2]), unquote(parts[3]),
                            Integer.parseInt(parts[4].trim()), danger,
                            unquote(parts[6]), unquote(parts[7])
                    );

                    inc.setPriority(parts[8].trim());

                    // Restore assignment status
                    String status = parts[9].trim();
                    String teamId = parts[10].trim();

// Validate status
                    if (!status.equals("PENDING") && !status.equals("ASSIGNED") && !status.equals("COMPLETED")) {
                        throw new IllegalArgumentException("Invalid status: " + status);
                    }

// Completed/Assigned must have a team
                    if ((status.equals("ASSIGNED") || status.equals("COMPLETED")) && teamId.isEmpty()) {
                        throw new IllegalArgumentException("Assigned/Completed incident missing team ID");
                    }

                    if (!teamId.isEmpty()) {
                        inc.assignTeam(teamId);
                        if (status.equals("COMPLETED")) inc.markCompleted();
                    }
                    incidents.add(inc);
                    seenIds.add(incidentId);
                } catch (Exception e) {
                    System.out.println("Skipping bad incident row: " + line);
                    try (BufferedWriter writer = new BufferedWriter(new FileWriter("data/rejected_rows.txt", true))) {
                        writer.write(line);
                        writer.newLine();
                    } catch (IOException ex) {
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading incidents: " + e.getMessage());
        }
        return incidents;
    }

    // Helper to remove quotes
    private String unquote(String str) {
        if (str == null) return "";
        str = str.trim();
        if (str.startsWith("\"") && str.endsWith("\"")) {
            str = str.substring(1, str.length() - 1).replace("\"\"", "\"");
        }
        return str;
    }

    public void saveIncident(String filePath, RescueIncident inc) throws InvalidFileException {
        File file = new File(filePath);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, true))) {
            // If file is new, write the header first
            if (file.length() == 0) {
                writer.write("incidentId,animalType,condition,location,numberOfAnimals,immediateDanger,specialRequirement,reporterContact,priority,status,assignedTeam");
                writer.newLine();
            }

            // Wrap strings in quotes to handle commas (e.g. "Main St, Colombo")
            String row = String.join(",",
                    inc.getIncidentId(),
                    inc.getAnimal().getType(),
                    escapeCsv(inc.getCondition()),
                    escapeCsv(inc.getLocation()),
                    String.valueOf(inc.getNumberOfAnimals()),
                    String.valueOf(inc.isImmediateDanger()),
                    escapeCsv(inc.getSpecialRequirement()),
                    escapeCsv(inc.getReporterContact()),
                    inc.getPriority(),
                    inc.getStatus(),
                    inc.getAssignedTeamId()
            );
            writer.write(row);
            writer.newLine();

        } catch (IOException e) {
            throw new InvalidFileException("Could not save incident: " + e.getMessage());
        }
    }

    // Helper to put quotes around strings and escape internal quotes
    private String escapeCsv(String value) {
        if (value == null) return "\"\"";
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
    // SAVE ALL INCIDENTS
    public void saveAllIncidents(String filePath, List<RescueIncident> incidents) throws InvalidFileException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("incidentId,animalType,condition,location,numberOfAnimals,immediateDanger,specialRequirement,reporterContact,priority,status,assignedTeam");
            writer.newLine();

            for (RescueIncident inc : incidents) {
                String row = String.join(",",
                        inc.getIncidentId(), inc.getAnimal().getType(), escapeCsv(inc.getCondition()),
                        escapeCsv(inc.getLocation()), String.valueOf(inc.getNumberOfAnimals()),
                        String.valueOf(inc.isImmediateDanger()), escapeCsv(inc.getSpecialRequirement()),
                        escapeCsv(inc.getReporterContact()), inc.getPriority(), inc.getStatus(), inc.getAssignedTeamId()
                );
                writer.write(row);
                writer.newLine();
            }
        } catch (IOException e) {
            throw new InvalidFileException("Could not update incidents file: " + e.getMessage());
        }
    }
    // GENERATE REPORT
    public void generateReport(String filePath, List<RescueIncident> incidents) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("=== URBAN WILDLIFE RESCUE REPORT ===");
            writer.newLine();
            writer.write("Generated on: " + new java.util.Date());
            writer.newLine();
            writer.newLine();

            int pendingCount = 0;
            int completedCount = 0;

            writer.write("--- PENDING INCIDENTS ---");
            writer.newLine();
            for (RescueIncident inc : incidents) {
                if (inc.getStatus().equals(RescueIncident.PENDING)) {
                    writer.write(inc.toString());
                    writer.newLine();
                    pendingCount++;
                }
            }
            writer.write("--- ASSIGNED INCIDENTS ---");
            writer.newLine();
            for (RescueIncident inc : incidents) {
                if (inc.getStatus().equals(RescueIncident.ASSIGNED)) {
                    writer.write(inc.toString());
                    writer.newLine();
                }
            }

            writer.newLine();
            writer.write("--- COMPLETED INCIDENTS ---");
            writer.newLine();
            for (RescueIncident inc : incidents) {
                if (inc.getStatus().equals(RescueIncident.COMPLETED)) {
                    writer.write(inc.toString());
                    writer.newLine();
                    completedCount++;
                }
            }

            int assignedCount = 0;
            for (RescueIncident inc : incidents) {
                if (inc.getStatus().equals(RescueIncident.ASSIGNED)) assignedCount++;
            }
            writer.write("SUMMARY: " + pendingCount + " Pending, " + assignedCount + " Assigned, " + completedCount + " Completed.");
            System.out.println("Report generated successfully at: " + filePath);

        } catch (IOException e) {
            System.out.println("Error generating report: " + e.getMessage());
        }
    }
}