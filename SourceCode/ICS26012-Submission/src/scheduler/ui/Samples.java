package scheduler.ui;

import scheduler.disk.Direction;

/** Data behind the "Load Sample Data" buttons (CPU and disk screens). */
final class Samples {
    private Samples() { }

    /**
     * {pid, arrival, burst, priority}. Includes a same-instant arrival (P4 and P5 at time 3)
     * and an idle gap before P6. Priority is ignored by FCFS and Round Robin.
     */
    static final int[][] CPU_PROCESSES = {
        {1, 0, 8, 3},
        {2, 1, 4, 1},
        {3, 2, 9, 4},
        {4, 3, 5, 2},
        {5, 3, 2, 2},
        {6, 30, 3, 1},
    };
    static final int CPU_QUANTUM = 3;

    /** One ready-made disk problem (cases 1-3 come from Karl's SSTF simulator). */
    static final class DiskSample {
        final String name, requests;
        final int head, size;
        final Direction direction;

        DiskSample(String name, int head, String requests, int size, Direction direction) {
            this.name = name;
            this.head = head;
            this.requests = requests;
            this.size = size;
            this.direction = direction;
        }

        @Override public String toString() { return name; }
    }

    static final int DISK_SIZE = 200;
    static final DiskSample[] DISK_SAMPLES = {
        new DiskSample("Sample 1: Textbook Classic (Head 53)", 53, "98, 183, 37, 122, 14, 124, 65, 67", DISK_SIZE, Direction.UP),
        new DiskSample("Sample 2: Clustered Mid-Disk (Head 100)", 100, "82, 170, 43, 140, 24, 16, 190", DISK_SIZE, Direction.UP),
        new DiskSample("Sample 3: Edge & Skewed (Head 10)", 10, "195, 25, 150, 5, 110, 40, 180", DISK_SIZE, Direction.UP),
    };
}
