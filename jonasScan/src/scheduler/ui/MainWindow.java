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

import scheduler.disk.DiskScheduler;
import scheduler.disk.ScanDiskScheduler;

/**
 * Main window of the stand-alone SCAN simulator:
 * a menu (SCAN, About, Exit), the About screen, and the SCAN screen.
 * Owner: Jonas Emmanuel Galiza
 */
public final class MainWindow extends JFrame {
    private static final String COURSE = "ICS26012 - Operating Systems";
    private static final String TITLE = "SCAN Disk Scheduling Simulator";
    private static final String OWNER = "Jonas Emmanuel Galiza";

    private static final String MENU = "menu";
    private static final String ABOUT = "about";
    private static final String SCAN = "scan";

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    public MainWindow() {
        super(TITLE + " - " + COURSE);
        DiskScheduler scan = new ScanDiskScheduler();

        root.add(buildMenu(scan), MENU);
        root.add(buildAbout(), ABOUT);
        root.add(new DiskPanel(scan, this::showMenu), SCAN);

        setContentPane(root);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 620));
        setSize(1150, 760);
        setLocationRelativeTo(null);
        showMenu();
    }

    private void showMenu() { cards.show(root, MENU); }

    private JPanel buildMenu(DiskScheduler scan) {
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

        JPanel disk = new JPanel();
        disk.setLayout(new BoxLayout(disk, BoxLayout.Y_AXIS));
        disk.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Disk Scheduling"),
                BorderFactory.createEmptyBorder(14, 20, 14, 20)));
        JButton scanButton = new JButton(scan.getName());
        scanButton.setFont(scanButton.getFont().deriveFont(15f));
        scanButton.setPreferredSize(new Dimension(300, 52));
        scanButton.addActionListener(e -> cards.show(root, SCAN));
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.add(scanButton);
        wrap.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
        wrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));
        disk.add(wrap);

        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(BorderFactory.createEmptyBorder(0, 250, 0, 250));
        center.add(disk, BorderLayout.NORTH);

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
        page.add(line("Owner: " + OWNER + " - SCAN (elevator disk scheduling)", true));
        page.add(Box.createVerticalStrut(14));
        page.add(line("Conventions: cylinders run 0..N-1 (default N = 200); duplicate requests served consecutively;", false));
        page.add(line("SCAN travels to the physical end of the disk before reversing and serving remaining requests.", false));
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
