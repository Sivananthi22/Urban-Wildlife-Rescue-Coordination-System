CREATE DATABASE wildlife_rescue;
USE wildlife_rescue;

CREATE TABLE rescue_teams (
    team_id          VARCHAR(20) PRIMARY KEY,
    max_incidents    INT         NOT NULL,
    status           VARCHAR(20) NOT NULL,
    current_workload INT         NOT NULL
);

CREATE TABLE incidents (
    incident_id       VARCHAR(20)  PRIMARY KEY,
    report_time       DATETIME     NOT NULL,
    animal_type       VARCHAR(20)  NOT NULL,
    animal_condition  VARCHAR(20)  NOT NULL,
    address           VARCHAR(200) NOT NULL,
    risk_level        VARCHAR(20)  NOT NULL,
    number_of_animals INT          NOT NULL,
    immediate_danger  BOOLEAN      NOT NULL,
    reporter_name     VARCHAR(100) NOT NULL,
    reporter_phone    VARCHAR(20)  NOT NULL,
    priority_score    INT          NOT NULL,
    priority_level    VARCHAR(20)  NOT NULL,
    status            VARCHAR(30)  NOT NULL,
    assigned_team_id  VARCHAR(20)  NULL,
    FOREIGN KEY (assigned_team_id) REFERENCES rescue_teams (team_id)
);
