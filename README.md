
# NetFlow Visualizer

**A Java-based application for network topology visualization, information flow modeling, and firewall policy analysis.**

NetFlow Visualizer is a desktop application designed to help IT and information security specialists understand, document, and analyze complex network infrastructures.

The application combines network topology modeling, information flow visualization, and firewall policy management within a unified graphical interface.

---

## Overview

In medium-sized and large organizations, network infrastructure consists of numerous interconnected hosts, subnets, network devices, and firewalls. Understanding how information flows through such infrastructure can be difficult, especially when network documentation is incomplete or outdated.

Firewall configurations are often maintained independently of the architectural documentation describing the intended communication between network components. This can lead to:

- Legitimate communication being blocked by incorrectly configured firewall rules.
- Unintended access being permitted by overly broad or outdated rules.
- Difficulties identifying conflicting or redundant firewall policies.
- Increased maintenance effort when network documentation is missing or incomplete.

**NetFlow Visualizer aims to address these challenges by providing a unified representation of network topology, information flows, and firewall configurations.**

Instead of examining network diagrams and firewall configuration files separately, users can work with these elements within a single application.

## Key Features

The project is designed around the following capabilities:

### 1. Network Topology Modeling

- Representing network infrastructure as a graph.
- Modeling different types of network entities:
  - Networks and subnets.
  - Hosts.
  - Network devices.
  - Information flows.
- Creating and modifying network topologies through a graphical interface.
- Importing and exporting network topology descriptions in XML format.

### 2. Information Flow Visualization

- Representing communication between network entities.
- Defining source and destination addresses.
- Specifying ports, protocols, and other flow attributes.
- Visualizing information flows on top of the network topology.
- Exploring network relationships through an interactive GUI.

### 3. Firewall Policy Analysis

The intended analysis workflow includes:

- Loading firewall configuration files.
- Converting vendor-specific configurations into an internal representation.
- Comparing existing firewall rules with modeled information flows.
- Identifying potentially conflicting, overlapping, or redundant rules.
- Highlighting policies that do not correspond to the modeled communication requirements.

### 4. Firewall Rule Generation

The system is designed to generate firewall rules based on modeled information flows.

The underlying security principle is:

**Default deny: traffic is permitted only when explicitly allowed by a policy.**

Generated policies are intended to account for the network devices and firewalls traversed by a given information flow.

### 5. Configuration Management

The planned configuration management functionality includes:

- Importing and exporting network models.
- Maintaining configuration versions.
- Recording user actions in an event log.
- Tracking changes to network topology and information flows.

---

## Conceptual Architecture

The application is organized around several logical components.

| Component | Responsibility |
|---|---|
| Graphical User Interface | Network visualization and user interaction |
| Network Model | Representation of hosts, networks, devices, and connections |
| Information Flow Model | Representation of communication requirements |
| Firewall Configuration Processing | Importing and interpreting firewall rules |
| Policy Analysis | Identifying inconsistencies between modeled flows and firewall policies |
| Configuration Management | Import/export, versioning, and event logging |

These components describe the intended logical architecture; they do not necessarily correspond one-to-one to the current Java package structure.

## Workflow

The intended application workflow is:

1. **Create or import a network topology.**  
   The user creates a network model manually or imports an existing XML description.

2. **Define information flows.**  
   Communication requirements are associated with network entities and their attributes.

3. **Load firewall configurations.**  
   Existing firewall policy files can be provided for analysis.

4. **Analyze network policies.**  
   Firewall rules are compared with the modeled information flows to identify potential inconsistencies.

5. **Generate or update policies.**  
   The application is designed to derive firewall rules from the network model and information flows.

6. **Save and track changes.**  
   Network models and configuration data can be exported, with versioning and event logging included in the design.

---

## Technology Stack

- **Programming Language:** Java
- **GUI Framework:** JavaFX
- **Build System:** Apache Maven
- **Data Exchange Format:** XML

## Current Development Status

The project is under development.

The current public version provides basic functionality for network topology visualization and working with network models.

The broader functionality described in the project specification is not yet fully implemented or verified in the current public version.

### Current Limitations

- No Docker or Docker Compose configuration is currently provided.
- Firewall configurations are handled through files rather than direct connections to network devices.
- Direct retrieval of configuration files from network infrastructure is not implemented.
- Direct deployment of generated firewall policies is not implemented.
- The full policy analysis and generation workflow requires further implementation and validation.

### Planned Improvements

- Complete the integration of network topology and information flow models.
- Extend firewall configuration parsing and policy analysis.
- Improve support for different firewall vendors.
- Implement automated detection of policy conflicts and inconsistencies.
- Add direct integrations with network devices where supported.
- Introduce containerized deployment using Docker.
- Expand automated testing and documentation.

---

## Project Background

This project originated as an independent software development project focused on improving the transparency and maintainability of enterprise network configurations.

The initial project specification and technical design were developed as part of an academic project in information security.

The main objective is to reduce the complexity of understanding network infrastructure and maintaining consistent firewall policies.

---

## Repository

The source code is organized as a Maven project.

For the current repository structure, see the project files and directories above.

---

## Author

**Evgeniya Tochenova**

Undergraduate student in Applied Mathematics and Computer Science at HSE University.

GitHub: [@evgenjmih](https://github.com/evgenjmih)
