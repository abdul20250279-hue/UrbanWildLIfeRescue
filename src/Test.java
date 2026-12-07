import rescue.model.Animal;
import rescue.model.Bird;
import rescue.model.Mammal;
import rescue.model.Reptile;
import rescue.model.RescueIncident;
import rescue.model.RescueTeam;
import java.util.Arrays;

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
    }
}
//test the rescue team
    public static void main(String[] args) {
        // Create a team that handles Birds, has climbing skill, max 2 incidents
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
    }