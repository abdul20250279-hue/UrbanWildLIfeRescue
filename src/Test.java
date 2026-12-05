import rescue.model.Animal;
import rescue.model.Bird;
import rescue.model.Mammal;
import rescue.model.Reptile;
import rescue.model.RescueIncident;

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