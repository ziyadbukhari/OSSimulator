import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import java.util.List;

public class OSSimulator extends JFrame {
    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel(cardLayout);

    public OSSimulator() {
        setTitle("OS Simulator - PMU");
        setSize(850, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        mainPanel.add(createMenuPanel(), "MENU");
        mainPanel.add(createCPUPanel(), "CPU");
        mainPanel.add(createMemoryPanel(), "MEM");
        mainPanel.add(createPagePanel(), "PAGE");

        add(mainPanel);
        cardLayout.show(mainPanel, "MENU");
    }

    private JPanel createMenuPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(245, 247, 250));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Operating System Simulator", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(title, gbc);

        JButton btnCPU = new JButton("1. CPU Scheduling Algorithms");
        JButton btnMem = new JButton("2. Contiguous Memory Allocation");
        JButton btnPage = new JButton("3. Page Replacement Algorithms");
        JButton btnExit = new JButton("4. Exit");

        Font btnFont = new Font("SansSerif", Font.PLAIN, 16);
        for (JButton b : new JButton[]{btnCPU, btnMem, btnPage, btnExit}) {
            b.setFont(btnFont);
            b.setPreferredSize(new Dimension(320, 45));
        }

        btnCPU.addActionListener(e -> cardLayout.show(mainPanel, "CPU"));
        btnMem.addActionListener(e -> cardLayout.show(mainPanel, "MEM"));
        btnPage.addActionListener(e -> cardLayout.show(mainPanel, "PAGE"));
        btnExit.addActionListener(e -> System.exit(0));

        gbc.gridy = 1; panel.add(btnCPU, gbc);
        gbc.gridy = 2; panel.add(btnMem, gbc);
        gbc.gridy = 3; panel.add(btnPage, gbc);
        gbc.gridy = 4; panel.add(btnExit, gbc);

        return panel;
    }

    // 1. CPU Scheduling Panel
    private JPanel createCPUPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel top = new JPanel(new GridLayout(4, 2, 8, 8));
        String[] algos = {"FCFS", "SJF (Non-Preemptive)", "SJF (Preemptive)", "Round Robin"};
        JComboBox<String> algoBox = new JComboBox<>(algos);
        JTextField atField = new JTextField("0 1 2");
        JTextField btField = new JTextField("5 3 1");
        JTextField qField = new JTextField("2");

        top.add(new JLabel("Select Algorithm:")); top.add(algoBox);
        top.add(new JLabel("Arrival Times (space-separated):")); top.add(atField);
        top.add(new JLabel("Burst Times (> 0, space-separated):")); top.add(btField);
        top.add(new JLabel("Quantum (for Round Robin, > 0):")); top.add(qField);

        DefaultTableModel model = new DefaultTableModel(new String[]{"Process", "AT", "BT", "CT", "TAT", "WT"}, 0);
        JTable table = new JTable(model);

        JTextArea summaryArea = new JTextArea(4, 50);
        summaryArea.setEditable(false);
        summaryArea.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JPanel bottom = new JPanel(new BorderLayout(5, 5));
        bottom.add(new JScrollPane(summaryArea), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel();
        JButton runBtn = new JButton("Run Simulation");
        JButton backBtn = new JButton("Back to Menu");
        btnPanel.add(runBtn);
        btnPanel.add(backBtn);
        bottom.add(btnPanel, BorderLayout.SOUTH);

        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "MENU"));

        runBtn.addActionListener(e -> {
            try {
                int[] arrival = parseIntArray(atField.getText());
                int[] burst = parseIntArray(btField.getText());
                if (arrival.length == 0 || arrival.length != burst.length) {
                    JOptionPane.showMessageDialog(this, "Arrival and Burst counts must match and not be empty.");
                    return;
                }
                for (int b : burst) {
                    if (b <= 0) {
                        JOptionPane.showMessageDialog(this, "All Burst times must be > 0.");
                        return;
                    }
                }
                int algo = algoBox.getSelectedIndex() + 1;
                int quantum = Integer.parseInt(qField.getText().trim());
                if (algo == 4 && quantum <= 0) {
                    JOptionPane.showMessageDialog(this, "Quantum must be > 0.");
                    return;
                }

                int n = arrival.length;
                int[] finish = new int[n], turnaround = new int[n], waiting = new int[n];
                StringBuilder gantt = new StringBuilder("| ");

                if (algo == 1) {
                    boolean[] done = new boolean[n];
                    int completed = 0, time = 0;
                    while (completed < n) {
                        int idx = -1;
                        for (int i = 0; i < n; i++) {
                            if (!done[i] && arrival[i] <= time) {
                                if (idx == -1 || arrival[i] < arrival[idx]) idx = i;
                            }
                        }
                        if (idx == -1) time++;
                        else {
                            int start = time;
                            time += burst[idx];
                            finish[idx] = time;
                            turnaround[idx] = finish[idx] - arrival[idx];
                            waiting[idx] = turnaround[idx] - burst[idx];
                            done[idx] = true;
                            completed++;
                            gantt.append("P").append(idx + 1).append(" (").append(start).append("-").append(time).append(") | ");
                        }
                    }
                } else if (algo == 2) {
                    boolean[] done = new boolean[n];
                    int completed = 0, time = 0;
                    while (completed < n) {
                        int shortest = -1;
                        for (int i = 0; i < n; i++) {
                            if (!done[i] && arrival[i] <= time) {
                                if (shortest == -1 || burst[i] < burst[shortest]) shortest = i;
                            }
                        }
                        if (shortest == -1) time++;
                        else {
                            int start = time;
                            time += burst[shortest];
                            finish[shortest] = time;
                            turnaround[shortest] = finish[shortest] - arrival[shortest];
                            waiting[shortest] = turnaround[shortest] - burst[shortest];
                            done[shortest] = true;
                            completed++;
                            gantt.append("P").append(shortest + 1).append(" (").append(start).append("-").append(time).append(") | ");
                        }
                    }
                } else if (algo == 3) {
                    int[] rem = Arrays.copyOf(burst, n);
                    int completed = 0, time = 0, last = -1, start = 0;
                    while (completed < n) {
                        int shortest = -1;
                        for (int i = 0; i < n; i++) {
                            if (arrival[i] <= time && rem[i] > 0) {
                                if (shortest == -1 || rem[i] < rem[shortest]) shortest = i;
                            }
                        }
                        if (shortest != last) {
                            if (last != -1) gantt.append("P").append(last + 1).append(" (").append(start).append("-").append(time).append(") | ");
                            last = shortest;
                            start = time;
                        }
                        time++;
                        if (shortest != -1) {
                            rem[shortest]--;
                            if (rem[shortest] == 0) {
                                completed++;
                                finish[shortest] = time;
                                turnaround[shortest] = finish[shortest] - arrival[shortest];
                                waiting[shortest] = turnaround[shortest] - burst[shortest];
                            }
                        }
                    }
                    if (last != -1) gantt.append("P").append(last + 1).append(" (").append(start).append("-").append(time).append(") | ");
                } else {
                    int[] rem = Arrays.copyOf(burst, n);
                    Queue<Integer> q = new LinkedList<>();
                    boolean[] visited = new boolean[n];
                    int time = 0, completed = 0;
                    for (int i = 0; i < n; i++) {
                        if (arrival[i] <= time) { q.add(i); visited[i] = true; }
                    }
                    while (completed < n) {
                        if (q.isEmpty()) {
                            time++;
                            for (int i = 0; i < n; i++) {
                                if (arrival[i] <= time && !visited[i]) { q.add(i); visited[i] = true; }
                            }
                            continue;
                        }
                        int curr = q.poll();
                        int run = Math.min(quantum, rem[curr]);
                        int start = time;
                        time += run;
                        rem[curr] -= run;
                        gantt.append("P").append(curr + 1).append(" (").append(start).append("-").append(time).append(") | ");
                        for (int i = 0; i < n; i++) {
                            if (arrival[i] <= time && !visited[i]) { q.add(i); visited[i] = true; }
                        }
                        if (rem[curr] > 0) q.add(curr);
                        else {
                            completed++;
                            finish[curr] = time;
                            turnaround[curr] = finish[curr] - arrival[curr];
                            waiting[curr] = turnaround[curr] - burst[curr];
                        }
                    }
                }

                model.setRowCount(0);
                double totalWT = 0, totalTAT = 0;
                for (int i = 0; i < n; i++) {
                    totalWT += waiting[i];
                    totalTAT += turnaround[i];
                    model.addRow(new Object[]{"P" + (i + 1), arrival[i], burst[i], finish[i], turnaround[i], waiting[i]});
                }
                summaryArea.setText("Gantt Chart: " + gantt + "\n"
                        + String.format("Average Waiting Time = %.2f\n", totalWT / n)
                        + String.format("Average Turnaround Time = %.2f", totalTAT / n));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input. Please enter valid integers.");
            }
        });

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    // 2. Memory Allocation Panel
    private JPanel createMemoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel top = new JPanel(new GridLayout(3, 2, 8, 8));
        JComboBox<String> stratBox = new JComboBox<>(new String[]{"First Fit", "Best Fit", "Worst Fit"});
        JTextField blocksField = new JTextField("100 500 200 300 600");
        JTextField procsField = new JTextField("212 417 112 426");

        top.add(new JLabel("Allocation Strategy:")); top.add(stratBox);
        top.add(new JLabel("Memory Block Sizes (space-separated):")); top.add(blocksField);
        top.add(new JLabel("Process Sizes (space-separated):")); top.add(procsField);

        DefaultTableModel model = new DefaultTableModel(new String[]{"Process", "Process Size", "Allocated Block", "Remaining Space"}, 0);
        JTable table = new JTable(model);

        JPanel btnPanel = new JPanel();
        JButton runBtn = new JButton("Allocate Memory");
        JButton backBtn = new JButton("Back to Menu");
        btnPanel.add(runBtn);
        btnPanel.add(backBtn);

        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "MENU"));

        runBtn.addActionListener(e -> {
            try {
                int[] blocks = parseIntArray(blocksField.getText());
                int[] procs = parseIntArray(procsField.getText());
                int strategy = stratBox.getSelectedIndex() + 1;
                model.setRowCount(0);

                for (int i = 0; i < procs.length; i++) {
                    int chosen = -1;
                    for (int j = 0; j < blocks.length; j++) {
                        if (blocks[j] >= procs[i]) {
                            if (strategy == 1) { chosen = j; break; }
                            else if (strategy == 2 && (chosen == -1 || blocks[j] < blocks[chosen])) chosen = j;
                            else if (strategy == 3 && (chosen == -1 || blocks[j] > blocks[chosen])) chosen = j;
                        }
                    }
                    if (chosen != -1) {
                        blocks[chosen] -= procs[i];
                        model.addRow(new Object[]{"P" + (i + 1), procs[i], "B" + (chosen + 1), blocks[chosen]});
                    } else {
                        model.addRow(new Object[]{"P" + (i + 1), procs[i], "None", "-"});
                    }
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input. Please enter valid positive integers.");
            }
        });

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    // 3. Page Replacement Panel
    private JPanel createPagePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel top = new JPanel(new GridLayout(2, 2, 8, 8));
        JTextField frameField = new JTextField("3");
        JTextField refField = new JTextField("7 0 1 2 0 3 0 4 2 3 0 3 2 1 2 0 1 7 0 1");

        top.add(new JLabel("Number of Frames (> 0):")); top.add(frameField);
        top.add(new JLabel("Page Reference String (space-separated):")); top.add(refField);

        DefaultTableModel model = new DefaultTableModel(new String[]{"Algorithm", "Page Faults", "Page Hits", "Hit Ratio", "Miss Ratio"}, 0);
        JTable table = new JTable(model);

        JPanel btnPanel = new JPanel();
        JButton runBtn = new JButton("Simulate All Algorithms");
        JButton backBtn = new JButton("Back to Menu");
        btnPanel.add(runBtn);
        btnPanel.add(backBtn);

        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "MENU"));

        runBtn.addActionListener(e -> {
            try {
                int frames = Integer.parseInt(frameField.getText().trim());
                int[] pages = parseIntArray(refField.getText());
                if (frames <= 0 || pages.length == 0) {
                    JOptionPane.showMessageDialog(this, "Frames must be > 0 and reference string cannot be empty.");
                    return;
                }
                model.setRowCount(0);
                addPageRow(model, "FIFO", pages.length, runFIFO(frames, pages));
                addPageRow(model, "Optimal", pages.length, runOptimal(frames, pages));
                addPageRow(model, "LRU", pages.length, runLRU(frames, pages));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input. Please enter valid integers.");
            }
        });

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void addPageRow(DefaultTableModel model, String name, int total, int faults) {
        int hits = total - faults;
        double hitRatio = (hits * 100.0) / total;
        double missRatio = (faults * 100.0) / total;
        model.addRow(new Object[]{name, faults, hits, String.format("%.1f%%", hitRatio), String.format("%.1f%%", missRatio)});
    }

    private int runFIFO(int frames, int[] pages) {
        Queue<Integer> q = new LinkedList<>();
        int faults = 0;
        for (int p : pages) {
            if (!q.contains(p)) {
                faults++;
                if (q.size() == frames) q.poll();
                q.add(p);
            }
        }
        return faults;
    }

    private int runOptimal(int frames, int[] pages) {
        List<Integer> memory = new ArrayList<>();
        int faults = 0;
        for (int i = 0; i < pages.length; i++) {
            int p = pages[i];
            if (!memory.contains(p)) {
                faults++;
                if (memory.size() < frames) memory.add(p);
                else {
                    int farthest = -1, replaceIdx = 0;
                    for (int j = 0; j < memory.size(); j++) {
                        int next = Integer.MAX_VALUE;
                        for (int k = i + 1; k < pages.length; k++) {
                            if (pages[k] == memory.get(j)) { next = k; break; }
                        }
                        if (next > farthest) { farthest = next; replaceIdx = j; }
                    }
                    memory.set(replaceIdx, p);
                }
            }
        }
        return faults;
    }

    private int runLRU(int frames, int[] pages) {
        List<Integer> memory = new ArrayList<>();
        int faults = 0;
        for (int p : pages) {
            if (memory.contains(p)) {
                memory.remove(Integer.valueOf(p));
                memory.add(p);
            } else {
                faults++;
                if (memory.size() == frames) memory.remove(0);
                memory.add(p);
            }
        }
        return faults;
    }

    private int[] parseIntArray(String text) {
        String trimmed = text.trim();
        if (trimmed.isEmpty()) return new int[0];
        String[] parts = trimmed.split("\\s+");
        int[] arr = new int[parts.length];
        for (int i = 0; i < parts.length; i++) arr[i] = Integer.parseInt(parts[i]);
        return arr;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new OSSimulator().setVisible(true));
    }
}
