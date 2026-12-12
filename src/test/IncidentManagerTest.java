import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import rescue.exception.TeamAssignmentException;
import rescue.model.*;
import rescue.service.IncidentManager;

import java.util.Arrays;
import java.util.List;

public class IncidentManagerTest {

    private IncidentManager manager;

    @BeforeEach
    public void setUp() {
        // Use your normal empty constructor!
        manager = new IncidentManager();
        // Load the real files so we have data to test with
        manager.loadData("data/team.csv", "data/incidents.csv");
    }

    // ----- TEST 1: Loading Data -----
    @Test
    public void testLoadDataLoadsTeams() {
        assertEquals(4, manager.getTeams().size(), "Should load 4 teams from team.csv");
    }

    // ----- TEST 2: Reporting & Priority -----
    @Test
    public void testReportIncidentSetsCriticalPriority() throws Exception {
        RescueIncident inc = manager.reportIncident(
                new Bird(), "injured", "City Centre Roof", 1, true, "ladder", "0771234567"
        );
        assertEquals("CRITICAL", inc.getPriority());
        assertEquals("PENDING", inc.getStatus());
    }

    // ----- TEST 3: Matching Suitable Teams -----
    @Test
    public void testFindSuitableTeams() throws Exception {
        RescueIncident inc = manager.reportIncident(
                new Bird(), "injured", "City Centre Roof", 1, true, "ladder", "0771234567"
        );

        List<RescueTeam> teams = manager.findTeamsFor(inc);
        // T01 and T04 handle birds and have climbing skill. T03 is unavailable.
        assertTrue(teams.size() >= 2);
    }

    // ----- TEST 4: Exception - Assigning Unavailable Team -----
    @Test
    public void testAssigningUnavailableTeamThrowsException() throws Exception {
        RescueIncident inc = new RescueIncident(new Bird(), "injured", "Roof", 1, true, "ladder", "0771234567");

        RescueTeam unavailableTeam = new RescueTeam(
                "T03", Arrays.asList("David"), Arrays.asList("BIRD"),
                Arrays.asList("climbing"), Arrays.asList("ladder"), "UNAVAILABLE", 2);

        assertThrows(TeamAssignmentException.class, () -> {
            manager.assignTeam(inc, unavailableTeam);
        });
    }

    // ----- TEST 5: Exception - Assigning Team Without Equipment -----
    @Test
    public void testAssigningTeamWithoutEquipmentThrowsException() throws Exception {
        // Bird needs "ladder" equipment
        RescueIncident inc = new RescueIncident(new Bird(), "injured", "Roof", 1, true, "ladder", "0771234567");

        // T02 does not have a ladder
        RescueTeam noLadderTeam = new RescueTeam(
                "T02", Arrays.asList("Carol"), Arrays.asList("BIRD"),
                Arrays.asList("climbing"), Arrays.asList("net"), "AVAILABLE", 2);

        assertThrows(TeamAssignmentException.class, () -> {
            manager.assignTeam(inc, noLadderTeam);
        });
    }

    // ----- TEST 6: Assign and Complete Workflow -----
    @Test
    public void testAssignAndCompleteWorkflow() throws Exception {
        // 1. Report an incident
        RescueIncident inc = manager.reportIncident(
                new Bird(), "injured", "Roof", 1, true, "ladder", "0771234567"
        );

        // 2. Get an available team (T01)
        RescueTeam team = manager.getTeams().get(0);
        int initialLoad = team.getCurrentLoad();

        // 3. Assign team
        manager.assignTeam(inc, team);
        assertEquals("ASSIGNED", inc.getStatus());
        assertEquals(initialLoad + 1, team.getCurrentLoad());

        // 4. Complete incident
        manager.completeIncident(inc.getIncidentId());
        assertEquals("COMPLETED", inc.getStatus());
        assertEquals(initialLoad, team.getCurrentLoad(), "Team load should decrease after completion");
    }

    // ----- TEST 7: Exception - Completing a Pending Incident -----
    @Test
    public void testCompletingPendingIncidentThrowsException() throws Exception {
        RescueIncident inc = manager.reportIncident(
                new Bird(), "injured", "Roof", 1, true, "ladder", "0771234567"
        );
        // It is currently PENDING, not ASSIGNED
        assertThrows(Exception.class, () -> {
            manager.completeIncident(inc.getIncidentId());
        });
    }

    // ----- TEST 8: Concurrency (Threads) -----
    @Test
    public void testConcurrentProcessingRecalculatesPriority() throws Exception {
        // Report an incident through the manager so it's in the list
        RescueIncident inc = manager.reportIncident(
                new Bird(), "injured", "Roof", 1, true, "ladder", "0771234567"
        );

        // Tamper with the priority
        inc.setPriority("LOW");

        // Run the concurrent batch processing
        manager.processPrioritiesConcurrently();

        // Assert it was recalculated back to CRITICAL
        assertEquals("CRITICAL", inc.getPriority(), "Concurrency thread should have recalculated to CRITICAL");
    }
}