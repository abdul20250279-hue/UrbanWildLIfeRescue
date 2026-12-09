import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import rescue.model.Bird;
import rescue.model.Reptile;
import rescue.model.RescueIncident;
import rescue.service.PriorityCalculator;

public class PriorityCalculatorTest {

    @Test
    public void testCriticalPriority() {
        PriorityCalculator calc = new PriorityCalculator();
        // Injured (4) + Bird (3) + Danger (5) + Roof (2) + 1 animal (1) = 15 -> CRITICAL
        RescueIncident inc = new RescueIncident(
                new Bird(), "injured", "City Centre Roof", 1, true, "climbing", "0771234567"
        );
        assertEquals("CRITICAL", calc.calculate(inc));
    }

    @Test
    public void testMediumPriority() {
        PriorityCalculator calc = new PriorityCalculator();
        // Abandoned (1) + Bird (3) + No Danger (0) + Park (0) + 1 animal (1) = 5 -> MEDIUM
        RescueIncident inc = new RescueIncident(
                new Bird(), "abandoned", "Park", 1, false, "", "0771234567"
        );
        assertEquals("MEDIUM", calc.calculate(inc));
    }

    @Test
    public void testLowPriority() {
        PriorityCalculator calc = new PriorityCalculator();
        // Abandoned (1) + Reptile (1) + No Danger (0) + Park (0) + 1 animal (1) = 3 -> LOW
        RescueIncident inc = new RescueIncident(
                new Reptile(), "abandoned", "Park", 1, false, "", "0771234567"
        );
        assertEquals("LOW", calc.calculate(inc));
    }
}