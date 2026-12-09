import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import rescue.model.RescueTeam;
import java.util.Arrays;

public class RescueTeamTest {

    @Test
    public void testTeamCapacityAndStatus() {
        // Max 1 incident
        RescueTeam team = new RescueTeam(
                "T01", Arrays.asList("Alice"), Arrays.asList("BIRD"),
                Arrays.asList("climbing"), Arrays.asList("ladder"), "AVAILABLE", 1
        );

        assertTrue(team.hasCapacity());

        team.addIncident();
        assertFalse(team.hasCapacity());

        team.completeIncident();
        assertTrue(team.hasCapacity());
    }
}