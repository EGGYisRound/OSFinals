package scheduler;

import java.util.ArrayList;
import java.util.List;

import scheduler.cpu.CpuResult;
import scheduler.cpu.ProcessInfo;
import scheduler.cpu.RoundRobinScheduler;
import scheduler.util.Validation;
import scheduler.util.ValidationException;

/**
 * Plain-Java test runner (no external libraries) for the Round Robin module.
 * Expected values were solved by hand. Run with: ./build.sh test
 */
public final class RoundRobinTests {
    private static int passed = 0, failed = 0;

    public static void main(String[] args) {
        rrTests();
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

    private static void rrTests() {
        RoundRobinScheduler rr = new RoundRobinScheduler();

        // Classic: P1 24, P2 3, P3 3, all arrive at 0, q = 4
        CpuResult a = rr.schedule(list(new int[]{1, 0, 24}, new int[]{2, 0, 3}, new int[]{3, 0, 3}), 4);
        eq("gantt (classic)", "P1[0-4] P2[4-7] P3[7-10] P1[10-30]", gantt(a));
        near("avg waiting (6+4+7)/3", 17.0 / 3, a.avgWaiting);
        near("avg turnaround (30+7+10)/3", 47.0 / 3, a.avgTurnaround);
        near("avg response (0+4+7)/3", 11.0 / 3, a.avgResponse);
        near("utilization", 100.0, a.utilization);
        near("throughput 3/30", 0.1, a.throughput);

        // Tie rule: new arrival queued BEFORE the preempted process
        eq("same-instant tie", "P1[0-2] P2[2-4] P1[4-6]",
                gantt(rr.schedule(list(new int[]{1, 0, 4}, new int[]{2, 2, 2}), 2)));

        // Idle time appears in the Gantt chart
        CpuResult idle = rr.schedule(list(new int[]{1, 0, 2}, new int[]{2, 5, 2}), 3);
        eq("idle gap", "P1[0-2] I[2-5] P2[5-7]", gantt(idle));
        near("utilization with idle 4/7", 400.0 / 7, idle.utilization);

        // Single process, quantum larger than burst, quantum 1
        eq("single process", "P1[0-7]", gantt(rr.schedule(list(new int[]{1, 0, 7}), 3)));
        eq("quantum > burst", "P1[0-2] P2[2-5]", gantt(rr.schedule(list(new int[]{1, 0, 2}, new int[]{2, 0, 3}), 10)));
        eq("quantum 1", "P1[0-1] P2[1-2] P1[2-3] P2[3-4] P1[4-5]",
                gantt(rr.schedule(list(new int[]{1, 0, 3}, new int[]{2, 0, 2}), 1)));

        // Tie on arrival: lower PID first, input order does not matter
        eq("arrival tie -> lower PID", "P1[0-2] P2[2-4]", gantt(rr.schedule(list(new int[]{2, 0, 2}, new int[]{1, 0, 2}), 2)));

        // Late first arrival: leading idle
        eq("starts idle", "I[0-3] P1[3-5]", gantt(rr.schedule(list(new int[]{1, 3, 2}), 2)));

        // Textbook set, q = 3 (hand solved)
        CpuResult t = rr.schedule(list(new int[]{1, 0, 8}, new int[]{2, 1, 4}, new int[]{3, 2, 9}, new int[]{4, 3, 5}), 3);
        eq("textbook q=3 gantt",
                "P1[0-3] P2[3-6] P3[6-9] P4[9-12] P1[12-15] P2[15-16] P3[16-19] P4[19-21] P1[21-23] P3[23-26]", gantt(t));

        // Invalid quantum
        try {
            rr.schedule(list(new int[]{1, 0, 1}), 0);
            check("quantum 0 rejected", false);
        } catch (IllegalArgumentException e) {
            check("quantum 0 rejected", true);
        }
    }

    private static void validationTests() {
        bad("empty", "");
        bad("letters", "abc");
        bad("decimal", "2.5");
        bad("negative", "-3");
        bad("huge", "99999999999");
        check("valid number", ok("7"));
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
