# NetFlow Visualizer

A JavaFX desktop prototype for network topology visualization, configuration parsing, packet tracing, and firewall policy analysis.

## Project structure

The Java domain model has been split into individual source files while retaining the original package to minimize compatibility risk with the existing JavaFX controllers and FXML resources.

- `IPv4`, `IPNetwork` — IPv4 and network address utilities.
- `NetworkDevice`, `NetworkInterface`, `NetworkRoute`, `NetworkPacket` — network domain model.
- `FirewallRule` — firewall rule representation and conversion.
- `InformationFlow`, `InterNetwork`, `PacketTracer` — flow modeling and packet simulation.
- `ConnectorToSystem`, `ConnectorToSystemWindowsRus`, `ConnectorToSystemLinux`, `ImportNetworkDevice`, `HashSectionSettings` — configuration parsing.
- `SyslogGenerator` — syslog message generation.
- `HelloApplication`, `GraphEditorController`, and dialog/controller classes — JavaFX presentation layer.

## Requirements

- JDK 24 (the Maven compiler target configured in this project)
- Maven 3.9+ (or the included Maven Wrapper)

## Run

```bash
./mvnw clean javafx:run
```

On Windows:

```bat
mvnw.cmd clean javafx:run
```

## Current limitations

- Configuration files are loaded from the local filesystem. Direct retrieval from network devices is not implemented.
- Applying or deploying firewall rules to network devices is not implemented.
- Docker support is not implemented.
- Supported configuration formats are limited to the parsers present in the source code.

## Development notes

The original monolithic domain source was split into separate compilation units. The package name and JavaFX resource/controller wiring were intentionally retained to avoid an unnecessary package migration during this structural refactor. Further work should introduce dedicated subpackages and automated tests after access boundaries are made explicit.
