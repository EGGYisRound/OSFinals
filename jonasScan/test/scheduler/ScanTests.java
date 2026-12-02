package scheduler;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import scheduler.disk.Direction;
import scheduler.disk.DiskResult;
import scheduler.disk.ScanDiskScheduler;
import scheduler.util.Validation;
import scheduler.util.ValidationException;

/**
 * Plain-Java test runner (no external libraries) for the SCAN module.
 * Expected values were solved by hand. Run with: ./build.sh test
 */
public final class ScanTests {
    private static int passed = 0, failed = 0;

    public static void main(String[] args) {
        scanTests();
        validationTests();
        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }

    private static final List<Integer> TEXTBOOK = Arrays.asList(98, 183, 37, 122, 14, 124, 65, 67);

    private static void scanTests() {
        ScanDiskScheduler scan = new ScanDiskScheduler();

        // Textbook set, head 53, disk size 200, moving UP (toward cylinder 199)
        DiskResult up = scan.schedule(TEXTBOOK, 53, 200, Direction.UP);
        eq("textbook UP order", "[65, 67, 98, 122, 124, 183, 37, 14]", up.serviceOrder.toString());
        eq("textbook UP path", "[53, 65, 67, 98, 122, 124, 183, 199, 37, 14]", up.path().toString());
        eq("textbook UP total", "331", String.valueOf(up.totalMovement));
        near("textbook UP avg seek (331/8)", 331.0 / 8, up.averageSeek);

        // Textbook set, head 53, disk size 200, moving DOWN (toward cylinder 0)
        DiskResult down = scan.schedule(TEXTBOOK, 53, 200, Direction.DOWN);
        eq("textbook DOWN order", "[37, 14, 65, 67, 98, 122, 124, 183]", down.serviceOrder.toString());
        eq("textbook DOWN path", "[53, 37, 14, 0, 65, 67, 98, 122, 124, 183]", down.path().toString());
        eq("textbook DOWN total", "236", String.valueOf(down.totalMovement));
        near("textbook DOWN avg seek (236/8)", 236.0 / 8, down.averageSeek);

        // Single request behind the head
        DiskResult single = scan.schedule(Arrays.asList(10), 50, 200, Direction.UP);
        eq("single request path", "[50, 199, 10]", single.path().toString());
        eq("single request total", "338", String.valueOf(single.totalMovement));

        // Duplicate requests, including one equal to the initial head position
        DiskResult dupAtHead = scan.schedule(Arrays.asList(50, 50, 70), 50, 100, Direction.UP);
        eq("duplicate at head order", "[50, 50, 70]", dupAtHead.serviceOrder.toString());
        eq("duplicate at head path", "[50, 50, 50, 70, 99]", dupAtHead.path().toString());
        eq("duplicate at head total", "49", String.valueOf(dupAtHead.totalMovement));

        // Duplicate requests not on head
        DiskResult dup = scan.schedule(Arrays.asList(20, 20, 5), 10, 50, Direction.UP);
        eq("duplicates order", "[20, 20, 5]", dup.serviceOrder.toString());
        eq("duplicates total", "83", String.valueOf(dup.totalMovement));

        // Head starts at a boundary (0 moving DOWN, and 199 moving UP)
        DiskResult atZero = scan.schedule(Arrays.asList(10, 20), 0, 100, Direction.DOWN);
        eq("head at 0 DOWN path", "[0, 10, 20]", atZero.path().toString());
        eq("head at 0 DOWN total", "20", String.valueOf(atZero.totalMovement));

        DiskResult atEnd = scan.schedule(Arrays.asList(10, 20), 199, 200, Direction.UP);
        eq("head at 199 UP path", "[199, 20, 10]", atEnd.path().toString());
        eq("head at 199 UP total", "189", String.valueOf(atEnd.totalMovement));

        // All requests ahead, none behind
        DiskResult allAhead = scan.schedule(Arrays.asList(20, 30), 10, 100, Direction.UP);
        eq("all requests ahead path", "[10, 20, 30, 99]", allAhead.path().toString());
        eq("all requests ahead total", "89", String.valueOf(allAhead.totalMovement));

        // Request sits directly on the last cylinder (no duplicate boundary step)
        DiskResult onLast = scan.schedule(Arrays.asList(199, 5), 100, 200, Direction.UP);
        eq("request on last cylinder path", "[100, 199, 5]", onLast.path().toString());
        eq("request on last cylinder total", "293", String.valueOf(onLast.totalMovement));

        // Support at least 20 requests
        List<Integer> many = new ArrayList<>();
        for (int i = 0; i < 25; i++) many.add((i * 37) % 200);
        DiskResult bulk = scan.schedule(many, 100, 200, Direction.UP);
        check("serves all 25 requests", bulk.serviceOrder.size() == 25);

        // Invalid inputs rejected by scheduler
        expectIllegal("out-of-range request", () -> scan.schedule(Arrays.asList(250), 10, 200, Direction.UP));
        expectIllegal("out-of-range head", () -> scan.schedule(Arrays.asList(10), 200, 200, Direction.UP));
        expectIllegal("disk size < 2", () -> scan.schedule(Arrays.asList(0), 0, 1, Direction.UP));
        expectIllegal("empty request list", () -> scan.schedule(new ArrayList<>(), 10, 200, Direction.UP));
    }

    private static void validationTests() {
        badInt("empty", "");
        badInt("letters", "abc");
        badInt("decimal", "2.5");
        badInt("negative", "-3");
        badInt("huge", "99999999999");
        check("valid number", okInt("7"));

        badQueue("empty queue", "");
        badQueue("queue out of range", "1 2 300");
        badQueue("queue non-numeric", "1, x, 3");
        try {
            eq("queue parse", "[98, 183, 37]", Validation.parseRequests("98, 183;37", 200).toString());
        } catch (ValidationException e) {
            check("queue parse", false);
        }
    }

    private static void expectIllegal(String name, Runnable r) {
        try {
            r.run();
            check(name + " rejected", false);
        } catch (IllegalArgumentException e) {
            check(name + " rejected", true);
        }
    }

    private static boolean okInt(String s) {
        try { return Validation.parseInt("x", s, 0, 100) == Integer.parseInt(s); }
        catch (ValidationException e) { return false; }
    }

    private static void badInt(String name, String input) {
        try {
            Validation.parseInt("x", input, 0, 9999);
            check("Validation rejects " + name, false);
        } catch (ValidationException e) {
            check("Validation rejects " + name, true);
        }
    }

    private static void badQueue(String name, String input) {
        try {
            Validation.parseRequests(input, 200);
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
