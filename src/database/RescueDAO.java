package database;

import model.RescueIncident;
import model.RescueTeam;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;

// Database: saves incidents and teams with JDBC.
// A DAO (Data Access Object) keeps all the SQL in one class, so the entity classes have no database code.
// A PreparedStatement with ? placeholders prevents SQL injection.
// Change USER and PASSWORD to match your MySQL installation.
public class RescueDAO {
    private static final String URL = "jdbc:mysql://localhost:3306/wildlife_rescue";
    private static final String USER = "root";
    private static final String PASSWORD = "your_password";

    public void saveIncident(RescueIncident incident) throws SQLException {
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            upsertIncident(con, incident);
        }
    }

    public void saveTeam(RescueTeam team) throws SQLException {
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            upsertTeam(con, team);
        }
    }

    // An assignment changes the incident and the team, so both are saved in ONE transaction:
    // either both are saved or neither is
    public void saveAssignment(RescueIncident incident, RescueTeam team) throws SQLException {
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            con.setAutoCommit(false);
            try {
                upsertTeam(con, team);
                upsertIncident(con, incident);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // Inserts the team, or updates it if the team ID already exists
    private void upsertTeam(Connection con, RescueTeam team) throws SQLException {
        String sql = "INSERT INTO rescue_teams (team_id, max_incidents, status, current_workload) "
                + "VALUES (?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE max_incidents = VALUES(max_incidents), "
                + "status = VALUES(status), current_workload = VALUES(current_workload)";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, team.getTeamId());
            stmt.setInt(2, team.getMaxSimultaneousIncidents());
            stmt.setString(3, team.getStatus().name());
            stmt.setInt(4, team.getCurrentWorkload());
            stmt.executeUpdate();
        }
    }

    // Inserts the incident, or updates it if the incident ID already exists
    private void upsertIncident(Connection con, RescueIncident incident) throws SQLException {
        String sql = "INSERT INTO incidents (incident_id, report_time, animal_type, animal_condition, "
                + "address, risk_level, number_of_animals, immediate_danger, reporter_name, "
                + "reporter_phone, priority_score, priority_level, status, assigned_team_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE priority_score = VALUES(priority_score), "
                + "priority_level = VALUES(priority_level), status = VALUES(status), "
                + "assigned_team_id = VALUES(assigned_team_id)";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, incident.getIncidentId());
            stmt.setTimestamp(2, Timestamp.valueOf(incident.getReportTime()));
            stmt.setString(3, incident.getAnimal().getAnimalType().name());
            stmt.setString(4, incident.getAnimal().getCondition().name());
            stmt.setString(5, incident.getLocation().getAddress());
            stmt.setString(6, incident.getLocation().getRiskLevel().name());
            stmt.setInt(7, incident.getNumberOfAnimals());
            stmt.setBoolean(8, incident.isImmediateDanger());
            stmt.setString(9, incident.getReporter().getName());
            stmt.setString(10, incident.getReporter().getPhone());
            stmt.setInt(11, incident.getPriorityScore());
            stmt.setString(12, incident.getPriorityLevel().name());
            stmt.setString(13, incident.getStatus().name());
            RescueTeam team = incident.getAssignedTeam();
            if (team == null) {
                stmt.setNull(14, Types.VARCHAR);
            } else {
                stmt.setString(14, team.getTeamId());
            }
            stmt.executeUpdate();
        }
    }
}
