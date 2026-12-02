package scheduler.ui;

import scheduler.disk.Direction;

/** Data behind the "Load Sample Data" button (SCAN module only). */
final class Samples {
    private Samples() { }

    static final String DISK_REQUESTS = "98, 183, 37, 122, 14, 124, 65, 67";
    static final int DISK_HEAD = 53;
    static final int DISK_SIZE = 200;
    static final Direction DISK_DIRECTION = Direction.UP;
}
