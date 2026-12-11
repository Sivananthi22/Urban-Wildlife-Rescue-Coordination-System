package processing;

import exceptions.InvalidTeamException;
import model.RescueIncident;
import model.RescueTeam;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Search Available Teams: finds the teams that are suitable for an incident.
// It only reads data, so many threads can search at the same time.
// The result is a snapshot: a team may be taken before the coordinator assigns it,
// so RescueIncident.assignTeam() checks the team again.
public class TeamMatcher {

    public List<RescueTeam> findSuitableTeams(RescueIncident incident, List<RescueTeam> teams)
            throws InvalidTeamException {
        if (teams == null) {
            throw new InvalidTeamException("Team data is missing");
        }
        List<RescueTeam> suitable = new ArrayList<>();
        // The workload is read once, so the sort order cannot change while sorting
        Map<RescueTeam, Integer> workloads = new HashMap<>();
        for (RescueTeam team : teams) {
            if (team == null) {
                throw new InvalidTeamException("Team data is invalid");
            }
            if (isSuitable(team, incident)) {
                suitable.add(team);
                workloads.put(team, team.getCurrentWorkload());
            }
        }
        // Lowest workload first, then by team ID
        suitable.sort(Comparator.comparingInt((RescueTeam t) -> workloads.get(t))
                .thenComparing(RescueTeam::getTeamId));
        return suitable;
    }

    // The best team is the first one in the list, or null when there is none
    public RescueTeam findBestTeam(RescueIncident incident, List<RescueTeam> teams)
            throws InvalidTeamException {
        List<RescueTeam> suitable = findSuitableTeams(incident, teams);
        return suitable.isEmpty() ? null : suitable.get(0);
    }

    // Animal type and skills (canHandle), equipment and availability must all fit
    private boolean isSuitable(RescueTeam team, RescueIncident incident) {
        return team.canHandle(incident.getAnimal())
                && team.hasEquipment(incident.getRequiredEquipment())
                && team.isAvailable();
    }
}
