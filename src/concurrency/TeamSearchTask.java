package concurrency;

import exceptions.InvalidTeamException;
import model.RescueIncident;
import model.RescueTeam;
import processing.TeamMatcher;

import java.util.ArrayList;
import java.util.List;

// One thread searches for the suitable teams of one pending incident
public class TeamSearchTask implements Runnable {
    private TeamMatcher matcher;
    private RescueIncident incident;
    private List<RescueTeam> teams;
    private List<RescueTeam> result = new ArrayList<>();
    private String errorMessage;

    public TeamSearchTask(TeamMatcher matcher, RescueIncident incident, List<RescueTeam> teams) {
        this.matcher = matcher;
        this.incident = incident;
        this.teams = teams;
    }

    @Override
    public void run() {
        try {
            result = matcher.findSuitableTeams(incident, teams);
        } catch (InvalidTeamException e) {
            errorMessage = e.getMessage();
        }
    }

    public RescueIncident getIncident() { return incident; }
    public List<RescueTeam> getResult() { return result; }
    public String getErrorMessage() { return errorMessage; }
}
