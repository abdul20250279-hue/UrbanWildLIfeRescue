import rescue.model.Animal;
import rescue.model.Bird;
import rescue.model.Mammal;
import rescue.model.Reptile;
import rescue.model.RescueIncident;
import rescue.model.RescueTeam;
import java.util.Arrays;
import java.util.ArrayList;
import rescue.file.FileManager;
import java.util.List;
import rescue.service.IncidentManager;
import rescue.service.ConcurrentProcessor;

public class Test {
    public static void main(String[] args) {
        Animal bird = new Bird();
        Animal mammal = new Mammal();
        Animal reptile = new Reptile();

        RescueIncident myIncident = new RescueIncident(
                bird,
                "injured",
                "City Centre Roof",
                1,
                true,
                "climbing",
                "0771234567"
        );

        System.out.println("--- INCIDENT REPORT ---");
        System.out.println("ID: " + myIncident.getIncidentId());
        System.out.println("Animal: " + myIncident.getAnimal().getType());
        System.out.println("Location: " + myIncident.getLocation());
        System.out.println("Status: " + myIncident.getStatus());
        System.out.println("Reptile Test: " + reptile.requiredSkill());


//test the rescue team
        // Create a team that handles Birds, has climbing skill, max 2 incidents
        System.out.println("--- TESTING RESCUE TEAM ---");
        RescueTeam team = new RescueTeam(
                "T01",
                Arrays.asList("Alice", "Bob"),      // members
                Arrays.asList("BIRD", "MAMMAL"),    // animal types
                Arrays.asList("climbing", "firstaid"), // skills
                Arrays.asList("ladder", "carrier"), // equipment
                "AVAILABLE",
                2                                   // max incidents
        );

        System.out.println("Team: " + team);
        System.out.println("Can handle Bird? " + team.handlesAnimal("BIRD"));
        System.out.println("Has climbing skill? " + team.hasSkill("climbing"));
        System.out.println("Has tongs equipment? " + team.hasEquipment("tongs"));

        // Test capacity
        System.out.println("Has capacity right now? " + team.hasCapacity());

        // Assign them an incident and check again
        team.addIncident();
        System.out.println("After 1 incident: " + team);
        System.out.println("Has capacity now? " + team.hasCapacity());

        team.addIncident();
        System.out.println("After 2 incidents: " + team);
        System.out.println("Has capacity now? " + team.hasCapacity());


        System.out.println("--- TESTING FILE MANAGER ---");

        // 1. Instantiate the FileManager
        FileManager fm = new FileManager();

        // 2. Test Loading Team from the CSV
        System.out.println("\n1. Loading teams from data/team.csv...");
        List<RescueTeam> teams = fm.loadTeams("data/team.csv");

        if (teams.isEmpty()) {
            System.out.println("FAIL: No teams loaded. Check if the file is named 'team.csv' inside the data folder.");
        } else {
            System.out.println("PASS: Loaded " + teams.size() + " teams.");
            for (RescueTeam t : teams) {
                System.out.println("   -> " + t.getTeamId() + " | Status: " + t.getStatus());
            }
        }

        // 3. Test Saving a New Incident
        System.out.println("\n2. Testing saving a new incident...");

        // Create a test incident
        RescueIncident newIncident = new RescueIncident(
                new Bird(), "trapped", "Town Hall Roof", 1, true, "ladder", "0779998888"
        );
        newIncident.setPriority("CRITICAL");

        // Try to save it
        try {
            fm.saveIncident("data/incidents.csv", newIncident);
            System.out.println("Check your data/incidents.csv file to see the new row!");
        } catch (Exception e) {
            System.out.println("FAIL: Could not save incident - " + e.getMessage());
        }

        System.out.println("--- TESTING FULL WORKFLOW ---");

        IncidentManager manager = new IncidentManager();

        // 1. Test FileManager (Loading teams)
        System.out.println("\n1. Loading teams...");
        manager.loadData("data/team.csv","data/incidents.csv");

        // 2. Test PriorityCalculator & FileManager (Reporting)
        try {
            System.out.println("\n2. Reporting an incident (Trapped Bird on Roof)...");
            RescueIncident inc = manager.reportIncident(
                    new Bird(), "trapped", "Roof", 1, true, "ladder", "077"
            );
            System.out.println("Incident ID: " + inc.getIncidentId());
            System.out.println("Calculated Priority: " + inc.getPriority());

            // 3. Test TeamMatcher (Finding a team)
            System.out.println("\n3. Finding a team for this incident...");
            List<RescueTeam> suitableTeams = manager.findTeamsFor(inc);

            if (suitableTeams.isEmpty()) {
                System.out.println("No teams found (Incident stays PENDING).");
            } else {
                for (RescueTeam t : suitableTeams) {
                    System.out.println("Found suitable team: " + t.getTeamId());
                }
            }

            // 4. Test Assigning the Team
            if (!suitableTeams.isEmpty()) {
                System.out.println("\n4. Assigning the team...");
                manager.assignTeam(inc, suitableTeams.get(0));
                System.out.println("Incident Status is now: " + inc.getStatus());
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }

        System.out.println("\n-----TESTING CONCURRENCY");
// 1. Create a list of incidents to process
        List<RescueIncident> batch = new ArrayList<>();
        batch.add(new RescueIncident(new Bird(), "injured", "Roof", 1, true, "ladder", "077"));
        batch.add(new RescueIncident(new Mammal(), "trapped", "Road", 1, false, "", "077"));
        batch.add(new RescueIncident(new Reptile(), "displaced", "Garden", 1, false, "", "077"));
        batch.add(new RescueIncident(new Bird(), "abandoned", "Tree", 2, false, "", "077"));

// 2. Process them all concurrently
        ConcurrentProcessor processor = new ConcurrentProcessor();
        processor.processBatch(batch);
    }

}




