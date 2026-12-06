# FCFS CPU Scheduling Simulator (Java) — carlosFCFS

ICS26012 – Operating Systems · 1st Semester AY 2026–2027 · Alternative Assessment
**Owner:** Carlos Aldreine Del Rosario · **Algorithm:** First-Come First-Served (non-preemptive CPU scheduling)

A stand-alone Java Swing program for one module of the group project. Every result (Gantt chart,
metrics) is computed by the algorithm; nothing is hard-coded. Standard library only.
Requires JDK/JRE 11 or newer.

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

1. Main menu → **First-Come First-Served (FCFS)**.
2. Set **Number of processes** → **Apply**, then fill in PID / Arrival / Burst.
3. **Run Simulation** shows the Gantt chart (with idle time), per-process completion / turnaround /
   waiting / response, the averages, CPU utilization and throughput.
4. **Load Sample Data** fills a ready-made problem; **Reset / Clear** empties everything.
   Bad input (empty, letters, decimals, negatives, duplicate PIDs, burst < 1) shows a clear message.

## How FCFS works

Processes are served in the order they arrive. The process at the front keeps the CPU until its
whole burst is done (no preemption) If no process has arrived yet when the CPU
becomes free, the CPU is idle until the next arrival, and the idle interval is drawn in the Gantt chart.

## Conventions (Section 4.3)

- Time starts at 0 in whole time units, context switch = 0, idle CPU is shown in the Gantt chart.
- Ties on arrival time: the lower PID goes first.
- Turnaround = Completion − Arrival · Waiting = Turnaround − Burst · Response = First CPU − Arrival ·
  Utilization = busy ÷ total × 100 · Throughput = processes ÷ total time.
- Priority is not used by FCFS (no priority column on this screen).

## Structure

```
src/scheduler/
  App.java                       entry point
  cpu/FcfsScheduler.java         the algorithm (owner's class, no UI code)
  cpu/CpuScheduler.java          shared interface (same as the integrated program)
  cpu/CpuResult.java, ProcessInfo.java   shared result / input types
  util/Validation*.java          input validation
  ui/MainWindow, CpuPanel, GanttPanel, Samples   Swing screens
test/scheduler/FcfsTests.java    hand-solved tests
```

`FcfsScheduler.java` implements the group's shared `CpuScheduler` interface, so this same file
drops into the integrated program's `src/scheduler/cpu/` unchanged.

Repository: https://github.com/EGGYisRound/OSFinals
