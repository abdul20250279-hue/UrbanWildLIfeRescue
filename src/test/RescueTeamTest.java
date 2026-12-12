import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import rescue.model.RescueTeam;
import java.util.Arrays;

/** Brief section 2: rescue team profiles, availability and capacity. */
public class RescueTeamTest {

    private RescueTeam newTeam(String status, int max) {
        return new RescueTeam("T01", Arrays.asList("Alice", "Bob"),
                Arrays.asList("BIRD", "MAMMAL"), Arrays.asList("climbing", "firstaid"),
                Arrays.asList("ladder", "carrier"), status, max);
    }

    @Test
    public void testTeamCapacityAndStatus() {
        RescueTeam team = new RescueTeam(
                "T01", Arrays.asList("Alice"), Arrays.asList("BIRD"),
                Arrays.asList("climbing"), Arrays.asList("ladder"), "AVAILABLE", 1);

        assertTrue(team.hasCapacity());
        assertEquals("AVAILABLE", team.getStatus());
        assertEquals(0, team.getCurrentLoad());

        team.addIncident();
        assertFalse(team.hasCapacity());
        assertEquals("ASSIGNED", team.getStatus());
        assertEquals(1, team.getCurrentLoad());

        team.completeIncident();
        assertTrue(team.hasCapacity());
        assertEquals("AVAILABLE", team.getStatus());
        assertEquals(0, team.getCurrentLoad());
    }

    @Test
    public void testNewTeamStoresItsData() {
        RescueTeam team = newTeam("AVAILABLE", 2);
        assertEquals("T01", team.getTeamId());
        assertEquals(2, team.getMembers().size());
        assertEquals(2, team.getMaxIncidents());
        assertEquals(0, team.getCurrentLoad());
    }

    @Test
    public void testUnavailableTeamHasNoCapacity() {
        assertFalse(newTeam("UNAVAILABLE", 2).hasCapacity());
    }

    @Test
    public void testTeamBelowLimitStaysAvailable() {
        RescueTeam team = newTeam("AVAILABLE", 2);
        team.addIncident();
        assertEquals(1, team.getCurrentLoad());
        assertEquals("AVAILABLE", team.getStatus());
        assertTrue(team.hasCapacity());
    }

    @Test
    public void testTeamBecomesAssignedAtLimit() {
        RescueTeam team = newTeam("AVAILABLE", 2);
        team.addIncident();
        team.addIncident();
        assertEquals("ASSIGNED", team.getStatus());
        assertFalse(team.hasCapacity());
    }

    @Test
    public void testLoadNeverGoesBelowZero() {
        RescueTeam team = newTeam("AVAILABLE", 2);
        team.completeIncident();
        team.completeIncident();
        assertEquals(0, team.getCurrentLoad());
    }

    @Test
    public void testHandlesAnimal() {
        RescueTeam team = newTeam("AVAILABLE", 2);
        assertTrue(team.handlesAnimal("BIRD"));
        assertTrue(team.handlesAnimal("MAMMAL"));
        assertFalse(team.handlesAnimal("REPTILE"));
    }

    @Test
    public void testHasSkill() {
        RescueTeam team = newTeam("AVAILABLE", 2);
        assertTrue(team.hasSkill("climbing"));
        assertFalse(team.hasSkill("handling"));
    }

    @Test
    public void testHasEquipment() {
        RescueTeam team = newTeam("AVAILABLE", 2);
        assertTrue(team.hasEquipment("ladder"));
        assertFalse(team.hasEquipment("tongs"));
    }

    @Test
    public void testToString() {
        assertEquals("T01 (AVAILABLE, 0/2)", newTeam("AVAILABLE", 2).toString());
    }
}
