import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import rescue.model.*;
import rescue.service.PriorityCalculator;

/** Brief section 3: automatic priority calculation (Critical / High / Medium / Low). */
public class PriorityCalculatorTest {

    private final PriorityCalculator calc = new PriorityCalculator();

    private String priority(Animal animal, String condition, String location,
                            int count, boolean danger) {
        return calc.calculate(new RescueIncident(animal, condition, location,
                count, danger, "", "0771234567"));
    }

    // ----- the four priority levels -----

    @Test
    public void testCriticalPriority() {
        // Injured (4) + Bird (3) + Danger (5) + Roof (2) + 1 animal (1) = 15
        assertEquals("CRITICAL", priority(new Bird(), "injured", "City Centre Roof", 1, true));
    }

    @Test
    public void testHighPriority() {
        // Trapped (3) + Mammal (2) + Road (3) + 1 animal (1) = 9
        assertEquals("HIGH", priority(new Mammal(), "trapped", "Road", 1, false));
    }

    @Test
    public void testMediumPriority() {
        // Abandoned (1) + Bird (3) + 1 animal (1) = 5
        assertEquals("MEDIUM", priority(new Bird(), "abandoned", "Park", 1, false));
    }

    @Test
    public void testLowPriority() {
        // Abandoned (1) + Reptile (1) + 1 animal (1) = 3
        assertEquals("LOW", priority(new Reptile(), "abandoned", "Park", 1, false));
    }

    // ----- boundaries between levels -----

    @Test
    public void testScoreOfFourIsMedium() {
        assertEquals("MEDIUM", priority(new Reptile(), "displaced", "Garden", 1, false)); // 1+2+1
    }

    @Test
    public void testScoreOfSevenIsMedium() {
        assertEquals("MEDIUM", priority(new Mammal(), "trapped", "Garden", 2, false));    // 2+3+2
    }

    @Test
    public void testScoreOfEightIsHigh() {
        assertEquals("HIGH", priority(new Mammal(), "injured", "Garden", 2, false));      // 2+4+2
    }

    @Test
    public void testScoreOfElevenIsHigh() {
        assertEquals("HIGH", priority(new Bird(), "injured", "Garden", 4, false));        // 3+4+4
    }

    @Test
    public void testScoreOfTwelveIsCritical() {
        assertEquals("CRITICAL", priority(new Bird(), "injured", "Garden", 5, false));    // 3+4+5
    }

    // ----- each scoring rule -----

    @Test
    public void testAnimalBasePoints() {
        assertEquals("MEDIUM", priority(new Bird(), "abandoned", "Garden", 1, false));   // 3+1+1 = 5
        assertEquals("MEDIUM", priority(new Mammal(), "abandoned", "Garden", 1, false)); // 2+1+1 = 4
        assertEquals("LOW", priority(new Reptile(), "abandoned", "Garden", 1, false));   // 1+1+1 = 3
    }

    @Test
    public void testConditionPoints() {
        assertEquals("MEDIUM", priority(new Reptile(), "injured", "Garden", 1, false));   // 1+4+1 = 6
        assertEquals("MEDIUM", priority(new Reptile(), "trapped", "Garden", 1, false));   // 1+3+1 = 5
        assertEquals("MEDIUM", priority(new Reptile(), "displaced", "Garden", 1, false)); // 1+2+1 = 4
        assertEquals("LOW", priority(new Reptile(), "abandoned", "Garden", 1, false));    // 1+1+1 = 3
    }

    @Test
    public void testImmediateDangerAddsFivePoints() {
        assertEquals("MEDIUM", priority(new Mammal(), "displaced", "Garden", 1, false)); // 5
        assertEquals("HIGH", priority(new Mammal(), "displaced", "Garden", 1, true));    // 10
    }

    @Test
    public void testRoadAndTrafficAddThreePoints() {
        assertEquals("HIGH", priority(new Mammal(), "displaced", "Main Road", 1, false));
        assertEquals("HIGH", priority(new Mammal(), "displaced", "Traffic Island", 1, false));
    }

    @Test
    public void testRoofBridgeAndHighAddTwoPoints() {
        assertEquals("MEDIUM", priority(new Mammal(), "injured", "Garden", 1, false)); // 7
        String[] places = {"Roof", "Old Bridge", "High Wall"};
        for (String place : places) {
            assertEquals("HIGH", priority(new Mammal(), "injured", place, 1, false), place);
        }
    }

    @Test
    public void testRoofAndRoadBothApply() {
        assertEquals("HIGH", priority(new Reptile(), "abandoned", "Roof Road", 1, false)); // 3+2+3 = 8
    }

    @Test
    public void testLocationCheckIgnoresCase() {
        assertEquals("HIGH", priority(new Mammal(), "injured", "CITY ROOF", 1, false));
    }

    @Test
    public void testAnimalCountIsCappedAtFive() {
        assertEquals(priority(new Bird(), "injured", "Garden", 5, false),
                priority(new Bird(), "injured", "Garden", 10, false));
    }
}
