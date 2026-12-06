package scheduler.ui;

/** Data behind the "Load Sample Data" button (FCFS module only). */
final class Samples {
    private Samples() { }

    /**
     * {pid, arrival, burst, priority}. Includes a same-instant arrival (P4 and P5 at time 3)
     * and an idle gap before P6. Priority is ignored by FCFS.
     */
    static final int[][] CPU_PROCESSES = {
        {1, 0, 8, 3},
        {2, 1, 4, 1},
        {3, 2, 9, 4},
        {4, 3, 5, 2},
        {5, 3, 2, 2},
        {6, 30, 3, 1},
    };
    static final int CPU_QUANTUM = 3; // not used by FCFS; kept because CpuPanel always loads it
}
