# Part 1: Fault-Tolerant Autonomous Drone Navigation System

## Overview
I wrote this Java simulation of a drone that measures its altitude with three sensors. If one sensor fails or gives a wrong reading, the other two outvote it. This is called Triple Modular Redundancy (TMR).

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
