package rescue.model;

import java.util.UUID;

public class RescueIncident {

    public static final String INJURED = "injured";
    public static final String TRAPPED = "trapped";
    public static final String DISPLACED = "displaced";
    public static final String ABANDONED = "abandoned";

    public static final String PENDING = "PENDING";
    public static final String ASSIGNED = "ASSIGNED";
    public static final String COMPLETED = "COMPLETED";
    public static final String CRITICAL = "CRITICAL";
    public static final String HIGH = "HIGH";
    public static final String MEDIUM = "MEDIUM";
    public static final String LOW = "LOW";

    private final String incidentId;
    private final Animal animal;
    private final String condition;
    private final String location;
    private final int numberOfAnimals;
    private final boolean immediateDanger;
    private final String specialRequirement;
    private final String reporterContact;

    private String priority;
    private String status;
    private String assignedTeamId;

    public RescueIncident(Animal animal, String condition, String location,
                          int numberOfAnimals, boolean immediateDanger,
                          String specialRequirement, String reporterContact) {
        this("INC-" + UUID.randomUUID().toString().substring(0, 6),
                animal, condition, location, numberOfAnimals, immediateDanger, specialRequirement, reporterContact);
    }

    public RescueIncident(String incidentId, Animal animal, String condition, String location,
                          int numberOfAnimals, boolean immediateDanger,
                          String specialRequirement, String reporterContact) {

        if (animal == null) {
            throw new IllegalArgumentException("Animal cannot be null");
        }
        if (condition == null || condition.isBlank()) {
            throw new IllegalArgumentException("Condition cannot be empty");
        }
        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Location is required");
        }
        if (numberOfAnimals < 1) {
            throw new IllegalArgumentException("Number of animals must be at least 1");
        }
        //  VALIDATION: Check if condition is valid
        String lowerCondition = condition.toLowerCase();
        if (!lowerCondition.equals(INJURED) && !lowerCondition.equals(TRAPPED) &&
                !lowerCondition.equals(DISPLACED) && !lowerCondition.equals(ABANDONED)) {
            throw new IllegalArgumentException("Invalid condition. Must be injured, trapped, displaced, or abandoned.");
        }

        //  VALIDATION: Check reporter contact
        if (reporterContact == null || !reporterContact.matches("[0-9+\\-]{5,}")) {
            throw new IllegalArgumentException("Reporter contact is required and must be at least 5 characters.");
        }

        this.incidentId = incidentId;

        this.animal = animal;
        this.condition = condition.toLowerCase();
        this.location = location;
        this.numberOfAnimals = numberOfAnimals;
        this.immediateDanger = immediateDanger;
        this.specialRequirement = (specialRequirement == null) ? "" : specialRequirement;
        this.reporterContact = reporterContact;

        this.priority = "LOW";
        this.status = PENDING;
        this.assignedTeamId = "";
    }

    public String getIncidentId() {
        return incidentId;
    }

    public Animal getAnimal() {
        return animal;
    }

    public String getCondition() {
        return condition;
    }

    public String getLocation() {
        return location;
    }

    public int getNumberOfAnimals() {
        return numberOfAnimals;
    }

    public boolean isImmediateDanger() {
        return immediateDanger;
    }

    public String getSpecialRequirement() {
        return specialRequirement;
    }

    public String getReporterContact() {
        return reporterContact;
    }

    public String getPriority() {
        return priority;
    }

    public String getStatus() {
        return status;
    }

    public String getAssignedTeamId() {
        return assignedTeamId;
    }

    public void setPriority(String priority) {
        if (!CRITICAL.equals(priority) && !HIGH.equals(priority) &&
                !MEDIUM.equals(priority) && !LOW.equals(priority)) {
            throw new IllegalArgumentException("Invalid priority value: " + priority);
        }
        this.priority = priority;
    }

    public void assignTeam(String teamId) {
        if (teamId == null || teamId.isBlank()) {
            throw new IllegalArgumentException("Team ID cannot be empty");
        }
        this.assignedTeamId = teamId;
        this.status = ASSIGNED;
    }

    public void markCompleted() {
        this.status = COMPLETED;
    }

    @Override
    public String toString() {
        return incidentId + " | " + animal.getType() + " | " + condition
                + " | " + priority + " | " + status
                + (assignedTeamId.isEmpty() ? "" : " | " + assignedTeamId);
    }
}