package scheduler;

import java.util.ArrayList;
import java.util.List;

import scheduler.cpu.CpuResult;
import scheduler.cpu.FcfsScheduler;
import scheduler.cpu.ProcessInfo;
import scheduler.util.Validation;
import scheduler.util.ValidationException;

/**
 * Plain-Java test runner (no external libraries) for the FCFS module.
 * Expected values were solved by hand. Run with: ./build.sh test
 */
public final class FcfsTests {
    private static int passed = 0, failed = 0;

    public static void main(String[] args) {
        fcfsTests();
        validationTests();
        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }

    private static List<ProcessInfo> list(int[]... rows) {
        List<ProcessInfo> l = new ArrayList<>();
        for (int[] r : rows) l.add(new ProcessInfo(r[0], r[1], r[2], 0));
        return l;
    }

    private static String gantt(CpuResult r) {
        StringBuilder sb = new StringBuilder();
        for (CpuResult.Slice s : r.gantt)
            sb.append(s.pid == CpuResult.IDLE ? "I" : "P" + s.pid).append('[').append(s.start).append('-').append(s.end).append("] ");
        return sb.toString().trim();
    }

    private static void fcfsTests() {
        FcfsScheduler fcfs = new FcfsScheduler();

        // Algorithm properties
        check("non-preemptive", !fcfs.isPreemptive());
        check("does not use priority", !fcfs.usesPriority());
        check("does not use quantum", !fcfs.usesQuantum());

        // Classic: P1 24, P2 3, P3 3, all arrive at 0 (convoy effect)
        CpuResult a = fcfs.schedule(list(new int[]{1, 0, 24}, new int[]{2, 0, 3}, new int[]{3, 0, 3}), 0);
        eq("gantt (classic)", "P1[0-24] P2[24-27] P3[27-30]", gantt(a));
        near("avg waiting (0+24+27)/3", 17.0, a.avgWaiting);
        near("avg turnaround (24+27+30)/3", 27.0, a.avgTurnaround);
        near("avg response (0+24+27)/3", 17.0, a.avgResponse);
        near("utilization", 100.0, a.utilization);
        near("throughput 3/30", 0.1, a.throughput);

        // Textbook set: P1 0/8, P2 1/4, P3 2/9, P4 3/5 (hand solved)
        CpuResult t = fcfs.schedule(list(new int[]{1, 0, 8}, new int[]{2, 1, 4}, new int[]{3, 2, 9}, new int[]{4, 3, 5}), 0);
        eq("textbook gantt", "P1[0-8] P2[8-12] P3[12-21] P4[21-26]", gantt(t));
        eq("textbook completion", "[8, 12, 21, 26]", completions(t));
        near("textbook avg waiting (0+7+10+18)/4", 8.75, t.avgWaiting);
        near("textbook avg turnaround (8+11+19+23)/4", 15.25, t.avgTurnaround);
        near("textbook avg response (0+7+10+18)/4", 8.75, t.avgResponse);
        near("textbook throughput 4/26", 4.0 / 26, t.throughput);

        // Convoy effect: one long job first makes the short ones wait
        CpuResult convoy = fcfs.schedule(list(new int[]{1, 0, 20}, new int[]{2, 1, 1}, new int[]{3, 2, 1}), 0);
        eq("convoy gantt", "P1[0-20] P2[20-21] P3[21-22]", gantt(convoy));
        near("convoy avg waiting (0+19+19)/3", 38.0 / 3, convoy.avgWaiting);

        // Idle time appears in the Gantt chart
        CpuResult idle = fcfs.schedule(list(new int[]{1, 0, 2}, new int[]{2, 5, 2}), 0);
        eq("idle gap", "P1[0-2] I[2-5] P2[5-7]", gantt(idle));
        near("utilization with idle 4/7", 400.0 / 7, idle.utilization);
        eq("idle total / busy / idle time", "7/4/3", idle.totalTime + "/" + idle.busyTime + "/" + idle.idleTime);

        // Late first arrival: leading idle
        eq("starts idle", "I[0-3] P1[3-5]", gantt(fcfs.schedule(list(new int[]{1, 3, 2}), 0)));

        // Single process
        CpuResult one = fcfs.schedule(list(new int[]{1, 0, 7}), 0);
        eq("single process", "P1[0-7]", gantt(one));
        near("single process waiting", 0.0, one.avgWaiting);
        near("single process turnaround", 7.0, one.avgTurnaround);

        // Simultaneous arrivals: lower PID first, input order does not matter
        eq("arrival tie -> lower PID", "P1[0-2] P2[2-4]",
                gantt(fcfs.schedule(list(new int[]{2, 0, 2}, new int[]{1, 0, 2}), 0)));

        // Arrival order beats input order and burst length
        eq("arrival order, not input order", "P2[0-5] P1[5-6]",
                gantt(fcfs.schedule(list(new int[]{1, 4, 1}, new int[]{2, 0, 5}), 0)));

        // A process that arrives exactly when the CPU frees up leaves no idle gap
        eq("arrival at completion instant", "P1[0-3] P2[3-5]",
                gantt(fcfs.schedule(list(new int[]{1, 0, 3}, new int[]{2, 3, 2}), 0)));

        // Result rows keep the order the user typed them in, and the input list is untouched
        List<ProcessInfo> input = list(new int[]{3, 4, 2}, new int[]{1, 0, 3}, new int[]{2, 1, 1});
        CpuResult rows = fcfs.schedule(input, 0);
        eq("rows keep input order", "[3, 1, 2]", pids(rows));
        eq("input list not reordered", "3,1,2", input.get(0).pid + "," + input.get(1).pid + "," + input.get(2).pid);
        eq("rows gantt", "P1[0-3] P2[3-4] P3[4-6]", gantt(rows));

        // Sample data used by the Load Sample Data button (includes tie at time 3 and an idle gap)
        CpuResult sample = fcfs.schedule(list(
                new int[]{1, 0, 8}, new int[]{2, 1, 4}, new int[]{3, 2, 9},
                new int[]{4, 3, 5}, new int[]{5, 3, 2}, new int[]{6, 30, 3}), 0);
        eq("sample gantt", "P1[0-8] P2[8-12] P3[12-21] P4[21-26] P5[26-28] I[28-30] P6[30-33]", gantt(sample));
        eq("sample completion", "[8, 12, 21, 26, 28, 33]", completions(sample));
        near("sample avg waiting 58/6", 58.0 / 6, sample.avgWaiting);
        near("sample avg turnaround 89/6", 89.0 / 6, sample.avgTurnaround);
        near("sample avg response 58/6", 58.0 / 6, sample.avgResponse);
        near("sample utilization 31/33", 3100.0 / 33, sample.utilization);
        near("sample throughput 6/33", 6.0 / 33, sample.throughput);

        // Support at least 10 processes (12 used here, all arriving at 0, burst 1)
        List<ProcessInfo> many = new ArrayList<>();
        for (int i = 1; i <= 12; i++) many.add(new ProcessInfo(i, 0, 1, 0));
        CpuResult bulk = fcfs.schedule(many, 0);
        check("serves all 12 processes", bulk.rows.size() == 12 && bulk.totalTime == 12);
        check("12 processes in PID order", gantt(bulk).startsWith("P1[0-1] P2[1-2] P3[2-3] P4[3-4]"));

        // Invalid inputs rejected by the scheduler
        expectIllegal("empty process list", () -> fcfs.schedule(new ArrayList<>(), 0));
        expectIllegal("null process list", () -> fcfs.schedule(null, 0));
        expectIllegal("burst 0", () -> fcfs.schedule(list(new int[]{1, 0, 0}), 0));
        expectIllegal("negative arrival", () -> fcfs.schedule(list(new int[]{1, -1, 2}), 0));
    }

    private static String completions(CpuResult r) {
        List<Integer> l = new ArrayList<>();
        for (CpuResult.Row row : r.rows) l.add(row.completion);
        return l.toString();
    }

    private static String pids(CpuResult r) {
        List<Integer> l = new ArrayList<>();
        for (CpuResult.Row row : r.rows) l.add(row.pid);
        return l.toString();
    }

    private static void validationTests() {
        bad("empty", "");
        bad("letters", "abc");
        bad("decimal", "2.5");
        bad("negative", "-3");
        bad("huge", "99999999999");
        check("valid number", ok("7"));
    }

    private static void expectIllegal(String name, Runnable r) {
        try {
            r.run();
            check(name + " rejected", false);
        } catch (IllegalArgumentException e) {
            check(name + " rejected", true);
        }
    }

    private static boolean ok(String s) {
        try { return Validation.parseInt("x", s, 0, 100) == Integer.parseInt(s); }
        catch (ValidationException e) { return false; }
    }

    private static void bad(String name, String input) {
        try {
            Validation.parseInt("x", input, 0, 9999);
            check("Validation rejects " + name, false);
        } catch (ValidationException e) {
            check("Validation rejects " + name, true);
        }
    }

    private static void eq(String name, String expected, String actual) {
        boolean ok = expected.equals(actual);
        check(name + (ok ? "" : "  expected [" + expected + "] got [" + actual + "]"), ok);
    }

    private static void near(String name, double expected, double actual) {
        check(name + (Math.abs(expected - actual) < 1e-9 ? "" : "  expected " + expected + " got " + actual),
                Math.abs(expected - actual) < 1e-9);
    }

    private static void check(String name, boolean ok) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
    }
}
