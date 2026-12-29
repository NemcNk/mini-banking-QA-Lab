# Smoke checklist (about 10 minutes, every new build)

| #  | Check                                                                   | Requirement      | Result |
|----|-------------------------------------------------------------------------|------------------|--------|
| 1  | The backend answers `/actuator/health` with `UP`                        | REQ-070          |        |
| 2  | Sign-in with a correct phone and password works                         | REQ-001          |        |
| 3  | Sign-in with a wrong password shows an error and does not open the app  | REQ-001          |        |
| 4  | The PIN can be entered and the dashboard opens                          | REQ-005          |        |
| 5  | The accounts and balances are shown                                     | REQ-008          |        |
| 6  | A transfer can be created, confirmed with the PIN and reaches COMPLETED | REQ-011, REQ-020 |        |
| 7  | The balances of both accounts changed by the amount                     | REQ-022          |        |
| 8  | The transfer appears in the history of the sender and of the recipient  | REQ-044          |        |
