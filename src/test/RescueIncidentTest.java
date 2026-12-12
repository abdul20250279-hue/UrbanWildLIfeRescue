import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import rescue.model.Bird;
import rescue.model.RescueIncident;

/** Brief section 1: incident reporting, ID generation, status changes. */
public class RescueIncidentTest {

    private RescueIncident valid() {
        return new RescueIncident(new Bird(), "injured", "Roof", 1, true, "ladder", "0771234567");
    }

    @Test
    public void testValidIncidentCreation() {
        RescueIncident inc = valid();
        assertNotNull(inc.getIncidentId());
        assertEquals("PENDING", inc.getStatus());
    }

    @Test
    public void testGettersReturnConstructorValues() {
        RescueIncident inc = valid();
        assertEquals("BIRD", inc.getAnimal().getType());
        assertEquals("injured", inc.getCondition());
        assertEquals("Roof", inc.getLocation());
        assertEquals(1, inc.getNumberOfAnimals());
        assertTrue(inc.isImmediateDanger());
        assertEquals("ladder", inc.getSpecialRequirement());
        assertEquals("0771234567", inc.getReporterContact());
    }

    @Test
    public void testDefaultPriorityAndNoTeam() {
        RescueIncident inc = valid();
        assertEquals("LOW", inc.getPriority());
        assertEquals("", inc.getAssignedTeamId());
    }

    @Test
    public void testGeneratedIdFormatAndUniqueness() {
        String id = valid().getIncidentId();
        assertTrue(id.startsWith("INC-"));
        assertEquals(10, id.length());
        assertNotEquals(valid().getIncidentId(), valid().getIncidentId());
    }

    @Test
    public void testExplicitIdIsKept() {
        RescueIncident inc = new RescueIncident("INC-abc123", new Bird(), "injured",
                "Roof", 1, true, "", "0771234567");
        assertEquals("INC-abc123", inc.getIncidentId());
    }

    @Test
    public void testAssignTeamSetsIdAndStatus() {
        RescueIncident inc = valid();
        inc.assignTeam("T01");
        assertEquals("T01", inc.getAssignedTeamId());
        assertEquals("ASSIGNED", inc.getStatus());
    }

    @Test
    public void testMarkCompleted() {
        RescueIncident inc = valid();
        inc.assignTeam("T01");
        inc.markCompleted();
        assertEquals("COMPLETED", inc.getStatus());
    }

    @Test
    public void testSetPriority() {
        RescueIncident inc = valid();
        inc.setPriority("CRITICAL");
        assertEquals("CRITICAL", inc.getPriority());
    }

    @Test
    public void testToStringWithAndWithoutTeam() {
        RescueIncident inc = new RescueIncident("INC-123456", new Bird(), "injured",
                "Roof", 1, true, "", "0771234567");
        assertEquals("INC-123456 | BIRD | injured | LOW | PENDING", inc.toString());
        inc.assignTeam("T01");
        assertEquals("INC-123456 | BIRD | injured | LOW | ASSIGNED | T01", inc.toString());
    }
}
