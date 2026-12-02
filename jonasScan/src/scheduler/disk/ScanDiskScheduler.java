package scheduler.disk;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * ScanDiskScheduler.java
 * Owner: Jonas Emmanuel Galiza
 *
 * SCAN (elevator) disk scheduling for the group's shared DiskScheduler interface (scheduler.disk).
 *
 * How it works:
 *  - Starting from the initial head position, the head sweeps in its initial direction
 *    (UP toward N-1 or DOWN toward 0), serving every pending request along the way.
 *  - After serving the last request in that direction, the head continues all the way
 *    to the physical end of the disk (cylinder N-1 for UP, cylinder 0 for DOWN) if it
 *    is not already there.
 *  - The head then reverses direction and serves all remaining requests behind the
 *    starting head position, stopping at the final request.
 *
 * Conventions (project section 4.3):
 *  - Cylinders run from 0 to N-1 (default N = 200).
 *  - Head movement is the sum of |differences| between successive head positions,
 *    starting from the initial head position (including travel to the disk end).
 *  - A request on the head's own cylinder is served first (zero movement), and
 *    duplicate requests are served consecutively (zero movement).
 *
 * Metrics (total head movement, average seek distance, path) are NOT computed here.
 * DiskResult.Trace derives them from the recorded steps, so every disk algorithm
 * calculates them the same way.
 */
public final class ScanDiskScheduler implements DiskScheduler {

    @Override public String getName() { return "SCAN"; }

    @Override public boolean usesDirection() { return true; }

    @Override
    public DiskResult schedule(List<Integer> requests, int head, int diskSize, Direction direction) {
        if (diskSize < 2) {
            throw new IllegalArgumentException("Disk size must be at least 2 cylinders.");
        }
        if (head < 0 || head >= diskSize) {
            throw new IllegalArgumentException("Initial head must be between 0 and " + (diskSize - 1) + ".");
        }
        if (requests == null || requests.isEmpty()) {
            throw new IllegalArgumentException("Enter at least one request.");
        }
        for (int r : requests) {
            if (r < 0 || r >= diskSize) {
                throw new IllegalArgumentException("Request " + r + " is outside 0.." + (diskSize - 1) + ".");
            }
        }

        Direction dir = direction == null ? Direction.UP : direction;
        List<Integer> firstSweep = forward(requests, head, dir);
        List<Integer> secondSweep = backward(requests, head, dir);

        DiskResult.Trace trace = new DiskResult.Trace(head, diskSize);
        for (int r : firstSweep) {
            trace.serve(r);
        }
        // SCAN always travels to the physical end of the disk before reversing.
        trace.reachEnd(endOf(dir, diskSize));
        for (int r : secondSweep) {
            trace.serve(r);
        }
        return trace.finish();
    }

    /**
     * Requests met on the first sweep in {@code dir}: those at or ahead of the head,
     * ordered nearest-first. A request on the head's own cylinder is served first
     * with zero movement; duplicates stay adjacent.
     */
    private static List<Integer> forward(List<Integer> reqs, int head, Direction dir) {
        List<Integer> out = new ArrayList<>();
        for (int r : reqs) {
            if (dir == Direction.UP ? r >= head : r <= head) {
                out.add(r);
            }
        }
        Collections.sort(out);
        if (dir == Direction.DOWN) {
            Collections.reverse(out);
        }
        return out;
    }

    /**
     * Requests behind the starting head position, served after the head reverses at
     * the physical disk end, ordered nearest to that end first.
     */
    private static List<Integer> backward(List<Integer> reqs, int head, Direction dir) {
        List<Integer> out = new ArrayList<>();
        for (int r : reqs) {
            if (dir == Direction.UP ? r < head : r > head) {
                out.add(r);
            }
        }
        Collections.sort(out);
        if (dir == Direction.UP) {
            Collections.reverse(out);
        }
        return out;
    }

    /** Physical end cylinder reached at the end of the first sweep. */
    private static int endOf(Direction dir, int diskSize) {
        return dir == Direction.UP ? diskSize - 1 : 0;
    }
}
