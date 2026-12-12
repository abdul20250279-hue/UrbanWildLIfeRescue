import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import rescue.model.*;
import rescue.service.TeamMatcher;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Brief section 4: match teams on animal type, skills, equipment and availability. */
public class TeamMatcherTest {

    private final TeamMatcher matcher = new TeamMatcher();

    private RescueTeam team(String id, String animals, String skills, String equipment,
                            String status, int max) {
        return new RescueTeam(id, Arrays.asList("Member"),
                Arrays.asList(animals.split(";")), Arrays.asList(skills.split(";")),
                Arrays.asList(equipment.split(";")), status, max);
    }

    private RescueIncident birdIncident(String special) {
        return new RescueIncident(new Bird(), "injured", "Roof", 1, true, special, "0771234567");
    }

    @Test
    public void testMatchingLogic() {
        List<RescueTeam> teams = new ArrayList<>();
        teams.add(team("T01", "BIRD", "climbing", "ladder", "AVAILABLE", 2));
        teams.add(team("T02", "BIRD", "climbing", "net", "AVAILABLE", 2));

        List<RescueTeam> matched = matcher.findSuitableTeams(birdIncident("ladder"), teams);

        assertEquals(1, matched.size());
        assertEquals("T01", matched.get(0).getTeamId());
    }

    @Test
    public void testExcludesUnavailableTeam() {
        List<RescueTeam> teams = Arrays.asList(team("T03", "BIRD", "climbing", "ladder", "UNAVAILABLE", 2));
        assertTrue(matcher.findSuitableTeams(birdIncident(""), teams).isEmpty());
    }

    @Test
    public void testExcludesTeamAtFullCapacity() {
        RescueTeam full = team("T02", "BIRD", "climbing", "ladder", "AVAILABLE", 1);
        full.addIncident();
        assertTrue(matcher.findSuitableTeams(birdIncident(""), Arrays.asList(full)).isEmpty());
    }

    @Test
    public void testExcludesTeamThatDoesNotHandleAnimalType() {
        List<RescueTeam> teams = Arrays.asList(team("T04", "REPTILE", "climbing", "ladder", "AVAILABLE", 2));
        assertTrue(matcher.findSuitableTeams(birdIncident(""), teams).isEmpty());
    }

    @Test
    public void testExcludesTeamWithoutRequiredSkill() {
        // birds need "climbing"
        List<RescueTeam> teams = Arrays.asList(team("T05", "BIRD", "handling", "ladder", "AVAILABLE", 2));
        assertTrue(matcher.findSuitableTeams(birdIncident(""), teams).isEmpty());
    }

    @Test
    public void testMammalAndReptileNeedHandlingSkill() {
        RescueIncident mammal = new RescueIncident(new Mammal(), "injured", "Garden", 1, false, "", "0771234567");
        RescueIncident reptile = new RescueIncident(new Reptile(), "injured", "Garden", 1, false, "", "0771234567");
        List<RescueTeam> teams = Arrays.asList(
                team("NOSKILL", "MAMMAL;REPTILE", "climbing", "net", "AVAILABLE", 2),
                team("SKILLED", "MAMMAL;REPTILE", "handling", "net", "AVAILABLE", 2));

        assertEquals(1, matcher.findSuitableTeams(mammal, teams).size());
        assertEquals("SKILLED", matcher.findSuitableTeams(mammal, teams).get(0).getTeamId());
        assertEquals("SKILLED", matcher.findSuitableTeams(reptile, teams).get(0).getTeamId());
    }

    @Test
    public void testEmptySpecialRequirementDoesNotFilterOnEquipment() {
        List<RescueTeam> teams = Arrays.asList(team("T08", "BIRD", "climbing", "net", "AVAILABLE", 2));
        assertEquals(1, matcher.findSuitableTeams(birdIncident(""), teams).size());
    }

    @Test
    public void testLeastBusyTeamIsListedFirst() {
        RescueTeam busy = team("BUSY", "BIRD", "climbing", "ladder", "AVAILABLE", 3);
        busy.addIncident();
        RescueTeam free = team("FREE", "BIRD", "climbing", "ladder", "AVAILABLE", 3);

        List<RescueTeam> matched = matcher.findSuitableTeams(birdIncident(""), Arrays.asList(busy, free));
        assertEquals(2, matched.size());
        assertEquals("FREE", matched.get(0).getTeamId());
        assertEquals("BUSY", matched.get(1).getTeamId());
    }

    @Test
    public void testNoTeamsGivesEmptyListSoIncidentStaysPending() {
        assertTrue(matcher.findSuitableTeams(birdIncident(""), new ArrayList<>()).isEmpty());
    }

    @Test
    public void testDoesNotModifyTheOriginalTeamList() {
        List<RescueTeam> all = new ArrayList<>();
        all.add(team("T01", "BIRD", "climbing", "ladder", "AVAILABLE", 2));
        all.add(team("T02", "REPTILE", "handling", "tongs", "AVAILABLE", 2));
        matcher.findSuitableTeams(birdIncident(""), all);
        assertEquals(2, all.size());
    }
}
