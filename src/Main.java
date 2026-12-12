import concurrency.ConcurrentProcessor;
import enums.IncidentStatus;
import exceptions.FileOperationException;
import exceptions.IncidentNotFoundException;
import exceptions.InvalidIncidentDataException;
import exceptions.InvalidStatusChangeException;
import exceptions.InvalidTeamException;
import exceptions.MissingEquipmentException;
import exceptions.RescueSystemException;
import exceptions.TeamUnavailableException;
import filehandling.FileManager;
import management.IncidentManager;
import management.TeamManager;
import model.RescueIncident;
import model.RescueTeam;
import processing.PriorityCalculator;
import processing.TeamMatcher;
import validation.IncidentRequest;
import validation.IncidentValidator;
import validation.TeamRequest;
import validation.TeamValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// Console menu of the Rescue Coordinator
public class Main {
    private static final String TEAM_FILE = "data/teams.csv";
    private static final String INCIDENT_FILE = "data/incidents.csv";
    private static final String REPORT_FILE = "reports/rescue_report.txt";

    private static final Scanner input = new Scanner(System.in);
    private static final IncidentValidator incidentValidator = new IncidentValidator();
    private static final TeamValidator teamValidator = new TeamValidator();
    private static final PriorityCalculator calculator = new PriorityCalculator();
    private static final TeamMatcher matcher = new TeamMatcher();
    private static final IncidentManager incidentManager =
            new IncidentManager(incidentValidator, calculator);
    private static final TeamManager teamManager = new TeamManager(teamValidator);
    private static final FileManager fileManager = new FileManager();

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Urban Wildlife Rescue Coordination System ===");
        loadSystemData();

        boolean running = true;
        while (running) {
            printMenu();
            String choice = ask("Choose an option");
            switch (choice) {
                case "1" -> reportIncident();
                case "2" -> viewIncidents();
                case "3" -> registerTeam();
                case "4" -> searchTeams();
                case "5" -> assignTeam();
                case "6" -> updateStatus();
                case "7" -> generateReport();
                case "8" -> reportSeveralAtOnce();
                case "9" -> recalculatePriorities();
                case "0" -> running = false;
                default -> System.out.println("Please choose a number from the menu.");
            }
        }
        System.out.println("Goodbye.");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("1 Report incident");
        System.out.println("2 View incidents");
        System.out.println("3 Register rescue team");
        System.out.println("4 Search available teams");
        System.out.println("5 Assign rescue team");
        System.out.println("6 Update incident status");
        System.out.println("7 Generate rescue report");
        System.out.println("8 Report several incidents at the same time (demo)");
        System.out.println("9 Recalculate all priorities at the same time");
        System.out.println("0 Exit");
    }

    // ---------- Load System Data ----------

    private static void loadSystemData() {
        int loaded = 0;
        try {
            int teams = fileManager.loadTeams(TEAM_FILE, teamManager);
            System.out.println("Loaded " + teams + " teams");
            loaded += teams;
        } catch (FileOperationException e) {
            System.out.println("[File] " + e.getMessage());
        }
        try {
            int incidents = fileManager.loadIncidents(INCIDENT_FILE, incidentManager, teamManager);
            System.out.println("Loaded " + incidents + " incidents");
            loaded += incidents;
        } catch (FileOperationException e) {
            System.out.println("[File] " + e.getMessage());
        }
        if (loaded == 0) {
            System.out.println("No valid data loaded");
        }
    }

    // ---------- Report Incident ----------


// ---------- Report Incident ----------


    private static void reportIncident() {

        // Store the information entered by the Coordinator
        String[] details = {
                ask("Reporter name"),
                ask("Reporter phone"),
                ask("Reporter email"),
                ask("Reporter type (staff/public)"),
                ask("Animal type (bird/reptile/mammal)"),
                ask("Condition (injured/trapped/displaced/abandoned)"),
                ask("Approximate location"),
                ask("Location risk (low/medium/high)"),
                ask("Number of animals"),
                ask("Immediate danger (yes/no)"),
                ask("Special equipment, separated by ; (or press Enter)")
        };

        // Keep asking only for incorrect information
        while (true) {

            IncidentRequest request = new IncidentRequest(
                    details[0], details[1], details[2], details[3],
                    details[4], details[5], details[6], details[7],
                    details[8], details[9], details[10]
            );

            // Check every field and collect all validation errors
            var errors = incidentValidator.validateFields(request);

            if (!errors.isEmpty()) {

                System.out.println("\nPlease correct the following details:");

                for (var entry : errors.entrySet()) {
                    System.out.println("- " + entry.getValue());
                }

                if (!ask("\nCorrect these fields? (y/n)").equalsIgnoreCase("y")) {
                    System.out.println("Incident report cancelled.");
                    return;
                }

                // Ask only for fields that failed validation
                for (String field : errors.keySet()) {

                    switch (field) {
                        case "reporterName" ->
                                details[0] = ask("Reporter name");

                        case "reporterPhone" ->
                                details[1] = ask("Reporter phone");

                        case "reporterEmail" ->
                                details[2] = ask("Reporter email");

                        case "staffMember" ->
                                details[3] = ask("Reporter type (staff/public)");

                        case "animalType" ->
                                details[4] = ask("Animal type (bird/reptile/mammal)");

                        case "condition" ->
                                details[5] = ask("Condition (injured/trapped/displaced/abandoned)");

                        case "address" ->
                                details[6] = ask("Approximate location");

                        case "riskLevel" ->
                                details[7] = ask("Location risk (low/medium/high)");

                        case "numberOfAnimals" ->
                                details[8] = ask("Number of animals");

                        case "immediateDanger" ->
                                details[9] = ask("Immediate danger (yes/no)");

                        case "requiredEquipment" ->
                                details[10] = ask("Special equipment, separated by ;");

                        case "all" -> {
                            System.out.println("Please enter the incident details again.");
                            return;
                        }
                    }
                }

                // Validate again without asking for the valid fields
                continue;
            }

            try {
                RescueIncident incident = incidentManager.reportIncident(request);

                System.out.println("\nIncident successfully reported.");
                System.out.println("Incident ID: " + incident.getIncidentId());
                System.out.println("Priority: " + incident.getPriorityLevel()
                        + " (" + incident.getPriorityScore() + ")");

                saveIncidentData(incident);
                return;

            } catch (RescueSystemException e) {
                System.out.println("Report could not be created: " + e.getMessage());
                return;
            }
        }
    }



    // ---------- View Incident ----------

    private static void viewIncidents() {
        while (true) {
            List<RescueIncident> incidents = incidentManager.getSortedIncidents();
            if (incidents.isEmpty()) {
                System.out.println("No incidents found");
                return;
            }
            printIncidentList(incidents);
            String id = ask("Enter an incident ID to see its details (or press Enter to go back)");
            if (id.isEmpty()) {
                return;
            }
            try {
                printDetails(incidentManager.findById(id));
                return;
            } catch (IncidentNotFoundException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private static void printIncidentList(List<RescueIncident> incidents) {
        System.out.printf("%-8s %-8s %-9s %-5s %-19s %s%n", "ID", "Animal", "Priority", "Score",
                "Status", "Location");
        for (RescueIncident incident : incidents) {
            System.out.printf("%-8s %-8s %-9s %-5d %-19s %s%n", incident.getIncidentId(),
                    incident.getAnimal().getAnimalType(), incident.getPriorityLevel(),
                    incident.getPriorityScore(), incident.getStatus(),
                    incident.getLocation().getAddress());
        }
    }

    private static void printDetails(RescueIncident incident) {
        System.out.println("Incident " + incident.getIncidentId() + " reported " + incident.getReportTime());
        System.out.println("  Animal: " + incident.getAnimal().getAnimalType() + ", "
                + incident.getAnimal().getCondition() + ", number: " + incident.getNumberOfAnimals());
        System.out.println("  Location: " + incident.getLocation().getAddress() + " (risk "
                + incident.getLocation().getRiskLevel() + ")");
        System.out.println("  Immediate danger: " + incident.isImmediateDanger());
        System.out.println("  Special equipment: " + incident.getRequiredEquipment());
        System.out.println("  Reporter: " + incident.getReporter().getName() + ", "
                + incident.getReporter().getPhone() + ", " + incident.getReporter().getEmail()
                + " (" + incident.getReporter().getRole() + ")");
        System.out.println("  Priority: " + incident.getPriorityLevel() + " ("
                + incident.getPriorityScore() + ")");
        System.out.println("  Status: " + incident.getStatus());
        System.out.println("  Assigned team: " + (incident.getAssignedTeam() == null
                ? "none" : incident.getAssignedTeam().getTeamId()));
    }

    // ---------- Register Rescue Team ----------

    private static void registerTeam() {
        while (true) {
            TeamRequest request = new TeamRequest(
                    ask("Team ID"), ask("Maximum simultaneous incidents"), "AVAILABLE",
                    ask("Animal categories, separated by ; (bird/reptile/mammal)"),
                    ask("Rescue skills, separated by ;"),
                    ask("Equipment as Name:TYPE, separated by ; (or press Enter)"),
                    ask("Members as ID:Name:Phone:Email:Specialty, separated by ;"));
            try {
                RescueTeam team = teamManager.registerTeam(request);
                System.out.println("Team " + team.getTeamId() + " registered.");
                saveTeamData(team);
                return;
            } catch (RescueSystemException e) {
                System.out.println("Team not registered: " + e.getMessage());
                if (!ask("Correct the details and submit again? (y/n)").equalsIgnoreCase("y")) {
                    return;
                }
            }
        }
    }

    // ---------- Search Available Teams ----------

    private static void searchTeams() throws InterruptedException {
        if (ask("Search all pending incidents at the same time? (y/n)").equalsIgnoreCase("y")) {
            searchAllPending();
            return;
        }
        RescueIncident incident = askIncident();
        if (incident == null) {
            return;
        }
        try {
            List<RescueTeam> suitable = matcher.findSuitableTeams(incident, teamManager.getTeams());
            if (suitable.isEmpty()) {
                keepIncidentPending(incident);
            } else {
                printTeams(suitable);
            }
        } catch (InvalidTeamException e) {
            System.out.println("Search stopped: " + e.getMessage());
        }
    }

    // Search All Pending Incidents: one thread for each pending incident
    private static void searchAllPending() throws InterruptedException {
        List<RescueIncident> pending = incidentManager.getPendingIncidents();
        if (pending.isEmpty()) {
            System.out.println("No pending incidents");
            return;
        }
        for (String line : ConcurrentProcessor.searchAll(pending, matcher, teamManager.getTeams())) {
            System.out.println(line);
        }
    }

    // Keep Incident Pending: no team is suitable, so the incident stays in Pending Assignment
    private static void keepIncidentPending(RescueIncident incident) {
        System.out.println("No suitable team available. Incident " + incident.getIncidentId()
                + " is Pending Assignment.");
        saveIncidentData(incident);
    }

    private static void printTeams(List<RescueTeam> teams) {
        for (RescueTeam team : teams) {
            System.out.println("  " + team.getTeamId() + " workload " + team.getCurrentWorkload()
                    + "/" + team.getMaxSimultaneousIncidents() + ", categories "
                    + team.getAnimalCategories() + ", status " + team.getStatus());
        }
    }

    // ---------- Assign Rescue Team ----------

    private static void assignTeam() {
        RescueIncident incident = askIncident();
        if (incident == null) {
            return;
        }
        List<RescueTeam> suitable;
        try {
            suitable = matcher.findSuitableTeams(incident, teamManager.getTeams());   // Search Available Teams
        } catch (InvalidTeamException e) {
            System.out.println("Search stopped: " + e.getMessage());
            return;
        }
        if (suitable.isEmpty()) {
            keepIncidentPending(incident);
            return;
        }
        printTeams(suitable);

        while (true) {
            String teamId = ask("Select a team ID");
            try {
                RescueTeam team = teamManager.findById(teamId);
                incidentManager.assignTeam(incident, team);                            // Validate Team Assignment
                System.out.println("Incident " + incident.getIncidentId() + " assigned to team "
                        + team.getTeamId() + ".");
                saveAssignmentData(incident, team);
                return;
            } catch (TeamUnavailableException | MissingEquipmentException | InvalidTeamException
                     | InvalidStatusChangeException e) {
                // Reject Team Assignment
                System.out.println("Assignment rejected: " + e.getMessage());
                if (!ask("Choose another team? (y/n)").equalsIgnoreCase("y")) {
                    System.out.println("Assignment cancelled.");
                    return;
                }
            } catch (RescueSystemException e) {
                System.out.println("Assignment stopped: " + e.getMessage());
                return;
            }
        }
    }

    // ---------- Update Incident Status ----------

    private static void updateStatus() {
        RescueIncident incident = askIncident();
        if (incident == null) {
            return;
        }
        System.out.println("Current status: " + incident.getStatus());
        while (true) {
            String text = ask("New status (in progress / completed, or press Enter to cancel)");
            if (text.isEmpty()) {
                return;
            }
            try {
                IncidentStatus newStatus = incidentValidator.parseStatus(text);
                incidentManager.updateStatus(incident, newStatus);
                System.out.println("Incident " + incident.getIncidentId() + " is now " + newStatus + ".");
                RescueTeam team = incident.getAssignedTeam();
                if (newStatus == IncidentStatus.COMPLETED && team != null) {
                    System.out.println("Team " + team.getTeamId() + " is released.");    // Release Rescue Team
                }
                if (team != null) {
                    saveAssignmentData(incident, team);
                } else {
                    saveIncidentData(incident);
                }
                return;
            } catch (InvalidStatusChangeException | InvalidIncidentDataException e) {
                System.out.println("Status not changed: " + e.getMessage());
            }
        }
    }

    // ---------- Generate Rescue Report ----------

    private static void generateReport() {
        List<RescueIncident> incidents = incidentManager.getSortedIncidents();
        if (incidents.isEmpty()) {
            System.out.println("No incidents found");
            return;
        }
        String report = fileManager.buildReport(incidents);
        System.out.println(report);
        try {
            fileManager.saveReport(REPORT_FILE, report);
            System.out.println("Report saved to " + REPORT_FILE);
        } catch (FileOperationException e) {
            System.out.println("[File] Report not saved: " + e.getMessage());
        }
    }

    // ---------- Concurrency demos ----------

    // Processing multiple incoming rescue reports at the same time
    private static void reportSeveralAtOnce() throws InterruptedException {
        List<IncidentRequest> requests = new ArrayList<>();
        requests.add(new IncidentRequest("Amal Jayawardena", "0711111111", "amal@mail.com", "public",
                "bird", "injured", "Lake Road Colombo", "medium", "1", "no", ""));
        requests.add(new IncidentRequest("Bimal Rathnayake", "0722222222", "bimal@mail.com", "staff",
                "reptile", "trapped", "Temple Road Kandy", "high", "2", "yes", "CAPTURE_NET"));
        requests.add(new IncidentRequest("Chamari Wijesekara", "0733333333", "chamari@mail.com", "public",
                "mammal", "abandoned", "Station Road Galle", "low", "3", "no", "ANIMAL_CARRIER"));
        requests.add(new IncidentRequest("Dinesh Kumar", "0744444444", "dinesh@mail.com", "public",
                "dog", "injured", "Hill Street Matara", "low", "1", "no", ""));
        requests.add(new IncidentRequest("Eshani Silva", "0755555555", "eshani@mail.com", "public",
                "bird", "trapped", "", "medium", "1", "no", "CLIMBING_EQUIPMENT"));

        for (String line : ConcurrentProcessor.reportAll(requests, incidentManager)) {
            System.out.println(line);
        }
        saveAllIncidentData();
    }

    // Calculating priorities concurrently
    private static void recalculatePriorities() throws InterruptedException {
        List<RescueIncident> incidents = incidentManager.getSortedIncidents();
        int failed = 0;
        for (String problem : ConcurrentProcessor.assessAll(incidents, calculator)) {
            if (problem != null) {
                failed++;
                System.out.println(problem);
            }
        }
        System.out.println((incidents.size() - failed) + " priorities calculated, " + failed + " failed.");
        saveAllIncidentData();
    }

    // ---------- Saving: CSV file and database (each failure is handled on its own) ----------

    private static void saveIncidentData(RescueIncident incident) {
        try {
            fileManager.saveIncidents(
                    INCIDENT_FILE,
                    incidentManager.getSortedIncidents()
            );

            System.out.println("[SUCCESS] Incident saved to " + INCIDENT_FILE);

        } catch (FileOperationException e) {
            System.out.println("[ERROR] Incident could not be saved: " + e.getMessage());
        }
    }

    private static void saveAllIncidentData() {
        try {
            fileManager.saveIncidents(
                    INCIDENT_FILE,
                    incidentManager.getSortedIncidents()
            );

            System.out.println("[SUCCESS] All incidents saved.");

        } catch (FileOperationException e) {
            System.out.println("[ERROR] Incidents could not be saved: " + e.getMessage());
        }
    }

    // Save all registered teams to the CSV file
    private static void saveTeamData(RescueTeam team) {
        try {
            fileManager.saveTeams(
                    TEAM_FILE,
                    teamManager.getTeams()
            );

            System.out.println("[SUCCESS] Team " + team.getTeamId() + " saved.");

        } catch (FileOperationException e) {
            System.out.println("[ERROR] Team could not be saved: " + e.getMessage());
        }
    }

    // The incident and the team change together, so the database saves both in one transaction
// Save the updated incident and team information to CSV files
    private static void saveAssignmentData(RescueIncident incident, RescueTeam team) {
        try {
            fileManager.saveIncidents(
                    INCIDENT_FILE,
                    incidentManager.getSortedIncidents()
            );

            fileManager.saveTeams(
                    TEAM_FILE,
                    teamManager.getTeams()
            );

            System.out.println("[SUCCESS] Incident and team information saved.");

        } catch (FileOperationException e) {
            System.out.println("[ERROR] Assignment could not be saved: " + e.getMessage());
        }
    }

    // ---------- Input ----------

    private static String ask(String prompt) {
        System.out.print(prompt + ": ");
        if (!input.hasNextLine()) {
            System.out.println();
            System.out.println("No more input. Goodbye.");
            System.exit(0);
        }
        return input.nextLine().trim();
    }

    // Asks for an incident ID until one is found; an empty answer goes back
    private static RescueIncident askIncident() {
        while (true) {
            String id = ask("Incident ID (or press Enter to go back)");
            if (id.isEmpty()) {
                return null;
            }
            try {
                return incidentManager.findById(id);
            } catch (IncidentNotFoundException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}
