# infrastructure

| Path                         | Content                                                                                                                                                                                                                        |
|------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `compose/docker-compose.yml` | The base environment and the `observability` profile. Start with `make up` / `make up-observability` from the repository root                                                                                                  |
| `toxiproxy/toxiproxy.json`   | Network-fault proxies: client → backend (8666), backend → Colvir mock (8667), backend → PostgreSQL (8668). Control API on 8474. Wiring the backend through the proxies is done where the fault tests need it (sprints 5 and 9) |
| `wiremock/mappings`          | Stubs of the core banking mock (Colvir). The real contract is defined in sprint 5                                                                                                                                              |
| `observability/`             | Metrics and dashboards for the `observability` profile (sprint 9)                                                                                                                                                              |
| `k8s/`                       | Kubernetes manifests: a design for a container platform (phase 5), not started by the tests                                                                                                                                    |

Ports: backend 8080, PostgreSQL 5432, Redis 6379, Kafka 29092 (from the host), Colvir mock 8081, Toxiproxy 8474/8666–8668, Kafka UI 8090.
