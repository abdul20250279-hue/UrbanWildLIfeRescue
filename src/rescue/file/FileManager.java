package rescue.file;

import rescue.model.*;
import rescue.exception.InvalidIncident;
import java.io.*;
import java.util.*;

public class FileManager {

    public List<RescueTeam> loadTeams(String filePath) {
        List<RescueTeam> teams = new ArrayList<>();
        File file = new File(filePath);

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

                    RescueTeam team = new RescueTeam(
                            parts[0].trim(), members, animals, skills, equip,
                            parts[5].trim(), Integer.parseInt(parts[6].trim())
                    );
                    teams.add(team);

                } catch (Exception e) {
                    System.out.println("Skipping bad row: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading teams file: " + e.getMessage());
        }
        return teams;
    }

    public void saveIncident(String filePath, RescueIncident inc) throws InvalidIncident {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, true))) {
            String row = String.join(",",
                    inc.getIncidentId(), inc.getAnimal().getType(), inc.getCondition(),
                    inc.getLocation(), String.valueOf(inc.getNumberOfAnimals()),
                    String.valueOf(inc.isImmediateDanger()), inc.getSpecialRequirement(),
                    inc.getReporterContact(), inc.getPriority(), inc.getStatus(), inc.getAssignedTeamId()
            );
            writer.write(row);
            writer.newLine();
            System.out.println("Incident saved to " + filePath);
        } catch (IOException e) {
            throw new InvalidIncident("Could not save incident: " + e.getMessage());
        }
    }
}