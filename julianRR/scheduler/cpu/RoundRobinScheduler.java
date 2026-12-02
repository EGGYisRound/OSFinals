package scheduler.cpu;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Queue;

/**
 * RoundRobinScheduler.java
 * Owner: Julian Areeson T. Estupa
 *
 * Round Robin for the group's shared CpuScheduler interface (scheduler.cpu).
 *
 * How it works:
 *  - Processes wait in a circular FIFO queue (the "ready" queue).
 *  - The process at the front runs for at most one time quantum.
 *  - Nothing interrupts it while it runs: its turn ends only when the quantum
 *    expires or its burst finishes (new arrivals never take the CPU away).
 *  - If it is not finished, it goes to the BACK of the queue.
 *
 * Conventions (project section 4.3):
 *  - Time starts at 0, context switch = 0, idle CPU time appears in the Gantt chart.
 *  - Ties: earlier arrival first, then lower PID.
 *  - If a new arrival and a process that just used its quantum enter the queue at the
 *    same instant, the NEW ARRIVAL is queued first.
 *
 * Metrics (turnaround, waiting, response, utilization, throughput) are NOT computed
 * here. CpuResult.build derives them from the Gantt slices, so every algorithm
 * calculates them the same way.
 */
public final class RoundRobinScheduler implements CpuScheduler {

    @Override public String getName() { return "Round Robin (RR)"; }

    // Kept as true to match the group's current menu label. If the facilitator confirms
    // Round Robin must be labelled non-preemptive, change this to false (it only changes
    // the text shown on the CPU screen; the scheduling logic does not depend on it).
    @Override public boolean isPreemptive() { return true; }

    @Override public boolean usesPriority() { return false; }

    @Override public boolean usesQuantum() { return true; }

    @Override
    public CpuResult schedule(List<ProcessInfo> processes, int quantum) {
        if (quantum < 1) {
            throw new IllegalArgumentException("Time quantum must be at least 1.");
        }

        // Arrival order, ties broken by lower PID.
        List<ProcessInfo> byArrival = new ArrayList<>(processes);
        byArrival.sort(Comparator.<ProcessInfo>comparingInt(p -> p.arrival).thenComparingInt(p -> p.pid));

        int n = byArrival.size();
        int[] remaining = new int[n];           // time each process still needs
        for (int i = 0; i < n; i++) {
            remaining[i] = byArrival.get(i).burst;
        }

        List<CpuResult.Slice> slices = new ArrayList<>();   // raw Gantt blocks
        Queue<Integer> ready = new ArrayDeque<>();           // indexes into byArrival
        int next = 0;       // index of the next process that has not arrived yet
        int time = 0;       // the clock
        int finished = 0;   // processes that are completely done

        next = admit(byArrival, next, time, ready);

        while (finished < n) {
            // Nobody is waiting: the CPU is idle until the next process arrives.
            if (ready.isEmpty()) {
                int arrival = byArrival.get(next).arrival;
                slices.add(new CpuResult.Slice(CpuResult.IDLE, time, arrival));
                time = arrival;
                next = admit(byArrival, next, time, ready);
                continue;
            }

            int i = ready.poll();                            // first process in line
            int run = Math.min(quantum, remaining[i]);       // a full quantum, or less if it ends sooner
            slices.add(new CpuResult.Slice(byArrival.get(i).pid, time, time + run));
            time += run;
            remaining[i] -= run;

            // New arrivals (including one arriving exactly now) go in BEFORE this process.
            next = admit(byArrival, next, time, ready);

            if (remaining[i] > 0) {
                ready.add(i);       // not finished: back of the line
            } else {
                finished++;         // finished: leaves the queue
            }
        }
        return CpuResult.build(processes, slices);
    }

    /** Moves every process with arrival <= time into the ready queue; returns the new index. */
    private static int admit(List<ProcessInfo> byArrival, int next, int time, Queue<Integer> ready) {
        while (next < byArrival.size() && byArrival.get(next).arrival <= time) {
            ready.add(next++);
        }
        return next;
    }
}
