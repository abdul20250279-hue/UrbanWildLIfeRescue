package rescue.service;

import rescue.exception.InvalidIncidentException;
import rescue.file.FileManager;
import rescue.model.*;
import rescue.exception.TeamAssignmentException;
import rescue.exception.InvalidFileException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;


public class IncidentManager {
    private static final Logger LOGGER = Logger.getLogger(IncidentManager.class.getName());

    private List<RescueIncident> incidents;
    private List<RescueTeam> teams;
    private PriorityCalculator calculator;
    private TeamMatcher matcher;
    private FileManager fileManager;

    private final String incidentFilePath;

    public IncidentManager() {
        this("data/incidents.csv");
    }

    public IncidentManager(String incidentFilePath) {
        this.incidents = new ArrayList<>();
        this.teams = new ArrayList<>();
        this.calculator = new PriorityCalculator();
        this.matcher = new TeamMatcher();
        this.fileManager = new FileManager();
        this.incidentFilePath = incidentFilePath;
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
        LOGGER.info("Loaded " + teams.size() + " teams and " + incidents.size() + " incidents.");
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
        for (RescueIncident existing : incidents) {
            if (existing.getIncidentId().equals(inc.getIncidentId())) {
                throw new InvalidIncidentException("Duplicate incident ID generated");
            }
        }

        inc.setPriority(calculator.calculate(inc));
        fileManager.saveIncident(this.incidentFilePath, inc); // Save first
        incidents.add(inc);
        LOGGER.info("Incident reported: " + inc.getIncidentId() + " priority " + inc.getPriority());// Then add
        return inc;
    }

    public void assignTeam(RescueIncident incident, RescueTeam team) throws TeamAssignmentException,InvalidFileException{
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
        fileManager.saveAllIncidents(this.incidentFilePath, incidents);

        LOGGER.info("Successfully assigned " + team.getTeamId() + " to " + incident.getIncidentId());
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
    public void generateReport()throws InvalidFileException {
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
                fileManager.saveAllIncidents(this.incidentFilePath, incidents);
                LOGGER.info("Incident " + incidentId + " marked as COMPLETED. Team freed.");
                System.out.println("Incident " + incidentId + " marked as COMPLETED. Team freed.");

                return;
            }
        }
        throw new InvalidIncidentException("Incident not found: " + incidentId);
    }
    public void processPrioritiesConcurrently() throws InvalidFileException {
        ConcurrentProcessor processor = new ConcurrentProcessor();
        processor.processBatch(incidents);
        fileManager.saveAllIncidents(this.incidentFilePath, incidents);
        LOGGER.info("Concurrent priority recalculation finished for " + incidents.size() + " incidents");
    }
}