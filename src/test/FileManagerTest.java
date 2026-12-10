import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import rescue.file.FileManager;
import rescue.model.*;
import rescue.exception.InvalidFileException;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class FileManagerTest {

    // 1. File Integrity: Check if contents are correct
    @Test
    public void testLoadTeamsContent() {
        FileManager fm = new FileManager();
        List<RescueTeam> teams = fm.loadTeams("data/team.csv");

        assertFalse(teams.isEmpty());
        // Check the first team (T01) matches your CSV exactly
        RescueTeam t01 = teams.get(0);
        assertEquals("T01", t01.getTeamId());
        assertTrue(t01.getSkills().contains("climbing"));
        assertTrue(t01.getAnimalTypes().contains("BIRD"));
    }

    // 2. File Integrity: Missing file returns empty list
    @Test
    public void testMissingFileReturnsEmptyList() {
        FileManager fm = new FileManager();
        List<RescueTeam> teams = fm.loadTeams("data/does_not_exist.csv");
        assertTrue(teams.isEmpty(), "Should return empty list if file is missing");
    }

    // 3. Bad Rows: A malformed row is skipped safely
    @Test
    public void testBadTeamRowIsSkipped() throws IOException {
        File tempFile = File.createTempFile("bad_teams", ".csv");
        tempFile.deleteOnExit();

        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("teamId,members,animalTypes,skills,equipment,status,maxIncidents\n");
            // Good row
            writer.write("T01,Alice,BIRD,climbing,ladder,AVAILABLE,2\n");
            // Bad row (only 2 columns)
            writer.write("T02,Bob\n");
        }

        FileManager fm = new FileManager();
        List<RescueTeam> teams = fm.loadTeams(tempFile.getAbsolutePath());

        assertEquals(1, teams.size(), "Should skip bad row and only load 1 valid team");
        assertEquals("T01", teams.get(0).getTeamId());
    }

    // 4. Round Trip: Save and Load preserves ID and quotes (Commas)
    @Test
    public void testIncidentSaveAndLoadRoundTrip() throws Exception {
        File tempFile = File.createTempFile("test_incidents", ".csv");
        tempFile.deleteOnExit();
        String path = tempFile.getAbsolutePath();

        FileManager fm = new FileManager();

        // Create incident with a COMMA in the location
        RescueIncident original = new RescueIncident(
                new Bird(), "injured", "Main St, Colombo", 1, true, "ladder", "0771234567"
        );
        original.setPriority("CRITICAL");

        // Save it (writes header + row)
        fm.saveIncident(path, original);

        // Load it back
        List<RescueIncident> loaded = fm.loadIncidents(path);

        assertEquals(1, loaded.size());
        RescueIncident result = loaded.get(0);

        // Assert all data survived the round trip
        assertEquals(original.getIncidentId(), result.getIncidentId(), "ID must be the same");
        assertEquals("Main St, Colombo", result.getLocation(), "Comma in location must survive");
        assertEquals("CRITICAL", result.getPriority());
    }

    // 5. Save All: Preserves ASSIGNED status and team ID
    @Test
    public void testSaveAllPreservesAssignment() throws Exception {
        File tempFile = File.createTempFile("test_saveall", ".csv");
        tempFile.deleteOnExit();
        String path = tempFile.getAbsolutePath();

        FileManager fm = new FileManager();

        RescueIncident inc = new RescueIncident(
                new Mammal(), "trapped", "Road", 1, true, "", "0771234567"
        );
        // Manually assign it before saving
        inc.assignTeam("T02");

        fm.saveAllIncidents(path, List.of(inc));

        List<RescueIncident> loaded = fm.loadIncidents(path);

        assertEquals(1, loaded.size());
        assertEquals("ASSIGNED", loaded.get(0).getStatus());
        assertEquals("T02", loaded.get(0).getAssignedTeamId());
    }

    // 6. Save Failure: Throws InvalidFileException
    @Test
    public void testSaveToInvalidFolderThrowsException() {
        FileManager fm = new FileManager();
        RescueIncident inc = new RescueIncident(
                new Bird(), "injured", "Roof", 1, true, "", "0771234567"
        );

        // Try to save to a folder that doesn't exist
        String badPath = "data_folder_does_not_exist/incidents.csv";

        assertThrows(InvalidFileException.class, () -> {
            fm.saveIncident(badPath, inc);
        }, "Saving to an invalid path should throw InvalidFileException");
    }

    // 7. Report Generation
    @Test
    public void testGenerateReport() throws Exception {
        File tempFile = File.createTempFile("test_report", ".txt");
        tempFile.deleteOnExit();
        String path = tempFile.getAbsolutePath();

        FileManager fm = new FileManager();

        RescueIncident pendingInc = new RescueIncident(new Bird(), "abandoned", "Park", 1, false, "", "0771234567");
        RescueIncident completedInc = new RescueIncident(new Mammal(), "injured", "Road", 1, true, "", "0771234567");
        completedInc.assignTeam("T02");
        completedInc.markCompleted();

        fm.generateReport(path, List.of(pendingInc, completedInc));

        File report = new File(path);
        assertTrue(report.exists(), "Report file should be created");

        // Read the report content
        java.util.Scanner scanner = new java.util.Scanner(report);
        StringBuilder content = new StringBuilder();
        while (scanner.hasNextLine()) {
            content.append(scanner.nextLine()).append("\n");
        }
        scanner.close();

        String reportText = content.toString();
        assertTrue(reportText.contains("PENDING INCIDENTS"));
        assertTrue(reportText.contains("COMPLETED INCIDENTS"));
        assertTrue(reportText.contains("SUMMARY"));
    }
}