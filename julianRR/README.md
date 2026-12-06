# Round Robin CPU Scheduling Simulator (Java) — julianRR

ICS26012 – Operating Systems · 1st Semester AY 2026–2027 · Alternative Assessment
**Owner:** Julian Areeson T. Estupa · **Algorithm:** Round Robin (preemptive CPU scheduling)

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

1. Main menu → **Round Robin (RR)**.
2. Set **Number of processes** → **Apply**, fill in PID / Arrival / Burst, and set the **Time quantum**.
3. **Run Simulation** shows the Gantt chart (with idle time), per-process completion / turnaround /
   waiting / response, the averages, CPU utilization and throughput.
4. **Load Sample Data** fills a ready-made problem; **Reset / Clear** empties everything.
   Bad input (empty, letters, decimals, negatives, duplicate PIDs, quantum < 1) shows a clear message.

## Conventions (Section 4.3)

- Time starts at 0, context switch = 0, idle CPU is shown in the Gantt chart.
- Ties: earlier arrival first, then lower PID.
- A new arrival and a preempted process entering the ready queue at the same instant → **new arrival first**.
- Turnaround = Completion − Arrival · Waiting = Turnaround − Burst · Response = First CPU − Arrival ·
  Utilization = busy ÷ total × 100 · Throughput = processes ÷ total time.

## Structure

```
src/scheduler/
  App.java                       entry point
  cpu/RoundRobinScheduler.java   the algorithm (owner's class, no UI code)
  cpu/CpuScheduler.java          shared interface (same as the integrated program)
  cpu/CpuResult.java, ProcessInfo.java   shared result / input types
  util/Validation*.java          input validation
  ui/MainWindow, CpuPanel, GanttPanel, Samples   Swing screens
test/scheduler/RoundRobinTests.java   hand-solved tests
```

`RoundRobinScheduler.java` implements the group's shared `CpuScheduler` interface, so this same file
drops into the integrated program's `src/scheduler/cpu/` unchanged.

Repository: https://github.com/EGGYisRound/OSFinals
