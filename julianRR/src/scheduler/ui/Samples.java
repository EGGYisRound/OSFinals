package scheduler.ui;

/** Data behind the "Load Sample Data" button (Round Robin module only). */
final class Samples {
    private Samples() { }

    /** {pid, arrival, burst, priority}; includes an idle gap before P6. */
    static final int[][] CPU_PROCESSES = {
        {1, 0, 8, 3},
        {2, 1, 4, 1},
        {3, 2, 9, 4},
        {4, 3, 5, 2},
        {5, 4, 2, 2},
        {6, 30, 3, 1},
    };
    static final int CPU_QUANTUM = 3;
}
