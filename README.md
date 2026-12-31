# Disaster Alert & Emergency Response System

A modern emergency reporting, rescue dispatch, and shelter directory system available as both a **live web app** and a **Java Swing desktop app**.

## Live Web App

**[Open the Web App](https://abhisheksriram2008.github.io/DisasterResponseSystem/)**

> **Note:** The web edition stores accounts and reports in browser `localStorage` (changes sync live across tabs in the same browser, e.g., User in one tab and Admin in another). It does not use a shared cloud database across separate devices.

## Features

- **Modern Command-Center UI**: Slate/navy theme, vector shield logo, tabbed User/Administrator sign-in, KPI summary cards, zebra-striped tables, and color-coded status badges.
- **User Dashboard**: Submit emergency reports (Flood, Earthquake, Cyclone, Fire, Landslide, Other), track statuses, receive live rescue dispatch alerts/banners, and view detailed administrator instructions.
- **Administrator Dashboard**: Search and filter incoming reports by keyword or status, update report statuses (`Reported` → `Rescue Team Assigned` → `In Progress` → `Resolved`), and **dispatch rescue teams** with ETA and custom instructions directly to users.
- **Nearby Emergency Shelters**: Search and filter an offline sample directory of 10 emergency shelters across 6 areas (`Central`, `North`, `South`, `East`, `West`, `Coastal`), sorted closest first with color-coded bed availability and closest-shelter fallback.
- **Emergency Contacts**: Quick-access hotline cards (Police: `100`, Fire Service: `101`, Ambulance: `108`).

## Default Demo Credentials

| Role | Username | Password |
|------|----------|----------|
| User | `user` | `user123` |
| Admin | `admin` | `admin123` |

*(Default credentials and sample shelter data are included for demo use.)*

## Desktop App (Java Swing)

### Requirements
- **Java 11 or later** (JRE to run the JAR; JDK to build from source)

### Run the Prebuilt JAR
Download `DisasterResponseSystem.jar` from the [Releases page](https://github.com/AbhishekSriram2008/DisasterResponseSystem/releases), then run:

```bash
java -jar DisasterResponseSystem.jar
```

### Build from Source

```bash
mkdir -p build dist
javac --release 11 -d build DisasterResponseSystem.java
jar --create --file dist/DisasterResponseSystem.jar --main-class DisasterResponseSystem -C build .
java -jar dist/DisasterResponseSystem.jar
```

## Project Structure

- `DisasterResponseSystem.java` — Redesigned standalone Java Swing desktop application
- `docs/` — Responsive web edition (`index.html`, `styles.css`, `app.js`) served via GitHub Pages
- `.github/workflows/release.yml` — Automatically builds and attaches `DisasterResponseSystem.jar` when a `v*` tag is pushed
