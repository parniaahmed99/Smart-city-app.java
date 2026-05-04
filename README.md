# Smart-city-app.java

## Introduction
The Smart City Resource Manager is a Java-based object-oriented application designed to manage and monitor city resources such as transport units, power stations, emergency services, and smart grids. It includes a Swing-based graphical user interface, data persistence using serialization, and data visualization using JFreeChart.

---

## Project Overview
The system organizes resources in a hierarchical structure:

CityZone → ResourceHub → CityResource

It supports:
- Adding, deleting, and viewing resources
- Generating reports and alerts
- Visual dashboard with graphs and map-based visualization
- Role-based access (Admin and Public)
- Filtering resources by type and status

---

## Object-Oriented Concepts Used

**Encapsulation:**  
Private data members with public getter/setter methods to protect data integrity (e.g., CityResource class).

**Inheritance:**  
Class hierarchy such as CityResource → TransportUnit → Bus/Train to promote code reuse.

**Polymorphism:**  
Method overriding, especially calculateMaintenanceCost(), for different resource behaviors.

**Abstraction:**  
Abstract classes and interfaces like Alertable and Reportable define required behaviors without implementation details.

---

## Key Classes

**CityResource:** Abstract base class for all resources containing common attributes and methods.

**TransportUnit:** Handles transport-related properties such as passenger count and fuel consumption.

**Bus / Train:** Implements specific alert conditions and behavior.

**PowerStation:** Manages energy production and maintenance cost.

**EmergencyService:** Handles alerts and notifies nearby services.

**SmartGrid:** Manages energy distribution and consumer data.

**ResourceHub:** Groups multiple resources and calculates total maintenance cost.

**CityZone:** Organizes hubs into zones and maintains structure.

**CityRepository:** Generic class for managing collections of resources.

**FileManager:** Handles saving and loading data using serialization.

**Dashboard:** Swing-based GUI for managing resources, viewing reports, alerts, and graphs.

**smartcityapp:** Main class that initializes the application.

---

## Core Functionalities

**Resource Management:**  
Hierarchical system for organizing and managing city resources.

**Data Persistence:**  
Uses Java serialization to save and load application data.

**Alerts System:**  
Generates alerts based on resource status and conditions.

**Reporting System:**  
Provides usage and maintenance reports across resources.

**Data Visualization:**  
Uses JFreeChart to display graphs for performance and metrics.

**Deletion Handling:**  
Automatically updates and cleans empty hubs or zones.

**Filtering:**  
Allows filtering of resources based on type and status.

---

## GUI Features
- Table-based resource display using JTable
- Map panel for visual representation of resources
- Report and alert sections
- Forms for adding and managing resources
- Role-based interface (Admin and Public)

---

## Design Patterns

**Factory Pattern:**  
Used for creating different types of resources dynamically.

**Composite Pattern:**  
CityZone → ResourceHub → CityResource structure.

**Singleton (partial):**  
EmergencyService registry for centralized management.

**Observer (future scope):**  
Can be implemented for real-time alert updates.

---

## Technologies Used
- Java (OOP)
- Swing (GUI)
- JFreeChart (Data visualization)
- Java Serialization (File handling)

---

## Conclusion
The Smart City Resource Manager demonstrates a complete object-oriented system with a strong focus on modular design, scalability, and real-world simulation of city management systems. It integrates core programming principles with GUI development and data visualization.

---

## How to Run
```bash
javac smartcityapp.java
java smartcityapp
