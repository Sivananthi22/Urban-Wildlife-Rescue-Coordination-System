package concurrency;

import management.IncidentManager;
import model.RescueIncident;
import model.RescueTeam;
import processing.PriorityCalculator;
import processing.TeamMatcher;
import validation.IncidentRequest;

import java.util.ArrayList;
import java.util.List;

// Starts one thread for each task, then waits (join) until every thread has finished
public class ConcurrentProcessor {

    // Processing multiple incoming rescue reports
    public static List<IncidentReportTask> reportAll(List<IncidentRequest> requests,
                                                     IncidentManager manager)
            throws InterruptedException {
        List<IncidentReportTask> tasks = new ArrayList<>();
        for (IncidentRequest request : requests) {
            tasks.add(new IncidentReportTask(manager, request));
        }
        runAll(tasks);
        return tasks;
    }

    // Calculating incident priorities concurrently
    public static List<PriorityTask> assessAll(List<RescueIncident> incidents,
                                               PriorityCalculator calculator)
            throws InterruptedException {
        List<PriorityTask> tasks = new ArrayList<>();
        for (RescueIncident incident : incidents) {
            tasks.add(new PriorityTask(calculator, incident));
        }
        runAll(tasks);
        return tasks;
    }

    // Searching for suitable rescue teams for multiple pending incidents
    public static List<TeamSearchTask> searchAll(List<RescueIncident> incidents, TeamMatcher matcher,
                                                 List<RescueTeam> teams) throws InterruptedException {
        List<TeamSearchTask> tasks = new ArrayList<>();
        for (RescueIncident incident : incidents) {
            tasks.add(new TeamSearchTask(matcher, incident, teams));
        }
        runAll(tasks);
        return tasks;
    }

    private static void runAll(List<? extends Runnable> tasks) throws InterruptedException {
        List<Thread> threads = new ArrayList<>();
        for (Runnable task : tasks) {
            Thread thread = new Thread(task);
            threads.add(thread);
            thread.start();                 // runs at the same time as the others
        }
        for (Thread thread : threads) {
            thread.join();                  // wait for every thread
        }
    }
}
