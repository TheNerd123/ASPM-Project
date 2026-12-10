# ASPM-Project

An Application Security Posture Management platform created by Team Void.

**Members:**

- Flynn Curtis
- Michael Wingo
- Chris Chambers
- Richard Chao
- Shirzad Osmani
- Abdullah Mumtaz

## Project synopsis

The Novel ASPM Platform is a senior project developed by Team Void at Sacramento State. The purpose of this project is to provide a centralized platform for managing application security scans and vulnerability findings. Instead of using multiple security scanning tools separately, users will be able to manage applications, scanners and scanning clients, launch scans, and review results through one web interface.

The platform is designed to help users identify duplicate findings, track vulnerability status and manage exceptions. It is intended to support local server deployment and scanning clients on Windows, macOS and Linux.

The project is being developed during CSC 190 (Fall 2026) and CSC 191 (Spring 2027). The planned final delivery is May 14, 2027.

## Technologies

- Frontend: HTML, CSS and JavaScript
- Backend: Java and Spring Boot (REST API)
- Database: PostgreSQL
- Security scanning: Semgrep Community Edition; additional scanners are planned
- Development and deployment: Git, Docker, Docker Compose and Maven
- Project management: Jira (Agile/Scrum)

## Project images and database design

### Entity relationship diagram (ERD)

The following diagram shows the planned database structure and relationships for the scanning platform.

![ASPM Database ER Diagram](docs/Database%20ER%20Diagram%20for%20Scanning%20Platform%20%281%29.png)

[Database design documentation](docs/DATABASE_DESIGN.md)

### Project Interface Images

#### Login Page

The login page allows users to access the ASPM platform.

![ASPM Login Page](docs/login.png)

#### Security Dashboard

The security dashboard provides a centralized view of
application security, vulnerability findings, and scan activity.

![ASPM Security Dashboard](docs/dashboard.png)

## Running the application locally

Pre-requisites: install Docker Desktop and Python 3 for your local machine.

From the project root, start PostgreSQL and the backend:

```bash
docker compose up --build -d
```

Check that the services are running and view the backend logs:

```bash
docker compose ps
docker compose logs backend
```

The backend should be available at http://localhost:8080. Check its health with:

```bash
curl http://localhost:8080/actuator/health
```

The local database is seeded with a development administrator account so the login page can be tested:
`admin@example.com` / `password123`. The password is stored as a BCrypt hash. Set
`APP_SEED_DEFAULT_USER=false` and provide `APP_DEFAULT_PASSWORD` through a secure deployment
configuration when running outside local development.

To serve the static frontend, open a second Terminal window at the project root and run:

```bash
python3 -m http.server 5500 --directory frontend
```

Then open http://localhost:5500 in your browser. Keep the Python server running while using the frontend.

To stop the frontend server, press Ctrl+C in its Terminal window. To stop and remove the backend and PostgreSQL containers, run this from the project root:

```bash
docker compose down
```

The PostgreSQL data is kept in a Docker volume when you run docker compose down.

## Application deactivation API

Applications are created with status `ACTIVE`. To deactivate an application while keeping its
historical record, replace `APPLICATION_ID` with the application ID and send:

```bash
curl -X PATCH http://localhost:8080/api/applications/APPLICATION_ID/deactivate
```

The response retains the application ID and returns status `INACTIVE`. Inactive applications remain
available from `GET /api/applications`, but `POST /api/scans` returns HTTP 409 and does not create a
new scan for them.

## Semgrep scanning

The backend runs Semgrep Community Edition locally and parses its JSON output into normalized findings.
The Docker image installs Semgrep automatically. For a host-based run, install Semgrep with Python:

```bash
python3 -m pip install semgrep
```

Run a scan by posting a readable project directory to `POST /api/semgrep/scans`:

```bash
curl -X POST http://localhost:8080/api/semgrep/scans \
  -H "Content-Type: application/json" \
  -d '{"projectPath":"/workspace/project","config":"auto"}'
```

When using Docker Compose, `/workspace/project` is the read-only mount of the repository root.
When running the backend directly on the host, use an absolute path to the project directory instead.

The response includes the scan status, finding count, check IDs, file locations, line/column ranges,
messages, severity, confidence, and Semgrep-reported errors. Invalid directories return HTTP 400;
Semgrep execution or output failures return HTTP 502. Set `SEMGREP_COMMAND` when the executable is not
available as `semgrep` on the backend process PATH.

## Testing

**TODO (CSC 191):** Add instructions for running unit tests, integration tests and end-to-end tests, including prerequisites, commands and expected results. Existing backend tests are located in `backend/src/test/`.

## Deployment

**TODO (CSC 191):** Add instructions for deploying the completed application, configuring environment variables, setting up the database and scanning clients, and verifying that the deployed system works. The Docker instructions above are for local development only.

## Developer instructions

**TODO (CSC 191):** Add instructions for setting up the development environment, contributing code, Git branching, database changes, API development and adding new scanner integrations.

## CSC 191 project timeline

The following milestones are based on the actual [ASPM Jira backlog](https://teamvoid.atlassian.net/jira/software/projects/AP/boards/3/backlog), reviewed on December 6, 2026. The project will focus on completing security scanning, findings management, the security dashboard and the minimum viable product (MVP).

**Planning note:** Jira does not yet have start and end dates for Sprints 5–8. The dates below are proposed two-week sprint windows for Spring 2027, not confirmed Jira dates. They leave time for product owner feedback and final delivery preparation before May 14, 2027.

**TODO (team confirmation):** Review the proposed dates with the team and update the Jira sprint dates and this README when agreed.

Jira backlog: https://teamvoid.atlassian.net/jira/software/projects/AP/boards/3/backlog

### Key milestones

| Sprint / milestone            | Planned features and goal                                                                                 | User stories | Story points | Planned dates                   |
| ----------------------------- | --------------------------------------------------------------------------------------------------------- | -----------: | -----------: | ------------------------------- |
| Sprint 5 – Security Scanning  | Allow a user to start a real Semgrep scan through a registered scanning client.                           |            7 |           41 | Jan 25 – Feb 7, 2027 (proposed) |
| Sprint 6 – Security Findings  | Convert Semgrep results into manageable findings, including search, status, exceptions and deduplication. |            6 |           37 | Feb 8 – 21, 2027 (proposed)     |
| Sprint 7 – Security Dashboard | Provide a centralized view of application security posture using real Semgrep data.                       |            6 |           35 | Feb 22 – Mar 7, 2027 (proposed) |
| Sprint 8 – MVP Completion     | Complete and validate the entire ASPM MVP and prepare the platform for local demonstration.               |            7 |           40 | Mar 8 – 21, 2027 (proposed)     |
| **Total planned sprint work** |                                                                                                           |       **26** |      **153** |                                 |
| Final delivery                | Completed ASPM platform and project demonstration                                                         |            — |            — | May 14, 2027 (target)           |

### Jira user stories

| Sprint   | Jira story ID                                          | User story                               | Story point estimate |
| -------- | ------------------------------------------------------ | ---------------------------------------- | -------------------: |
| Sprint 5 | [AP-101](https://teamvoid.atlassian.net/browse/AP-101) | Scan Database Model                      |                    5 |
| Sprint 5 | [AP-102](https://teamvoid.atlassian.net/browse/AP-102) | Scan Configuration Page                  |                    5 |
| Sprint 5 | [AP-103](https://teamvoid.atlassian.net/browse/AP-103) | Start Scan API                           |                    6 |
| Sprint 5 | [AP-108](https://teamvoid.atlassian.net/browse/AP-108) | Execute Semgrep Scan                     |                    7 |
| Sprint 5 | [AP-109](https://teamvoid.atlassian.net/browse/AP-109) | Scan Status                              |                    6 |
| Sprint 5 | [AP-110](https://teamvoid.atlassian.net/browse/AP-110) | Scan History                             |                    5 |
| Sprint 5 | [AP-168](https://teamvoid.atlassian.net/browse/AP-168) | Agent Communication Backend Integration  |                    7 |
| Sprint 6 | [AP-111](https://teamvoid.atlassian.net/browse/AP-111) | Finding Database Model                   |                    5 |
| Sprint 6 | [AP-112](https://teamvoid.atlassian.net/browse/AP-112) | Parse Semgrep Results                    |                    7 |
| Sprint 6 | [AP-113](https://teamvoid.atlassian.net/browse/AP-113) | Findings Page                            |                    5 |
| Sprint 6 | [AP-114](https://teamvoid.atlassian.net/browse/AP-114) | Finding Search Filters                   |                    6 |
| Sprint 6 | [AP-115](https://teamvoid.atlassian.net/browse/AP-115) | Finding Status & Exception Handling      |                    7 |
| Sprint 6 | [AP-117](https://teamvoid.atlassian.net/browse/AP-117) | Finding Deduplication                    |                    7 |
| Sprint 7 | [AP-118](https://teamvoid.atlassian.net/browse/AP-118) | Dashboard Backend                        |                    7 |
| Sprint 7 | [AP-119](https://teamvoid.atlassian.net/browse/AP-119) | Dashboard Layout                         |                    5 |
| Sprint 7 | [AP-120](https://teamvoid.atlassian.net/browse/AP-120) | Severity Summary                         |                    5 |
| Sprint 7 | [AP-121](https://teamvoid.atlassian.net/browse/AP-121) | Finding Status Summary                   |                    5 |
| Sprint 7 | [AP-122](https://teamvoid.atlassian.net/browse/AP-122) | Recent Scan Activity                     |                    6 |
| Sprint 7 | [AP-123](https://teamvoid.atlassian.net/browse/AP-123) | Dashboard Filters & Integration          |                    7 |
| Sprint 8 | [AP-169](https://teamvoid.atlassian.net/browse/AP-169) | End-to-End Scan Workflow Integration     |                    6 |
| Sprint 8 | [AP-170](https://teamvoid.atlassian.net/browse/AP-170) | System Integration Testing               |                    6 |
| Sprint 8 | [AP-171](https://teamvoid.atlassian.net/browse/AP-171) | Security and Access Control Validation   |                    6 |
| Sprint 8 | [AP-172](https://teamvoid.atlassian.net/browse/AP-172) | Error Handling and Bug Fixes             |                    6 |
| Sprint 8 | [AP-173](https://teamvoid.atlassian.net/browse/AP-173) | User Interface Improvements              |                    5 |
| Sprint 8 | [AP-174](https://teamvoid.atlassian.net/browse/AP-174) | Deployment and Installation Validation   |                    6 |
| Sprint 8 | [AP-175](https://teamvoid.atlassian.net/browse/AP-175) | MVP Acceptance Testing and Demonstration |                    5 |
|          |                                                        | **Total**                                |              **153** |

### MVP completion

By the end of Sprint 8, the goal is to have an integrated platform that allows users to manage applications and scanning clients, execute a Semgrep scan, review findings and exceptions, and view updated security metrics on the dashboard. Integration testing, access control validation, error handling, deployment validation and the MVP demonstration are included in Sprint 8. Additional scanner integrations and report/export functionality are not scheduled as part of this Jira roadmap.
