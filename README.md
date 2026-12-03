# UASAMS – SFWE 301 Team 1

## Project Overview
The University of Arizona Scholarship Application Management System (UASAMS) is a Java-based front-end application that simulates scholarship management using mock data.

## Prerequisites
- Java JDK 21
- Maven
- IntelliJ IDEA (recommended)

## Running the Demos

Open the project in IntelliJ and execute the following commands from the project root. Close each application before launching the next demo.

### Demo 1: Requirements 1–7
```bash
mvn clean javafx:run
```
Demonstrates account registration, login, scholarship search, filtering, scholarship details, profile editing, and document upload.

### Demo 2: Requirements 8–9
```bash
mvn javafx:run -Djavafx.args=--application-demo
```
Demonstrates scholarship application submission and application status tracking.

### Demo 3: Requirement 10
```bash
mvn javafx:run -Djavafx.args=--review-demo
```
Demonstrates application review, scoring, and comments.

## Scope
Only the front-end subsystem is implemented for this release. Mock data and simulated system responses are used for acceptance testing.
