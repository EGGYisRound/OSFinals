package scheduler.cpu;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * FcfsScheduler.java
 * Owner: Carlos Aldreine Del Rosario
 *
 * First-Come First-Served (non-preemptive CPU scheduling) for the group's shared
 * CpuScheduler interface (scheduler.cpu).
 *
 * How it works:
 *  - Processes are served strictly in the order they arrive.
 *  - The process at the front gets the CPU and keeps it until its whole burst is done
 *    (nothing interrupts it, so there is no preemption and no time quantum).
 *  - If the CPU finishes a process before the next one has arrived, the CPU is idle
 *    until that arrival, and the idle interval is recorded in the Gantt chart.
 *
 * Conventions (project section 4.3):
 *  - Time starts at 0 in whole time units, context switch = 0.
 *  - Ties on arrival time: the LOWER PID goes first.
 *  - Priority is not used by FCFS.
 *
 * Metrics (completion, turnaround, waiting, response, utilization, throughput) are NOT
 * computed here. CpuResult.build derives them from the Gantt slices, so every algorithm
 * calculates them the same way.
 */
public final class FcfsScheduler implements CpuScheduler {

    @Override public String getName() { return "First-Come First-Served (FCFS)"; }

    @Override public boolean isPreemptive() { return false; }

    @Override public boolean usesPriority() { return false; }

    @Override public boolean usesQuantum() { return false; }

    @Override
    public CpuResult schedule(List<ProcessInfo> processes, int quantum) {
        if (processes == null || processes.isEmpty()) {
            throw new IllegalArgumentException("Add at least one process.");
        }
        for (ProcessInfo p : processes) {
            if (p.arrival < 0) {
                throw new IllegalArgumentException("Arrival time of P" + p.pid + " cannot be negative.");
            }
            if (p.burst < 1) {
                throw new IllegalArgumentException("Burst time of P" + p.pid + " must be at least 1.");
            }
        }

        // Arrival order, ties broken by lower PID. Sort a copy so the caller's list is untouched.
        List<ProcessInfo> byArrival = new ArrayList<>(processes);
        byArrival.sort(Comparator.<ProcessInfo>comparingInt(p -> p.arrival).thenComparingInt(p -> p.pid));

        List<CpuResult.Slice> slices = new ArrayList<>();   // raw Gantt blocks
        int time = 0;                                        // the clock

        for (ProcessInfo p : byArrival) {
            // Nobody has arrived yet: the CPU is idle until this process arrives.
            if (time < p.arrival) {
                slices.add(new CpuResult.Slice(CpuResult.IDLE, time, p.arrival));
                time = p.arrival;
            }
            // Run to completion, with no interruption.
            slices.add(new CpuResult.Slice(p.pid, time, time + p.burst));
            time += p.burst;
        }
        return CpuResult.build(processes, slices);
    }
}
