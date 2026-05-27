# Transit Management System
A terminal-based database application for managing a transit system's trips, drivers, buses, and stop schedules — built with Java and JDBC connected to an Oracle database.

---

## Overview
Transit Management System is a fully functional CLI application that executes real SQL transactions against a live Oracle database. It supports 8 core operations including querying trip schedules, editing trip offerings, managing drivers and buses, and recording actual trip data. All queries use prepared statements to prevent SQL injection. The application mirrors the kind of database-backed tooling that powers real transit and logistics systems.

---

## Motivation
There's a gap between writing SQL queries on paper and understanding what databases actually do in the real world. Academic exercises give you the syntax — but connecting code to a live database, handling real transactions, and building something a person could actually sit down and use is a different experience entirely. Transit systems, logistics platforms, scheduling tools — these are all just databases with an interface on top. This project is an attempt to close that gap: take a relational schema, wire it up to a real database engine, and build something functional around it. The result is a working system rather than a homework answer.

---

## Features
- Display trip schedules by start location, destination, and date
- Edit trip offerings — add, delete, change driver, or change bus
- Display all stops for a given trip in sequence order
- Display a driver's weekly schedule
- Add and delete drivers and buses
- Record actual trip stop data including passenger counts and real arrival times

---

## Database Schema
```
Trip             ( TripNumber, StartLocationName, DestinationName )
TripOffering     ( TripNumber, Date, ScheduledStartTime, ScheduledArrivalTime, DriverName, BusID )
Bus              ( BusID, Model, Year )
Driver           ( DriverName, DriverTelephoneNumber )
Stop             ( StopNumber, StopAddress )
TripStopInfo     ( TripNumber, StopNumber, SequenceNumber, DrivingTime )
ActualTripStopInfo ( TripNumber, Date, ScheduledStartTime, StopNumber,
                     ScheduledArrivalTime, ActualStartTime, ActualArrivalTime,
                     NumberOfPassengerIn, NumberOfPassengerOut )
```

---

## How to Run

**Requirements:** Java (any modern version), Oracle Database, JDBC Oracle Thin Driver

**1. Set up environment variables**

Copy `.env.example` to `.env` and fill in your database credentials:
```
DB_URL=jdbc:oracle:thin:@localhost:1521/FREE
DB_USER=your_username
DB_PASSWORD=your_password
```

Then export them in your terminal before running:
```bash
export DB_URL=jdbc:oracle:thin:@localhost:1521/FREE
export DB_USER=your_username
export DB_PASSWORD=your_password
```

**2. Compile and run**
```bash
javac PomonaTransit.java
java PomonaTransit
```

---

## Implementation Details
- **Language:** Java
- **Database:** Oracle (via JDBC Thin Driver)
- **Queries:** All database operations use `PreparedStatement` to prevent SQL injection
- **Credentials:** Loaded from environment variables — no credentials are hardcoded