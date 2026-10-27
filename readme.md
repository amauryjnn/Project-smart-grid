# Smart Grid: backend for supervising a smart electrical grid

[Version française](readme.fr.md)

Project for the Computer Science course unit (FISE A1, semester 6) at IMT Atlantique, carried out by the **Brault / Janin / Mougenot** team of three.
[Project brief](https://hub.imt-atlantique.fr/ueinfo-fise1a/s6/project/index.html) (in French)

## Context

The project simulates a **smart electrical grid** at neighbourhood scale (here *La Chantrerie*). Some devices produce energy (solar panels, wind turbines) and others consume it (electric vehicle chargers). Each one regularly sends measurements. The system collects and stores them, then exposes them so that experts and citizens can follow the grid and rebalance it if needed.

This repository contains the **backend**: it receives the sensors' measurements, persists them in a database and serves a REST API to the frontend.

```
 Sensors                       Server                            Users
┌──────────────┐  HTTP POST   ┌────────────────────┐  HTTP/JSON ┌──────────────┐
│ Wind turbine │─────────────▶│  Vert.x backend    │◀──────────▶│  Frontend    │
├──────────────┤              │  (port 8080)       │            │  (port 8082) │
│ Solar panel  │  UDP 12345   │         │          │            └──────────────┘
│              │─────────────▶│  JPA / EclipseLink │
└──────────────┘              │         │          │
                              │  PostgreSQL (5432) │
                              └────────────────────┘
```

## Technologies

| Area | Tool |
|---|---|
| Language | Java 21 |
| HTTP / UDP server | [Vert.x](https://vertx.io/) 4.5.7 (`vertx-core`, `vertx-web`) |
| Persistence | JPA (Jakarta Persistence 3.2) with EclipseLink 4.0.2 |
| Database | PostgreSQL (via Docker) |
| JSON | Jackson 2.17 |
| Build | Gradle (wrapper included) |
| Environment | Docker Compose (database, Adminer, frontend, simulated sensors) |

## Prerequisites

- JDK 21 (the Gradle toolchain selects or downloads it depending on the configuration)
- Docker and Docker Compose

## Getting started

1. Start the infrastructure (PostgreSQL initialised with `init_database.sql`, Adminer, frontend and simulated sensors):

   ```bash
   docker compose up -d
   ```

2. Run the backend:

   ```bash
   ./gradlew run        # macOS / Linux
   gradlew.bat run      # Windows
   ```

| Service | URL / port | Notes |
|---|---|---|
| Backend (REST API) | http://localhost:8080 | |
| Frontend | http://localhost:8082 | Image provided by the teaching staff |
| Adminer (DB admin) | http://localhost:8081 | System `PostgreSQL`, server `db`, user / password / database: `test` |
| PostgreSQL | `localhost:5432` | User / password / database: `test` |
| Solar panel UDP intake | `12345` | See [Project status](#project-status) |

To start again from a clean database: `docker compose down -v` then `docker compose up -d`.

The `windturbine` container simulates wind turbine no. 2 and the `solar_panel` container simulates solar panel no. 1. They send their measurements to the backend running on the host machine.

## Project structure

```
src/main/java/fr/imta/smartgrid/
├── model/     JPA entities (Grid, Person, Sensor, Producer, Consumer,
│              SolarPanel, WindTurbine, EVCharger, Measurement, DataPoint)
└── server/    VertxServer (entry point and routing) + one handler per resource
src/main/resources/META-INF/persistence.xml   JPA configuration (unit `smart-grid`)
init_database.sql                             Initial schema and sample data
docker-compose.yml                            Database, Adminer, frontend, simulated sensors
backend_routes.md                             API specification from the project brief
```

### Data model

- **Grid**: a grid, which groups sensors and users.
- **Person**: a user attached to a grid, owner of sensors (many-to-many relation through `person_sensor`).
- **Sensor**: base class of all devices, using JPA `JOINED` inheritance:
  - **Producer** (abstract): `SolarPanel`, `WindTurbine`
  - **Consumer** (abstract): `EVCharger`
- **Measurement**: a quantity measured by a sensor (name, unit).
- **DataPoint**: a timestamped value of a measurement.

## REST API

The full specification (JSON formats, error codes) is in [backend_routes.md](backend_routes.md).

**Sensors to backend**

| Method | Route | Purpose |
|---|---|---|
| POST | `/ingress/windturbine` | Receives a wind turbine measurement (JSON) |
| UDP | `12345` | Receives a solar panel measurement (`id:temperature:power:timestamp`) |

**Backend to frontend**

| Method | Route | Purpose |
|---|---|---|
| GET | `/grids` | IDs of the grids |
| GET | `/grid/:id` | Details of a grid |
| GET | `/grid/:id/production` | Total production of the grid |
| GET | `/grid/:id/consumption` | Total consumption of the grid |
| GET | `/persons` | IDs of the persons |
| GET | `/person/:id` | Details of a person |
| PUT | `/person` | Creates a person |
| POST | `/person/:id` | Updates a person |
| DELETE | `/person/:id` | Deletes a person |
| GET | `/sensor/:id` | Details of a sensor (with its type-specific attributes) |
| GET | `/sensors/:kind` | IDs of the sensors of a kind (`SolarPanel`, `WindTurbine`, `EVCharger`) |
| POST | `/sensor/:id` | Updates a sensor |
| GET | `/producers` | List of producers |
| GET | `/consumers` | List of consumers |
| GET | `/measurement/:id` | Details of a measurement |
| GET | `/measurement/:id/values` | Values of a measurement, filterable with `?from=&to=` (timestamps) |

Examples:

```bash
curl http://localhost:8080/grid/1/production
curl "http://localhost:8080/measurement/1/values?from=1743510147&to=1743510207"
curl -X PUT http://localhost:8080/person \
     -H "Content-Type: application/json" \
     -d '{"first_name":"Émile","last_name":"Zola","grid":1}'
```

## Project status

All the "backend to frontend" routes are implemented and have been tested, either through the frontend or directly on the backend with the sample data. Two points remain incomplete on the sensor side:

- **`POST /ingress/windturbine`**: partially working. If no measurement with the same name exists for the turbine, no data point is created. The data points must therefore exist beforehand, in particular `total_energy_produced`. This route has not been tested.
- **UDP intake (port 12345)**: the packet processing exists in `SolarPanelHandler`, but the listener is **disabled** (commented out in `VertxServer`) because of an unresolved compilation error. It also has the same flaw as the wind turbine route.

Another known limitation: `GET /consumers` and `GET /producers` do not return the attributes specific to subclasses (turbine height, panel efficiency, etc.), which keep their default value.

### Possible improvements

- Finish sensor ingestion: create the missing data points and re-enable the UDP listener.
- Use `super.toJson()` in the `Sensor` subclasses, instead of letting `Sensor.toJson` handle every case.
- Make the code more robust and better commented, and add automated tests.
- Use Git consistently: the project was developed without it, by the team's choice.

## Authors

**Brault / Janin / Mougenot** team, IMT Atlantique, FISE A1.
