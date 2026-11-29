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
import scheduler.cpu.RoundRobinScheduler;

/**
 * Main window of the stand-alone Round Robin simulator:
 * a menu (Round Robin, About, Exit), the About screen, and the Round Robin screen.
 * Owner: Julian Areeson T. Estupa
 */
public final class MainWindow extends JFrame {
    private static final String COURSE = "ICS26012 - Operating Systems";
    private static final String TITLE = "Round Robin CPU Scheduling Simulator";
    private static final String OWNER = "Julian Areeson T. Estupa";

    private static final String MENU = "menu";
    private static final String ABOUT = "about";
    private static final String RR = "rr";

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    public MainWindow() {
        super(TITLE + " - " + COURSE);
        CpuScheduler rr = new RoundRobinScheduler();

        root.add(buildMenu(rr), MENU);
        root.add(buildAbout(), ABOUT);
        root.add(new CpuPanel(rr, this::showMenu), RR);

        setContentPane(root);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 620));
        setSize(1150, 760);
        setLocationRelativeTo(null);
        showMenu();
    }

    private void showMenu() { cards.show(root, MENU); }

    private JPanel buildMenu(CpuScheduler rr) {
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
        JButton rrButton = new JButton(rr.getName());
        rrButton.setFont(rrButton.getFont().deriveFont(15f));
        rrButton.setPreferredSize(new Dimension(300, 52));
        rrButton.addActionListener(e -> cards.show(root, RR));
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.add(rrButton);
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
        page.add(line("Owner: " + OWNER + " - Round Robin (preemptive CPU scheduling)", true));
        page.add(Box.createVerticalStrut(14));
        page.add(line("Conventions: time starts at 0; context switch = 0; ties -> earlier arrival, then lower PID;", false));
        page.add(line("a new arrival and a preempted process entering at the same instant -> new arrival first.", false));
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
