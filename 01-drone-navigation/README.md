# Part 1: Fault-Tolerant Autonomous Drone Navigation System

## Overview
A Java simulation of a fault-tolerant drone altitude estimation system using Triple Modular Redundancy (TMR) and majority voting with three redundant sensors.

## Structure
- `src/` — Java source files (package: drone.nav)
- `doc/` — JavaDoc documentation
- `logs/` — Log files from test runs

## Classes
- `AltitudeSensor` — Simulates altitude sensor with fault injection
- `DroneNavigator` — Main class with simulation loop and voting logic
- `EventLogger` — Dual logging to console and file
- `SensorReadException` — Custom exception for sensor failure
- `SystemReliabilityException` — Custom exception for safe mode trigger

## How to Run
Open in Eclipse as a Java project and run `DroneNavigator.java`
