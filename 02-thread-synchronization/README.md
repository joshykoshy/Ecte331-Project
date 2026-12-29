# Threads Synchronisation and Communication

**ECTE331 – Project Part B, Problem 2**

I wrote this Java program to show how two threads can wait for each other's results using semaphores. The threads (Thread A and Thread B) run a sequence of dependent functions that share access to integer variables, with proper synchronisation enforced via `java.util.concurrent.Semaphore`.

---

## Problem Overview

Two user threads **A** and **B** each run three functions in sequence. Some functions depend on results computed by the other thread:

```
Thread A:  FuncA1  ──►  FuncA2  ──►  FuncA3
               │            ▲  │            ▲
               ▼            │  ▼            │
Thread B:  FuncB1  ──►  FuncB2  ──►  FuncB3
```

**Dependency chain:** A1 → B2 → A2 → B3 → A3 (B1 runs independently)

### Function Definitions

| Function | Formula                        | Result       |
|----------|--------------------------------|--------------|
| FuncA1   | A1 = Σ(i=0 to 500) i          | **125,250**  |
| FuncB1   | B1 = Σ(i=0 to 250) i          | **31,375**   |
| FuncB2   | B2 = A1 + Σ(i=0 to 200) i     | **145,350**  |
| FuncA2   | A2 = B2 + Σ(i=0 to 300) i     | **190,500**  |
| FuncB3   | B3 = A2 + Σ(i=0 to 400) i     | **270,700**  |
| FuncA3   | A3 = B3 + Σ(i=0 to 400) i     | **350,900**  |

---

## Synchronisation Approach

Four **semaphores** (initialised to 0) enforce the execution dependencies without busy-waiting or `Thread.sleep()`:

| Semaphore     | Released by | Acquired by | Purpose                          |
|---------------|-------------|-------------|----------------------------------|
| `semA1Done`   | Thread A    | Thread B    | B2 waits for A1 to complete      |
| `semB2Done`   | Thread B    | Thread A    | A2 waits for B2 to complete      |
| `semA2Done`   | Thread A    | Thread B    | B3 waits for A2 to complete      |
| `semB3Done`   | Thread B    | Thread A    | A3 waits for B3 to complete      |

---

## Project Structure

```
ThreadsSyncProject/
├── src/
│   ├── module-info.java
│   └── threadsync/
│       ├── SumHelper.java      # Utility class with static computeSum(n) method
│       ├── SharedData.java     # Shared variables (A1-A3, B1-B3) and semaphores
│       ├── ThreadA.java        # Thread A: FuncA1 → FuncA2 → FuncA3
│       ├── ThreadB.java        # Thread B: FuncB1 → FuncB2 → FuncB3
│       └── MainApp.java        # Main class - runs 1000 iterations for verification
└── doc/                        # Javadoc documentation
```

---

## How to Run

1. Import the project into **Eclipse** (File → Import → Existing Projects into Workspace)
2. Right-click `MainApp.java` → Run As → Java Application
3. Console output will show the test results across 1000 iterations

### Expected Output

```
Starting thread synchronisation test...
Running 1000 iterations.

--- Test Results ---
Total iterations: 1000
Passed: 1000
Failed: 0
All iterations produced correct results!

Final values from last run:
  A1 = 125250
  A2 = 190500
  A3 = 350900
  B1 = 31375
  B2 = 145350
  B3 = 270700
```

---

## Javadoc

Generated Javadoc is available in the `doc/` directory. Open `doc/index.html` in a browser to view.
