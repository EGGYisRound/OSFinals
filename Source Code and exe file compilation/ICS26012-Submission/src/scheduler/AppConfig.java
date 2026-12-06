package scheduler;

import java.util.Arrays;
import java.util.List;

import scheduler.cpu.CpuScheduler;
import scheduler.cpu.FcfsScheduler;
import scheduler.cpu.RoundRobinScheduler;
import scheduler.disk.DiskScheduler;
import scheduler.disk.ScanDiskScheduler;
import scheduler.disk.SstfDiskScheduler;

/** Group details and the four integrated algorithms (2 CPU + 2 disk). */
public final class AppConfig {
    public static final String COURSE = "ICS26012 - Operating Systems";
    public static final String TITLE = "CPU and Disk Scheduling Simulator";

    private static final List<String> MEMBERS = Arrays.asList(
        "Carlos Aldreine Del Rosario - First-Come First-Served (FCFS), CPU non-preemptive",
        "Julian Areeson Estupa - Round Robin (RR), CPU preemptive",
        "Jonas Emmanuel Galiza - SCAN, disk",
        "Karl Armand Dela Torre - Shortest Seek Time First (SSTF), disk");

    private final List<CpuScheduler> cpu =
        Arrays.<CpuScheduler>asList(new FcfsScheduler(), new RoundRobinScheduler());
    private final List<DiskScheduler> disk =
        Arrays.<DiskScheduler>asList(new SstfDiskScheduler(), new ScanDiskScheduler());

    public static AppConfig load() { return new AppConfig(); }

    public String group() { return "3ITG"; }
    public List<String> members() { return MEMBERS; }
    public List<CpuScheduler> cpuAlgorithms() { return cpu; }
    public List<DiskScheduler> diskAlgorithms() { return disk; }
}
