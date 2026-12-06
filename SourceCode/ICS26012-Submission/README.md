# CPU and Disk Scheduling Simulator (Java)

ICS26012 - Operating Systems · 1st Semester AY 2026-2027 · Alternative Assessment

**Official repository:** https://github.com/EGGYisRound/OSFinals

## Java version
- JDK/JRE **11 or newer** (standard library only, no extra downloads). Check with `java -version`.
- Built and tested with JDK 21. Building from source needs a JDK (not just a JRE).

## Run
```
java -jar ICS26012-Scheduling-Simulator.jar
```
Double-clicking the JAR also works on most systems.

Optional, Karl's original standalone SSTF window:
```
java -cp ICS26012-Scheduling-Simulator.jar karlSSTF.SSTFGui
```

## Build (run from this folder, the one that contains `src/`)

Linux / macOS:
```
mkdir -p out
find src -name '*.java' > sources.txt
javac -encoding UTF-8 -d out @sources.txt
printf 'Main-Class: scheduler.App\n' > manifest.txt
jar cfm ICS26012-Scheduling-Simulator.jar manifest.txt -C out scheduler -C out karlSSTF
```

Windows (Command Prompt):
```
mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
echo Main-Class: scheduler.App> manifest.txt
jar cfm ICS26012-Scheduling-Simulator.jar manifest.txt -C out scheduler -C out karlSSTF
```

## Source layout
```
src/scheduler/App.java, AppConfig.java   entry point, group info
src/scheduler/cpu/    CpuScheduler, FcfsScheduler (Carlos), RoundRobinScheduler (Julian)
src/scheduler/disk/   DiskScheduler, ScanDiskScheduler (Jonas), SstfDiskScheduler (Karl)
src/scheduler/ui/     MainWindow, CpuPanel, DiskPanel, GanttPanel, PathPanel, Samples
src/scheduler/util/   Validation
src/karlSSTF/         Karl's original standalone SSTF GUI
```

## Using it
Main menu → pick an algorithm → enter data (or pick a sample and **Load Sample Data**) → **Run Simulation**.
CPU screens show a Gantt chart with idle time and per-process metrics; disk screens show the seek sequence, total head movement, average seek and a head-path graph. **Reset / Clear** empties a screen; invalid input shows a clear message.
