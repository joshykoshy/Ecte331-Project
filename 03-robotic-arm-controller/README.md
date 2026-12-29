# Real-time robotic arm controller

ECTE331, Real-Time Embedded Systems, UOWD, Spring 2026

I built this multi-threaded simulation of a robotic arm controller to show a classic real-time bug, priority inversion:
an urgent task gets stuck behind a less important one. It then shows two fixes, priority inheritance and priority ceiling.

I used standard Java in Eclipse because JamaicaVM, a real-time Java, was not available. A standard JVM does not
guarantee real-time timing, so the program is set up to make the effect easy to see.

## How to run

Import the folder into Eclipse as a Java project and run any of these as a Java application:

- `Task1_BasicDemo.java`: basic threads, no synchronisation
- `Task2_SynchronizedDemo.java`: synchronised access to a shared resource
- `Task3_PriorityInversionDemo.java`: priority inversion
- `Task4_PriorityInheritanceDemo.java`: priority inheritance
- `Task5_PriorityCeilingDemo.java`: priority ceiling
- `Task6_PerformanceEvaluation.java`: runs all three scenarios five times each, prints a summary table and saves charts to `results/`

The charts are in `results/` and the generated JavaDoc is in `doc/`.
