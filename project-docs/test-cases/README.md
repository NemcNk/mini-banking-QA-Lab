# Manual test cases

Manual tests (level L7 of the Test Strategy) are kept in the repository as text files, next to the code.
A text file can be reviewed in a pull request, compared between versions and moved to any test management system (TMS).

## Layout

| Folder        | Content                                                                        | Format                  |
|---------------|--------------------------------------------------------------------------------|-------------------------|
| `cases/`      | Scripted test cases. One CSV file per epic, for example `EPIC-03-transfer.csv` | CSV, one row = one case |
| `charters/`   | Exploratory sessions: a mission, a time box, notes                             | Markdown                |
| `checklists/` | Short checklists (smoke, release, device matrix)                               | Markdown                |
| `templates/`  | Empty templates for all of the above                                           | CSV and Markdown        |

## Test case columns (`templates/test-case-template.csv`)

| Column          | Meaning                                                                                |
|-----------------|----------------------------------------------------------------------------------------|
| `id`            | `TC-<EPIC>-<number>`, for example `TC-03-007`. Never reused                            |
| `title`         | What is checked, in one line                                                           |
| `requirement`   | The requirement from the SRS, for example `REQ-020` (traceability)                     |
| `criteria`      | The acceptance criteria covered, for example `AC-2`                                    |
| `level`         | `L7` for manual cases                                                                  |
| `type`          | `functional`, `negative`, `boundary`, `usability`, `compatibility`, `security`         |
| `priority`      | `High`, `Medium`, `Low`                                                                |
| `automation`    | `none`, `candidate` or `automated`. A case that is worth repeating becomes a candidate |
| `automated_as`  | The automated test that replaced it (class and method), when `automated`               |
| `preconditions` | The state before the first step                                                        |
| `test_data`     | The data used                                                                          |
| `steps`         | Numbered steps. Inside a CSV cell steps are separated by `                             | ` |
| `expected`      | The expected result                                                                    |
| `environment`   | Device, operating system, build                                                        |
| `status`        | `draft`, `ready`, `deprecated`                                                         |

The result of a run is not stored in the case. It goes to the run report in `project-docs/reports/`.

## Moving the cases to a TMS

| Our column           | TestRail          | Allure TestOps   | Xray (Jira)             |
|----------------------|-------------------|------------------|-------------------------|
| `id`                 | Reference field   | External ID      | Test key / custom field |
| `title`              | Title             | Name             | Summary                 |
| `requirement`        | References        | Requirement link | Requirement coverage    |
| `priority`           | Priority          | Severity         | Priority                |
| `preconditions`      | Preconditions     | Precondition     | Precondition            |
| `steps` + `expected` | Steps (Separated) | Scenario steps   | Steps to reproduce      |
| `type`, `level`      | Type              | Tags             | Labels                  |
| `automation`         | Automation Type   | Automated flag   | Test type               |

Import: TestRail and Xray read CSV with a column mapping at import time. Allure TestOps imports through the
API or the JUnit/Allure results, so the manual cases are created from the CSV by a small script.
The cases stay in the repository: it is the source of truth, the TMS is a copy.
