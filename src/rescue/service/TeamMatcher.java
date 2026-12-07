package rescue.service;

import rescue.model.RescueIncident;
import rescue.model.RescueTeam;
import java.util.ArrayList;
import java.util.List;

public class TeamMatcher {
    public List<RescueTeam> findSuitableTeams(RescueIncident incident, List<RescueTeam> allTeams) {
        List<RescueTeam> suitable = new ArrayList<>();
        for (RescueTeam team : allTeams) {
            if (!team.hasCapacity()) continue;
            if (!team.handlesAnimal(incident.getAnimal().getType())) continue;
            if (!team.hasSkill(incident.getAnimal().requiredSkill())) continue;
            if (!team.hasEquipment(incident.getSpecialRequirement())) continue;
            suitable.add(team);
        }
        suitable.sort((a, b) -> a.getCurrentLoad() - b.getCurrentLoad());
        return suitable;
    }
}