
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

import enums.AnimalType;
import enums.RescueSkill;
import enums.EquipmentType;

import java.util.LinkedHashSet;
import java.util.Set;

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


    private static void reportIncident() {

        System.out.println("\n=================================================");
        System.out.println("              REPORT A NEW INCIDENT");
        System.out.println("=================================================");

        // Collect the initial details. Numbered menus guide the Coordinator.
        String[] details = {
                ask("Reporter full name"),
                askPhone(),
                ask("Reporter email (example: name@example.com)"),
                askReporterType(),
                askAnimalType(),
                askAnimalCondition(),
                ask("Approximate location (include area/town and useful landmarks)"),
                askRiskLevel(),
                ask("Number of animals affected (enter a whole number)"),
                askImmediateDanger(),
                askEquipment()
        };

        // Validate the details and request corrections only for invalid fields.
        while (true) {

            IncidentRequest request = new IncidentRequest(
                    details[0], details[1], details[2], details[3],
                    details[4], details[5], details[6], details[7],
                    details[8], details[9], details[10]
            );

            var errors = incidentValidator.validateFields(request);

            if (!errors.isEmpty()) {
                System.out.println("\n[VALIDATION] Please check these details:");

                for (var entry : errors.entrySet()) {
                    System.out.println("- " + entry.getValue());
                }

                if (!ask("Would you like to correct these fields? (y/n)")
                        .equalsIgnoreCase("y")) {
                    System.out.println("Incident report cancelled. No incident was created.");
                    return;
                }

                // Re-prompt only the fields that failed validation.
                for (String field : errors.keySet()) {
                    switch (field) {
                        case "reporterName" ->
                                details[0] = ask("Reporter full name");

                        case "reporterPhone" ->
                                details[1] = askPhone();

                        case "reporterEmail" ->
                                details[2] = ask("Reporter email (example: name@example.com)");

                        case "staffMember" ->
                                details[3] = askReporterType();

                        case "animalType" ->
                                details[4] = askAnimalType();

                        case "condition" ->
                                details[5] = askAnimalCondition();

                        case "address" ->
                                details[6] = ask("Approximate location (include area/town and useful landmarks)");

                        case "riskLevel" ->
                                details[7] = askRiskLevel();

                        case "numberOfAnimals" ->
                                details[8] = ask("Number of animals affected (enter a whole number)");

                        case "immediateDanger" ->
                                details[9] = askImmediateDanger();

                        case "requiredEquipment" ->
                                details[10] = askEquipment();

                        case "all" -> {
                            System.out.println("[ERROR] The incident request is missing.");
                            return;
                        }
                    }
                }

                // Revalidate all fields while retaining previously valid answers.
                continue;
            }

            // Show a summary so the Coordinator can verify the information.
            displayIncidentSummary(details);

            String confirmation = ask("\nSubmit this incident? (y/n)");
            if (!confirmation.equalsIgnoreCase("y")) {
                System.out.println("Incident report cancelled. No incident was created.");
                return;
            }

            try {
                RescueIncident incident = incidentManager.reportIncident(request);

                System.out.println("\n[SUCCESS] Incident successfully reported.");
                System.out.println("Incident ID : " + incident.getIncidentId());
                System.out.println("Priority    : " + incident.getPriorityLevel()
                        + " (" + incident.getPriorityScore() + ")");

                // Save the newly created incident to the CSV file.
                saveIncidentData(incident);
                return;

            } catch (RescueSystemException e) {
                System.out.println("[ERROR] Report could not be created: " + e.getMessage());
                return;
            }
        }
    }

    // Displays a readable summary before the incident is submitted.
    private static void displayIncidentSummary(String[] details) {
        System.out.println("\n=================================================");
        System.out.println("              INCIDENT SUMMARY");
        System.out.println("=================================================");
        System.out.println("Reporter name       : " + details[0]);
        System.out.println("Phone number        : " + details[1]);
        System.out.println("Email               : " + details[2]);
        System.out.println("Reporter type       : " + details[3]);
        System.out.println("Animal type         : " + details[4]);
        System.out.println("Animal condition    : " + details[5]);
        System.out.println("Location            : " + details[6]);
        System.out.println("Location risk       : " + details[7]);
        System.out.println("Number of animals   : " + details[8]);
        System.out.println("Immediate danger    : " + details[9]);
        System.out.println("Required equipment  : "
                + (details[10].isBlank() ? "None" : details[10]));
        System.out.println("=================================================");
    }

    // Requests a local Sri Lankan number or an international number with country code.
    private static String askPhone() {
        System.out.println("\nPhone number guidance:");
        System.out.println("  Sri Lankan number : 0775879309");
        System.out.println("  International     : +94775879309");
        System.out.println("  Other country     : include + and country code");
        return ask("Reporter phone");
    }

    // Displays the supported animal categories.
    private static String askAnimalType() {
        System.out.println("\nSelect animal type:");
        System.out.println("1. Bird");
        System.out.println("2. Reptile");
        System.out.println("3. Mammal");
        return askMenuChoice("Animal type", new String[]{
                "bird", "reptile", "mammal"
        });
    }

    // Displays the supported animal conditions with short explanations.
    private static String askAnimalCondition() {
        System.out.println("\nSelect animal condition:");
        System.out.println("1. Injured    - The animal has a physical injury.");
        System.out.println("2. Trapped    - The animal cannot escape from its location.");
        System.out.println("3. Displaced  - The animal is away from its natural habitat.");
        System.out.println("4. Abandoned  - The animal appears to have been left without care.");
        return askMenuChoice("Animal condition", new String[]{
                "injured", "trapped", "displaced", "abandoned"
        });
    }

    // Displays the reporter categories.
    private static String askReporterType() {
        System.out.println("\nSelect reporter type:");
        System.out.println("1. Staff member");
        System.out.println("2. Member of the public");
        return askMenuChoice("Reporter type", new String[]{
                "staff", "public"
        });
    }

    // Displays the location risk levels.
    private static String askRiskLevel() {
        System.out.println("\nSelect location risk:");
        System.out.println("1. Low     - No obvious immediate environmental threat.");
        System.out.println("2. Medium  - Some potential danger is present.");
        System.out.println("3. High    - Serious or immediate environmental danger is present.");
        return askMenuChoice("Location risk", new String[]{
                "low", "medium", "high"
        });
    }

    // Displays the immediate-danger choices.
    private static String askImmediateDanger() {
        System.out.println("\nIs the animal in immediate danger?");
        System.out.println("1. Yes");
        System.out.println("2. No");
        return askMenuChoice("Immediate danger", new String[]{
                "yes", "no"
        });
    }

    // Lets the Coordinator select zero or more equipment items by number.
    private static String askEquipment() {
        System.out.println("\nAvailable special equipment:");
        System.out.println("1. Climbing equipment");
        System.out.println("2. Animal carrier");
        System.out.println("3. Capture net");
        System.out.println("4. First aid kit");
        System.out.println("Enter one or more numbers separated by commas (example: 1,3).");
        System.out.println("Press Enter if no special equipment is required.");

        while (true) {
            String choice = ask("Required equipment");

            if (choice.isBlank()) {
                return "";
            }

            String[] selections = choice.split(",");
            StringBuilder result = new StringBuilder();
            boolean valid = true;
            boolean[] alreadySelected = new boolean[5];

            for (String selection : selections) {
                try {
                    int number = Integer.parseInt(selection.trim());

                    if (number < 1 || number > 4 || alreadySelected[number]) {
                        valid = false;
                        break;
                    }

                    alreadySelected[number] = true;

                    String equipment = switch (number) {
                        case 1 -> "CLIMBING_EQUIPMENT";
                        case 2 -> "ANIMAL_CARRIER";
                        case 3 -> "CAPTURE_NET";
                        case 4 -> "FIRST_AID_KIT";
                        default -> throw new IllegalStateException("Unexpected equipment choice");
                    };

                    if (result.length() > 0) {
                        result.append(";");
                    }
                    result.append(equipment);

                } catch (NumberFormatException e) {
                    valid = false;
                    break;
                }
            }

            if (valid) {
                return result.toString();
            }

            System.out.println("[ERROR] Invalid selection or duplicate item. "
                    + "Choose numbers 1-4, separated by commas.");
        }
    }

    // Reusable numbered-menu method. Returns the selected text value.
    private static String askMenuChoice(String prompt, String[] options) {
        while (true) {
            String choice = ask(prompt + " (1-" + options.length + ")");

            try {
                int selected = Integer.parseInt(choice);

                if (selected >= 1 && selected <= options.length) {
                    return options[selected - 1];
                }
            } catch (NumberFormatException ignored) {
                // Show the error below and ask again.
            }

            System.out.println("[ERROR] Please enter a number from 1 to "
                    + options.length + ".");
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

    // Displays enum options and converts numbered selections into enum values
    private static <E extends Enum<E>> String askEnumSelections(
            String title, Class<E> enumClass, boolean required) {

        E[] options = enumClass.getEnumConstants();

        while (true) {

            System.out.println("\n" + title);

            for (int i = 0; i < options.length; i++) {
                String displayName = options[i].name().replace("_", " ");
                System.out.println((i + 1) + ". " + displayName);
            }

            System.out.print("Enter selections separated by commas: ");

            String selectionInput = input.nextLine().trim();

            if (selectionInput.isEmpty()) {

                if (!required) {
                    return "";
                }

                System.out.println("[ERROR] Please select at least one option.");
                continue;
            }

            try {

                String[] selections = selectionInput.split(",");
                Set<E> selectedOptions = new LinkedHashSet<>();

                for (String selection : selections) {

                    int choice = Integer.parseInt(selection.trim());

                    if (choice < 1 || choice > options.length) {
                        throw new IllegalArgumentException();
                    }

                    selectedOptions.add(options[choice - 1]);
                }

                StringBuilder result = new StringBuilder();

                for (E option : selectedOptions) {

                    if (result.length() > 0) {
                        result.append(";");
                    }

                    result.append(option.name());
                }

                return result.toString();

            } catch (IllegalArgumentException e) {
                System.out.println(
                        "[ERROR] Invalid selection. Please enter the displayed option numbers.");
            }
        }
    }
    private static void registerTeam() {

        System.out.println("\n=== Register Rescue Team ===");
        System.out.println("Please enter the team information.");

        // Validate the team ID before collecting the remaining details.
        String teamId;
        while (true) {
            teamId = ask("Team ID (e.g. TM001)");
            if (teamId.isBlank()) {
                System.out.println("[ERROR] Team ID is required.");
            } else if (teamManager.exists(teamId)) {
                System.out.println("[ERROR] This team ID is already registered.");
            } else {
                break;
            }
        }

        // Validate the maximum workload immediately.
        String maxIncidents;
        while (true) {
            maxIncidents = ask("Maximum simultaneous incidents (e.g. 3)");
            try {
                if (Integer.parseInt(maxIncidents) <= 0) {
                    System.out.println("[ERROR] Enter a number greater than zero.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("[ERROR] Please enter a valid whole number.");
            }
        }

        String animalCategories = askEnumSelections(
                "Select the animal categories this team can handle:",
                AnimalType.class, true);

        String skills = askEnumSelections(
                "Select the rescue skills available:",
                RescueSkill.class, false);

        String equipment = askEquipmentDetails();
        String members = askTeamMembers();

        TeamRequest request = new TeamRequest(
                teamId, maxIncidents, "AVAILABLE",
                animalCategories, skills, equipment, members);

        try {
            RescueTeam team = teamManager.registerTeam(request);

            System.out.println("\n[SUCCESS] Rescue team registered successfully.");
            System.out.println("Team ID: " + team.getTeamId());
            System.out.println("Status: " + team.getStatus());
            System.out.println("Maximum simultaneous incidents: "
                    + team.getMaxSimultaneousIncidents());

            saveTeamData(team);

        } catch (RescueSystemException e) {
            // This catches remaining business-rule errors, such as an ID already
            // registered in another team. The user is not asked to re-enter everything.
            System.out.println("\n[VALIDATION ERROR] Team was not registered: " + e.getMessage());
        }
    }

    // Collects rescue team member details individually
    private static String askTeamMembers() {

        System.out.println("\n=== Team Member Registration ===");

        int memberCount = 0;
        while (memberCount <= 0) {
            String count = ask("How many members are in this team?");
            try {
                memberCount = Integer.parseInt(count);
                if (memberCount <= 0) {
                    System.out.println("[ERROR] Please enter at least one member.");
                }
            } catch (NumberFormatException e) {
                System.out.println("[ERROR] Please enter a valid whole number.");
            }
        }

        StringBuilder members = new StringBuilder();
        Set<String> usedMemberIds = new LinkedHashSet<>();

        for (int i = 1; i <= memberCount; i++) {
            System.out.println("\n--- Member " + i + " ---");

            String memberId;
            while (true) {
                memberId = ask("Member ID (e.g. M001)").toUpperCase();
                // Accept M01-M99 for existing CSV records and M001-M999 for new records.
                if (!memberId.matches("M\\d{2,3}")) {
                    System.out.println("[ERROR] Use M followed by two or three digits (e.g. M001).");
                } else if (!usedMemberIds.add(memberId)) {
                    System.out.println("[ERROR] This member ID has already been entered for this team.");
                } else {
                    break;
                }
            }

            String name;
            while (true) {
                name = ask("Full name");
                if (name.matches("[\\p{L}][\\p{L} .'-]*")) break;
                System.out.println("[ERROR] Enter a valid name using letters and normal name punctuation.");
            }

            String phone;
            while (true) {
                phone = ask("Phone number");
                if (phone.matches("(0\\d{9}|\\+\\d{8,15})")) break;
                System.out.println("[ERROR] Use a valid local number (0771234567) or international number (+94771234567).");
            }

            String email;
            while (true) {
                email = ask("Email address");
                if (email.matches("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")) break;
                System.out.println("[ERROR] Please enter a valid email address.");
            }

            String specialty;
            while (true) {
                specialty = ask("Specialty");
                if (!specialty.isBlank() && !specialty.contains(":") && !specialty.contains(";")) break;
                System.out.println("[ERROR] Specialty is required and cannot contain ':' or ';'.");
            }

            if (members.length() > 0) members.append(";");
            members.append(memberId).append(":")
                    .append(name.trim()).append(":")
                    .append(phone.trim()).append(":")
                    .append(email.trim()).append(":")
                    .append(specialty.trim());
        }

        return members.toString();
    }

    // Collects equipment types and their names
    private static String askEquipmentDetails() {

        System.out.println("\n=== Equipment Registration ===");

        String selectedTypes = askEnumSelections(
                "Select the equipment available to this team:",
                EquipmentType.class,
                false
        );

        // Equipment is optional
        if (selectedTypes.isEmpty()) {
            System.out.println("No equipment added.");
            return "";
        }

        StringBuilder equipmentDetails = new StringBuilder();

        String[] types = selectedTypes.split(";");

        for (String type : types) {

            String displayName = type.replace("_", " ");

            System.out.println("\nSelected equipment: " + displayName);

            String name = ask("Enter equipment name");

            while (name.isBlank()) {
                System.out.println("[ERROR] Equipment name cannot be empty.");
                name = ask("Enter equipment name");
            }

            if (equipmentDetails.length() > 0) {
                equipmentDetails.append(";");
            }

            equipmentDetails.append(name.trim())
                    .append(":")
                    .append(type);
        }

        return equipmentDetails.toString();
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

    // ---------- Saving: CSV files ----------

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
