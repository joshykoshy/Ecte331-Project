\# Real-Time Robotic Arm Controller with Priority Management



ECTE331 – Real-time Embedded Systems | UOWD Spring 2026



\## Overview

Multi-threaded simulation of a robotic arm controller demonstrating thread

scheduling, mutual exclusion, priority inversion, and its mitigation via

priority inheritance and priority ceiling protocols.



\*\*Note:\*\* This implementation uses standard Java (tested in Eclipse) rather

than JamaicaVM, which was unavailable. See Section 2 of the report for the

design compromises made to reliably demonstrate real-time behaviour on a

standard JVM.



\## How to run

Each task has its own entry point. Import into Eclipse as a Java project

and run any of the following as a Java Application:

\- `Task1\_BasicDemo.java` — basic threads, no synchronization

\- `Task2\_SynchronizedDemo.java` — synchronized resource access

\- `Task3\_PriorityInversionDemo.java` — priority inversion demonstration

\- `Task4\_PriorityInheritanceDemo.java` — priority inheritance protocol

\- `Task5\_PriorityCeilingDemo.java` — priority ceiling protocol

\- `Task6\_PerformanceEvaluation.java` — runs all 3 scenarios, 5 trials each,

&#x20; outputs a summary table and saves chart PNGs to `results/`



\## Results

See `results/` for performance comparison charts, `report/` for the full

report, and `doc/` for generated JavaDoc.



\## Video demonstration



