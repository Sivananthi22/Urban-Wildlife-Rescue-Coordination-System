package concurrency;

import exceptions.InvalidPriorityException;
import exceptions.InvalidTeamException;
import exceptions.RescueSystemException;
import management.IncidentManager;
import model.RescueIncident;
import model.RescueTeam;
import processing.PriorityCalculator;
import processing.TeamMatcher;
import validation.IncidentRequest;

import java.util.ArrayList;
import java.util.List;

// Concurrency: starts one thread for each job, then waits (join) until every thread has finished.
// Every thread writes only to its own place in the results array, so the threads never clash.
public class ConcurrentProcessor {

    // Processing multiple incoming rescue reports at the same time
    public static String[] reportAll(List<IncidentRequest> requests, IncidentManager manager)
            throws InterruptedException {
        String[] results = new String[requests.size()];
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < requests.size(); i++) {
            final int position = i;
            Thread t = new Thread(() -> {
                try {
                    RescueIncident incident = manager.reportIncident(requests.get(position));
                    results[position] = "Accepted " + incident.getIncidentId() + " "
                            + incident.getPriorityLevel();
                } catch (RescueSystemException e) {
                    results[position] = "Rejected: " + e.getMessage();
                }
            });
            threads.add(t);
            t.start();                      // runs at the same time as the others
        }
        waitFor(threads);
        return results;
    }

    // Calculating incident priorities concurrently
    public static String[] assessAll(List<RescueIncident> incidents, PriorityCalculator calculator)
            throws InterruptedException {
        String[] results = new String[incidents.size()];
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < incidents.size(); i++) {
            final int position = i;
            Thread t = new Thread(() -> {
                try {
                    calculator.assess(incidents.get(position));
                    results[position] = null;                       // no problem
                } catch (InvalidPriorityException e) {
                    results[position] = incidents.get(position).getIncidentId() + ": " + e.getMessage();
                }
            });
            threads.add(t);
            t.start();
        }
        waitFor(threads);
        return results;
    }

    // Searching for suitable rescue teams for multiple pending incidents
    public static String[] searchAll(List<RescueIncident> incidents, TeamMatcher matcher,
                                     List<RescueTeam> teams) throws InterruptedException {
        String[] results = new String[incidents.size()];
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < incidents.size(); i++) {
            final int position = i;
            Thread t = new Thread(() -> {
                RescueIncident incident = incidents.get(position);
                String start = incident.getIncidentId() + " (" + incident.getPriorityLevel() + "): ";
                try {
                    List<RescueTeam> suitable = matcher.findSuitableTeams(incident, teams);
                    if (suitable.isEmpty()) {
                        results[position] = start + "No suitable team available";
                    } else {
                        StringBuilder ids = new StringBuilder();
                        for (RescueTeam team : suitable) {
                            ids.append(team.getTeamId()).append(' ');
                        }
                        results[position] = start + ids;
                    }
                } catch (InvalidTeamException e) {
                    results[position] = start + "Search failed: " + e.getMessage();
                }
            });
            threads.add(t);
            t.start();
        }
        waitFor(threads);
        return results;
    }

    private static void waitFor(List<Thread> threads) throws InterruptedException {
        for (Thread t : threads) {
            t.join();                       // wait for every thread
        }
    }
}
