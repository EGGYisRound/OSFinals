# SCAN Disk Scheduling Simulator (Java) — jonasSCAN

ICS26012 – Operating Systems · 1st Semester AY 2026–2027 · Alternative Assessment
**Owner:** Jonas Emmanuel Galiza · **Algorithm:** SCAN (elevator disk scheduling)

A stand-alone Java Swing program for one module of the group project. Every result (seek sequence,
step-by-step head movement, metrics, head path graph) is computed by the algorithm; nothing is
hard-coded. Standard library only. Requires JDK/JRE 11 or newer.

## Run/Input on cmd inside the folder

```bash
java -cp out scheduler.App
```

## Build / test

| | Windows | Linux / macOS |
|---|---|---|
| Build the JAR | `build.bat` | `./build.sh` |
| Run the tests | `build.bat test` | `./build.sh test` |

## Using it

1. Main menu → **SCAN**.
2. Enter the **Request queue** (cylinder numbers separated by commas, spaces, or semicolons),
   **Initial head position**, **Disk size** (default 200), and **Initial direction**.
3. **Run Simulation** shows the step-by-step movement table, seek sequence (order of service),
   total head movement, average seek distance, and the head path graph.
4. **Load Sample Data** fills a ready-made problem; **Reset / Clear** empties everything.
   Bad input (empty, letters, decimals, negatives, disk size < 2, or out-of-range cylinders)
   shows a clear message.

## Conventions (Section 4.3)

- Cylinders run from `0` to `N - 1` (default `N = 200`).
- Head movement is the sum of the absolute differences between successive head positions, starting
  from the initial head position.
- Average seek distance = total head movement ÷ number of requests.
- SCAN sweeps in the initial direction serving requests on the way, travels all the way to the
  **physical end** of the disk (`N - 1` or `0`), reverses, and serves the remaining requests.
- Duplicate requests are served consecutively (zero movement); a request on the head's own
  cylinder is served first.

## Structure

```
src/scheduler/
  App.java                         entry point
  disk/ScanDiskScheduler.java      the algorithm (owner's class, no UI code)
  disk/DiskScheduler.java          shared interface (same as the integrated program)
  disk/DiskResult.java, Direction.java   shared result / direction types
  util/Validation*.java            input validation
  ui/MainWindow, DiskPanel, PathPanel, Samples   Swing screens
test/scheduler/ScanTests.java      hand-solved tests
```

`ScanDiskScheduler.java` implements the group's shared `DiskScheduler` interface, so this same file
drops into the integrated program's `src/scheduler/disk/` unchanged.

Repository: https://github.com/EGGYisRound/OSFinals
