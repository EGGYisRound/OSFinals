package scheduler.disk;

import java.util.ArrayList;
import java.util.List;

/**
 * SstfDiskScheduler.java
 * Owner: Karl Armand
 *
 * Shortest Seek Time First (SSTF) for the group's shared DiskScheduler interface (scheduler.disk).
 * Same algorithm as the standalone karlSSTF.SSTFGui, with the user interface removed.
 *
 * How it works:
 *  - From the current head position, always serve the pending request that is nearest.
 *  - Ties (equal distance) go to the LOWER cylinder number (project section 4.3).
 *  - Duplicate requests are at distance 0, so they are served consecutively.
 *  - The initial direction is not used.
 *
 * Metrics are derived by DiskResult.Trace, the same way as every other disk algorithm.
 */
public final class SstfDiskScheduler implements DiskScheduler {

    @Override public String getName() { return "SSTF"; }

    @Override public boolean usesDirection() { return false; }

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

        List<Integer> pending = new ArrayList<>(requests);
        DiskResult.Trace trace = new DiskResult.Trace(head, diskSize);
        int current = head;
        while (!pending.isEmpty()) {
            int best = 0;
            for (int i = 1; i < pending.size(); i++) {
                int d = Math.abs(pending.get(i) - current);
                int bd = Math.abs(pending.get(best) - current);
                if (d < bd || (d == bd && pending.get(i) < pending.get(best))) {
                    best = i;
                }
            }
            current = pending.remove(best);
            trace.serve(current);
        }
        return trace.finish();
    }
}
