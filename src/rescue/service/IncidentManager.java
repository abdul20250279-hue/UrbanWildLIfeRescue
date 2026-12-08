package rescue.service;

import rescue.exception.InvalidIncidentException;
import rescue.file.FileManager;
import rescue.model.*;
import rescue.exception.TeamAssignmentException;
import rescue.exception.InvalidFileException;
import java.util.ArrayList;
import java.util.List;


public class IncidentManager {

    private List<RescueIncident> incidents;
    private List<RescueTeam> teams;
    private PriorityCalculator calculator;
    private TeamMatcher matcher;
    private FileManager fileManager;

    public IncidentManager() {
        this.incidents = new ArrayList<>();
        this.teams = new ArrayList<>();
        this.calculator = new PriorityCalculator();
        this.matcher = new TeamMatcher();
        this.fileManager = new FileManager();
    }

    public void loadData(String teamFilePath,String incidentFilePath) {
        this.teams = fileManager.loadTeams(teamFilePath);
        this.incidents = fileManager.loadIncidents(incidentFilePath);
        // Recalculate team workloads based on loaded incidents!
        for (RescueIncident inc : incidents) {
            if (inc.getStatus().equals(RescueIncident.ASSIGNED) && !inc.getAssignedTeamId().isEmpty()) {
                for (RescueTeam team : teams) {
                    if (team.getTeamId().equals(inc.getAssignedTeamId())) {
                        team.addIncident();
                    }
                }
            }
        }
        System.out.println("Loaded " + teams.size() + " teams and " + incidents.size() + " incidents.");
    }

    public RescueIncident reportIncident(Animal animal, String condition, String location,
                                         int count, boolean danger, String special, String reporter)
            throws InvalidIncidentException, InvalidFileException {
        RescueIncident inc;
        try{
            inc = new RescueIncident(animal, condition, location, count, danger, special, reporter);
        }catch (IllegalArgumentException e) {
            // Convert built-in exception to custom exception
            throw new InvalidIncidentException(e.getMessage());
        }

        inc.setPriority(calculator.calculate(inc));
        fileManager.saveIncident("data/incidents.csv", inc); // Save first
        incidents.add(inc);                                   // Then add
        return inc;
    }

    public void assignTeam(RescueIncident incident, RescueTeam team) throws TeamAssignmentException {
        if (!team.hasCapacity()) {
            throw new TeamAssignmentException("Team " + team.getTeamId() + " is not available.");
        }
        if (!team.hasSkill(incident.getAnimal().requiredSkill())) {
            throw new TeamAssignmentException("Team " + team.getTeamId() + " lacks the required skill.");
        }
        if (!team.hasEquipment(incident.getSpecialRequirement())) {
            throw new TeamAssignmentException("Team " + team.getTeamId() + " lacks the required equipment.");
        }
        if (!incident.getStatus().equals(RescueIncident.PENDING)) {
            throw new TeamAssignmentException("Incident is not pending. It is currently: " + incident.getStatus());
        }

        incident.assignTeam(team.getTeamId());
        team.addIncident();
        // Save the updated list to the file!
        try {
            fileManager.saveAllIncidents("data/incidents.csv", incidents);
        } catch (Exception e) {
            System.out.println("Warning: Could not save assignment to file.");
        }

        System.out.println("Successfully assigned " + team.getTeamId() + " to " + incident.getIncidentId());
    }

    public List<RescueTeam> findTeamsFor(RescueIncident incident) {
        return matcher.findSuitableTeams(incident, teams);
    }

    public List<RescueIncident> getIncidents() {
        return incidents;
    }

    public List<RescueTeam> getTeams() {
        return teams;
    }
    public void generateReport() {
        fileManager.generateReport("data/rescue_report.txt", incidents);
    }
    public void completeIncident(String incidentId) throws InvalidIncidentException, InvalidFileException {
        for (RescueIncident inc : incidents) {
            if (inc.getIncidentId().equals(incidentId)) {
                if (!inc.getStatus().equals(RescueIncident.ASSIGNED)) {
                    throw new InvalidIncidentException("Only ASSIGNED incidents can be completed.");
                }

                // Free up the team!
                for (RescueTeam t : teams) {
                    if (t.getTeamId().equals(inc.getAssignedTeamId())) {
                        t.completeIncident();
                    }
                }

                inc.markCompleted();
                fileManager.saveAllIncidents("data/incidents.csv", incidents);
                System.out.println("Incident " + incidentId + " marked as COMPLETED. Team freed.");
                return;
            }
        }
        throw new InvalidIncidentException("Incident not found: " + incidentId);
    }
    public void processPrioritiesConcurrently() throws InvalidFileException {
        ConcurrentProcessor processor = new ConcurrentProcessor();
        processor.processBatch(incidents);
        fileManager.saveAllIncidents("data/incidents.csv", incidents);
    }
}