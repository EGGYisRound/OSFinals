# SSTF Disk Scheduling Simulator (Java) — karlSSTF

ICS26012 – Operating Systems · 1st Semester AY 2026–2027 · Alternative Assessment
**Owner:** Karl Armand Dela Torre · **Algorithm:** Shortest Seek Time First (SSTF, disk scheduling)

A stand-alone Java Swing program for one module of the group project. Every result (order of service,
step-by-step head movement, total and average seek distance, head path graph) is computed by the
algorithm; nothing is hard-coded. Standard library only. Requires JDK 16 or newer (the code uses a `record`).

## Run/Input on cmd inside the folder

```bash
javac -d out SSTFGui.java SSTFMainAlgo.java
java -cp out karlSSTF.SSTFGui
```

The window opens with Sample 1 already loaded and run.

## Using it

1. Pick a sample from **Sample Given** and click **Load Sample**, or type your own.
2. Enter the **Initial Head** and the **Request Sequence** (cylinder numbers separated by commas or spaces).
3. **Run SSTF** shows the step-by-step movement table, the serviced sequence, total seek distance,
   average seek distance, and the head movement graph.
4. **Clear** empties everything. Bad input (empty, letters, decimals, negatives) shows a clear message.

## Conventions (Section 4.3)

- Head movement is the sum of the absolute differences between successive head positions, starting
  from the initial head position.
- Average seek distance = total head movement ÷ number of requests.
- SSTF always serves the pending request nearest to the current head position.
- Duplicate requests are served consecutively (zero movement).
- Ties: the project convention is that the **lower cylinder goes first**. The integrated
  `SstfDiskScheduler.java` does this; this standalone window serves the first one typed.

## Structure

```
karlSSTF/
  SSTFGui.java        window, SSTF loop, step table, summary, head path graph
  SSTFMainAlgo.java   empty placeholder class
```

The group's shared-interface version of this algorithm is `src/scheduler/disk/SstfDiskScheduler.java`
in `SourceCode/ICS26012-Submission`, and it is the one on the integrated program's main menu.

Repository: https://github.com/EGGYisRound/OSFinals
