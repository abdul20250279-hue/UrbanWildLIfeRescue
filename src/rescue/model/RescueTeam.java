package rescue.model;

import java.util.ArrayList;
import java.util.List;

public class RescueTeam {

    public static final String AVAILABLE   = "AVAILABLE";
    public static final String ASSIGNED    = "ASSIGNED";
    public static final String UNAVAILABLE = "UNAVAILABLE";

    private final String teamId;
    private final List<String> members;
    private final List<String> animalTypes;
    private final List<String> skills;
    private final List<String> equipment;
    private String status;
    private final int maxIncidents;
    private int currentLoad;

    public RescueTeam(String teamId, List<String> members,
                      List<String> animalTypes, List<String> skills,
                      List<String> equipment, String status, int maxIncidents) {

        if (teamId == null || teamId.isBlank()) {
            throw new IllegalArgumentException("Team ID cannot be empty");
        }
        if (maxIncidents < 1) {
            throw new IllegalArgumentException("Max incidents must be at least 1");
        }
        if (members == null || animalTypes == null || skills == null || equipment == null) {
            throw new IllegalArgumentException("Team lists cannot be null");
        }

        // NEW: Status validation
        if (status == null) throw new IllegalArgumentException("Status cannot be null");
        String upperStatus = status.toUpperCase();
        if (!upperStatus.equals(AVAILABLE) && !upperStatus.equals(ASSIGNED) && !upperStatus.equals(UNAVAILABLE)) {
            throw new IllegalArgumentException("Invalid team status: " + status);
        }

        this.teamId       = teamId;
        this.members      = new ArrayList<>(members);
        this.animalTypes  = new ArrayList<>(animalTypes);
        this.skills       = new ArrayList<>(skills);
        this.equipment    = new ArrayList<>(equipment);
        this.status       = status.toUpperCase();
        this.maxIncidents = maxIncidents;
        this.currentLoad  = 0;
    }

    public String getTeamId()            { return teamId; }
    public List<String> getMembers()     { return members; }
    public List<String> getAnimalTypes() { return animalTypes; }
    public List<String> getSkills()      { return skills; }
    public List<String> getEquipment()   { return equipment; }
    public String getStatus()            { return status; }
    public int getCurrentLoad()          { return currentLoad; }
    public int getMaxIncidents()         { return maxIncidents; }

    // Checks if the team is available and hasn't reached its limit
    public boolean hasCapacity() {
        return status.equals(AVAILABLE) && currentLoad < maxIncidents;
    }

    public boolean handlesAnimal(String animalType) {
        return animalTypes.contains(animalType.toUpperCase());
    }

    public boolean hasSkill(String skill) {
        return skills.contains(skill.toLowerCase());
    }

    public boolean hasEquipment(String equipmentName) {
        if (equipmentName == null || equipmentName.isBlank()) return true;
        return equipment.contains(equipmentName.toLowerCase());
    }

    public void addIncident() {
        currentLoad++;
        if (currentLoad >= maxIncidents) {
            status = ASSIGNED;
        }
    }
    public void completeIncident() {
        if (currentLoad > 0) currentLoad--;
        if (status.equals(ASSIGNED) && currentLoad < maxIncidents) status = AVAILABLE;
    }

    @Override
    public String toString() {
        return teamId + " (" + status + ", " + currentLoad + "/" + maxIncidents + ")";
    }
}