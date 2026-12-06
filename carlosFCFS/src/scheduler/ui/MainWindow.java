package scheduler.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

import scheduler.cpu.CpuScheduler;
import scheduler.cpu.FcfsScheduler;

/**
 * Main window of the stand-alone FCFS simulator:
 * a menu (FCFS, About, Exit), the About screen, and the FCFS screen.
 * Owner: Carlos Aldreine Del Rosario
 */
public final class MainWindow extends JFrame {
    private static final String COURSE = "ICS26012 - Operating Systems";
    private static final String TITLE = "FCFS CPU Scheduling Simulator";
    private static final String OWNER = "Carlos Aldreine Del Rosario";

    private static final String MENU = "menu";
    private static final String ABOUT = "about";
    private static final String FCFS = "fcfs";

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    public MainWindow() {
        super(TITLE + " - " + COURSE);
        CpuScheduler fcfs = new FcfsScheduler();

        root.add(buildMenu(fcfs), MENU);
        root.add(buildAbout(), ABOUT);
        root.add(new CpuPanel(fcfs, this::showMenu), FCFS);

        setContentPane(root);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 620));
        setSize(1150, 760);
        setLocationRelativeTo(null);
        showMenu();
    }

    private void showMenu() { cards.show(root, MENU); }

    private JPanel buildMenu(CpuScheduler fcfs) {
        JPanel page = new JPanel(new BorderLayout());
        page.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JLabel title = new JLabel(TITLE, SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 28f));
        JLabel sub = new JLabel(COURSE + "  |  " + OWNER, SwingConstants.CENTER);
        sub.setFont(sub.getFont().deriveFont(14f));
        JPanel head = new JPanel(new GridLayout(2, 1, 0, 6));
        head.add(title);
        head.add(sub);
        head.setBorder(BorderFactory.createEmptyBorder(0, 0, 24, 0));

        JPanel cpu = new JPanel();
        cpu.setLayout(new BoxLayout(cpu, BoxLayout.Y_AXIS));
        cpu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("CPU Scheduling"),
                BorderFactory.createEmptyBorder(14, 20, 14, 20)));
        JButton fcfsButton = new JButton(fcfs.getName());
        fcfsButton.setFont(fcfsButton.getFont().deriveFont(15f));
        fcfsButton.setPreferredSize(new Dimension(300, 52));
        fcfsButton.addActionListener(e -> cards.show(root, FCFS));
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.add(fcfsButton);
        wrap.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
        wrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));
        cpu.add(wrap);

        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(BorderFactory.createEmptyBorder(0, 250, 0, 250));
        center.add(cpu, BorderLayout.NORTH);

        JButton about = new JButton("About");
        about.addActionListener(e -> cards.show(root, ABOUT));
        JButton exit = new JButton("Exit");
        exit.addActionListener(e -> System.exit(0));
        JPanel bottom = new JPanel(new GridLayout(1, 2, 20, 0));
        bottom.setBorder(BorderFactory.createEmptyBorder(24, 200, 0, 200));
        bottom.add(about);
        bottom.add(exit);

        page.add(head, BorderLayout.NORTH);
        page.add(center, BorderLayout.CENTER);
        page.add(bottom, BorderLayout.SOUTH);
        return page;
    }

    private JPanel buildAbout() {
        JPanel page = new JPanel();
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));

        JLabel title = new JLabel("About");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 26f));
        page.add(title);
        page.add(Box.createVerticalStrut(14));
        page.add(line(TITLE, true));
        page.add(line(COURSE + " - Alternative Assessment (1st Sem, AY 2026-2027)", false));
        page.add(Box.createVerticalStrut(14));
        page.add(line("Owner: " + OWNER + " - First-Come First-Served (non-preemptive CPU scheduling)", true));
        page.add(Box.createVerticalStrut(14));
        page.add(line("Conventions: time starts at 0; context switch = 0; ties -> earlier arrival, then lower PID;", false));
        page.add(line("FCFS is non-preemptive: each process runs to completion; idle time appears in the Gantt chart.", false));
        page.add(Box.createVerticalStrut(24));
        JButton back = new JButton("Back to Menu");
        back.addActionListener(e -> showMenu());
        page.add(back);
        return page;
    }

    private JLabel line(String text, boolean bold) {
        JLabel l = new JLabel(text);
        l.setFont(l.getFont().deriveFont(bold ? Font.BOLD : Font.PLAIN, 15f));
        l.setAlignmentX(0f);
        l.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
        return l;
    }
}
