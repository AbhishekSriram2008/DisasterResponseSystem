# Disaster Alert & Emergency Response System

A desktop Java Swing application for submitting and tracking emergency incident reports, with separate user and administrator dashboards.

## Features

- **User login & registration**: Sign in or create a new account directly from the login screen.
- **User dashboard**: Submit emergency reports (Flood, Earthquake, Cyclone, Fire, Landslide, Other), track submitted report statuses, and view emergency contact numbers.
- **Administrator dashboard**: View all submitted reports and update report statuses (`Reported` → `Rescue Team Assigned` → `In Progress` → `Resolved`).
- **Emergency contacts**: Quick-access dialog with emergency numbers (Police: 100, Fire: 101, Ambulance: 108).

> **Note:** This is a standalone demo application. All user accounts and incident reports are stored **in memory** and reset when the application closes, and default credentials are hardcoded in source.

## Default Credentials

| Role | Username | Password |
|------|----------|----------|
| User | `user` | `user123` |
| Admin | `admin` | `admin123` |

## Requirements

- **Java 11 or later** (JRE to run the JAR; JDK to build from source)

## Run the Prebuilt JAR

Download `DisasterResponseSystem.jar` from the GitHub Releases page, then run:

```bash
java -jar DisasterResponseSystem.jar
```

On macOS/Windows you may also be able to double-click the JAR depending on your Java installation.

## Build from Source

```bash
mkdir -p build dist
javac --release 11 -d build DisasterResponseSystem.java
jar --create --file dist/DisasterResponseSystem.jar --main-class DisasterResponseSystem -C build .
java -jar dist/DisasterResponseSystem.jar
```
