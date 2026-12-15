package filehandling;

import enums.EquipmentType;
import enums.IncidentStatus;
import enums.PriorityLevel;
import exceptions.DuplicateIncidentException;
import exceptions.FileOperationException;
import exceptions.InvalidCsvDataException;
import exceptions.RescueSystemException;
import management.IncidentManager;
import management.TeamManager;
import model.Equipment;
import model.Reporter;
import model.RescueIncident;
import model.RescueTeam;
import model.TeamMember;
import validation.IncidentRequest;
import validation.IncidentValidator;
import validation.TeamRequest;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.StringJoiner;

// File handling: reads the teams and incidents from CSV files, writes them back and writes the report.
// A bad line is caught inside the loop and skipped, so the rest of the file still loads
// (Handle Invalid CSV Record).
//
// teams.csv columns: teamId,maxIncidents,status,animalCategories,skills,equipment,members
// incidents.csv columns: incidentId,reportTime,animalType,condition,address,riskLevel,numberOfAnimals,
//     immediateDanger,requiredEquipment,reporterName,reporterPhone,reporterEmail,staffMember,
//     priorityScore,priorityLevel,status,assignedTeamId
public class FileManager {
    private static final int TEAM_COLUMNS = 7;
    private static final int INCIDENT_COLUMNS = 17;
    private static final String ERROR_LOG = "logs/invalid_records.log";

    private IncidentValidator incidentValidator = new IncidentValidator();

    // ---------- Load System Data ----------

    public int loadTeams(String filePath, TeamManager teamManager) throws FileOperationException {
        int loaded = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line = reader.readLine();                          // skip the header
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    String[] p = line.split(",", -1);
                    if (p.length != TEAM_COLUMNS) {
                        throw new InvalidCsvDataException("Expected " + TEAM_COLUMNS
                                + " columns but found " + p.length);
                    }
                    teamManager.registerTeam(new TeamRequest(p[0], p[1], p[2], p[3], p[4], p[5], p[6]));
                    loaded++;
                } catch (RescueSystemException e) {
                    skipRecord(filePath, lineNumber, e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new FileOperationException("Cannot read " + filePath + ": " + e.getMessage());
        }
        return loaded;
    }

    // The teams must be loaded first, because an incident can refer to its team
    public int loadIncidents(String filePath, IncidentManager incidentManager,
                             TeamManager teamManager) throws FileOperationException {
        int loaded = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line = reader.readLine();                          // skip the header
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    loadIncidentLine(line, incidentManager, teamManager);
                    loaded++;
                } catch (RescueSystemException | NumberFormatException | DateTimeParseException e) {
                    skipRecord(filePath, lineNumber, e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new FileOperationException("Cannot read " + filePath + ": " + e.getMessage());
        }
        return loaded;
    }

    private void loadIncidentLine(String line, IncidentManager incidentManager, TeamManager teamManager)
            throws RescueSystemException {
        String[] p = line.split(",", -1);
        if (p.length != INCIDENT_COLUMNS) {
            throw new InvalidCsvDataException("Expected " + INCIDENT_COLUMNS
                    + " columns but found " + p.length);
        }
        String incidentId = p[0].trim();
        if (incidentId.isEmpty()) {
            throw new InvalidCsvDataException("Incident ID is missing");
        }
        if (incidentManager.exists(incidentId)) {
            throw new DuplicateIncidentException(incidentId);
        }

        IncidentRequest request = new IncidentRequest(p[9], p[10], p[11], p[12], p[2], p[3], p[4],
                p[5], p[6], p[7], p[8]);
        incidentValidator.validate(request);                          // Validate Incident Details

        LocalDateTime reportTime = LocalDateTime.parse(p[1].trim());
        int score = Integer.parseInt(p[13].trim());
        PriorityLevel level = incidentValidator.parsePriorityLevel(p[14]);
        IncidentStatus status = incidentValidator.parseStatus(p[15]);
        RescueTeam team = p[16].trim().isEmpty() ? null : teamManager.findById(p[16]);
        boolean active = status == IncidentStatus.ASSIGNED || status == IncidentStatus.IN_PROGRESS;
        if (active && team == null) {
            throw new InvalidCsvDataException("Incident " + incidentId + " is " + status
                    + " but has no team");
        }

        Reporter reporter = incidentManager.findOrCreateReporter(request.getReporterName(),
                request.getReporterPhone(), request.getReporterEmail(),
                incidentValidator.parseStaffMember(request.getStaffMember()));
        RescueIncident incident = reporter.restoreIncident(incidentId,
                incidentValidator.parseAnimalType(request.getAnimalType()),
                incidentValidator.parseCondition(request.getCondition()),
                request.getAddress().trim(),
                incidentValidator.parseRiskLevel(request.getRiskLevel()),
                incidentValidator.parseNumberOfAnimals(request.getNumberOfAnimals()),
                incidentValidator.parseImmediateDanger(request.getImmediateDanger()),
                incidentValidator.parseEquipment(request.getRequiredEquipment()),
                reportTime, status, score, level, team);
        incidentManager.addIncident(incident);
    }

    // Handle Invalid CSV Record: write the file, line and reason to the error log and skip the record
    private void skipRecord(String filePath, int lineNumber, String reason) {
        String message = filePath + " line " + lineNumber + ": " + reason;
        System.out.println("  Skipping bad record: " + message);
        new File("logs").mkdirs();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ERROR_LOG, true))) {
            writer.write(message);
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Could not write to the error log: " + message);   // show it on the screen instead
        }
    }

    // ---------- Save ----------

    public void saveTeams(String filePath, List<RescueTeam> teams)
            throws FileOperationException {

        makeFolder(filePath);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {

            writer.write("teamId,maxIncidents,status,animalCategories,skills,equipment,members");
            writer.newLine();

            for (RescueTeam team : teams) {

                // Store animal categories without a trailing separator
                StringJoiner categories = new StringJoiner(";");
                for (Object category : team.getAnimalCategories()) {
                    categories.add(category.toString());
                }

                // Store rescue skills
                StringJoiner skills = new StringJoiner(";");
                for (Object skill : team.getSkills()) {
                    skills.add(skill.toString());
                }

                // Store equipment details
                StringJoiner equipment = new StringJoiner(";");
                for (Equipment item : team.getEquipment()) {
                    equipment.add(clean(item.getName()) + ":" + item.getType());
                }

                // Store team member details
                StringJoiner members = new StringJoiner(";");
                for (TeamMember member : team.getMembers()) {

                    members.add(
                            clean(member.getMemberId()) + ":"
                                    + clean(member.getName()) + ":"
                                    + clean(member.getPhone()) + ":"
                                    + clean(member.getEmail()) + ":"
                                    + clean(member.getSpecialty())
                    );
                }

                // Write the complete team record
                writer.write(
                        team.getTeamId() + ","
                                + team.getMaxSimultaneousIncidents() + ","
                                + team.getStatus() + ","
                                + categories + ","
                                + skills + ","
                                + equipment + ","
                                + members
                );

                writer.newLine();
            }

        } catch (IOException e) {
            throw new FileOperationException(
                    "Cannot write " + filePath + ": " + e.getMessage());
        }
    }

    public void saveIncidents(String filePath, List<RescueIncident> incidents) throws FileOperationException {
        makeFolder(filePath);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("incidentId,reportTime,animalType,condition,address,riskLevel,numberOfAnimals,"
                    + "immediateDanger,requiredEquipment,reporterName,reporterPhone,reporterEmail,"
                    + "staffMember,priorityScore,priorityLevel,status,assignedTeamId");
            writer.newLine();
            for (RescueIncident incident : incidents) {
                StringBuilder equipment = new StringBuilder();
                for (EquipmentType type : incident.getRequiredEquipment()) {
                    equipment.append(type).append(';');
                }
                Reporter reporter = incident.getReporter();
                RescueTeam team = incident.getAssignedTeam();
                writer.write(incident.getIncidentId() + "," + incident.getReportTime() + ","
                        + incident.getAnimal().getAnimalType() + "," + incident.getAnimal().getCondition()
                        + "," + clean(incident.getLocation().getAddress()) + ","
                        + incident.getLocation().getRiskLevel() + "," + incident.getNumberOfAnimals()
                        + "," + incident.isImmediateDanger() + "," + equipment + ","
                        + clean(reporter.getName()) + "," + reporter.getPhone() + ","
                        + reporter.getEmail() + "," + reporter.isStaffMember() + ","
                        + incident.getPriorityScore() + "," + incident.getPriorityLevel() + ","
                        + incident.getStatus() + "," + (team == null ? "" : team.getTeamId()));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new FileOperationException("Cannot write " + filePath + ": " + e.getMessage());
        }
    }

    // ---------- Report ----------

    // Generate Rescue Report: the text of the report of completed and pending incidents
    public String buildReport(List<RescueIncident> incidents) {
        StringBuilder completed = new StringBuilder();
        StringBuilder pending = new StringBuilder();
        int completedCount = 0;
        int pendingCount = 0;

        for (RescueIncident incident : incidents) {
            String team = incident.getAssignedTeam() == null ? "-" : incident.getAssignedTeam().getTeamId();
            String line = String.format("  %-8s %-8s %-9s %-9s %-20s %s%n",
                    incident.getIncidentId(), incident.getAnimal().getAnimalType(),
                    incident.getPriorityLevel(), team, incident.getStatus(),
                    incident.getLocation().getAddress());
            if (incident.getStatus() == IncidentStatus.COMPLETED) {
                completed.append(line);
                completedCount++;
            } else {
                pending.append(line);
                pendingCount++;
            }
        }

        StringBuilder report = new StringBuilder();
        report.append("URBAN WILDLIFE RESCUE REPORT").append(System.lineSeparator());
        report.append("Columns: ID, animal, priority, team, status, location").append(System.lineSeparator());
        report.append(System.lineSeparator());
        report.append("Completed incidents (").append(completedCount).append(")").append(System.lineSeparator());
        report.append(completedCount == 0 ? "  None" + System.lineSeparator() : completed.toString());
        report.append(System.lineSeparator());
        report.append("Pending incidents (").append(pendingCount).append(")").append(System.lineSeparator());
        report.append(pendingCount == 0 ? "  None" + System.lineSeparator() : pending.toString());
        report.append(System.lineSeparator());
        report.append("REPORT SUMMARY").append(System.lineSeparator());
        report.append("------------------------------").append(System.lineSeparator());
        report.append("Total incidents     : ").append(incidents.size()).append(System.lineSeparator());
        report.append("Completed incidents : ").append(completedCount).append(System.lineSeparator());
        report.append("Pending incidents   : ").append(pendingCount).append(System.lineSeparator());
        return report.toString();
    }

    public void saveReport(String filePath, String reportText) throws FileOperationException {
        makeFolder(filePath);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write(reportText);
        } catch (IOException e) {
            throw new FileOperationException("Cannot write " + filePath + ": " + e.getMessage());
        }
    }

    private void makeFolder(String filePath) {
        File parent = new File(filePath).getParentFile();
        if (parent != null) {
            parent.mkdirs();
        }
    }

    // Commas, colons and semicolons are separators in the files, so they are removed from free text
    private String clean(String text) {
        return text == null ? "" : text.replace(',', ' ').replace(':', ' ').replace(';', ' ');
    }
}
