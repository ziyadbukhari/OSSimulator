import java.util.*;

public class OSSimulator {
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== OS Simulator Menu ===");
            System.out.println("1. CPU Scheduling");
            System.out.println("2. Contiguous Memory Allocation");
            System.out.println("3. Page Replacement");
            System.out.println("4. Exit");
            System.out.print("Choose: ");
            int choice = readInt(1, 4);
            if (choice == 1) cpuScheduling();
            else if (choice == 2) memoryAllocation();
            else if (choice == 3) pageReplacement();
            else break;
        }
    }

    static int readInt(int min, int max) {
        while (true) {
            if (!sc.hasNextInt()) {
                System.out.print("Invalid input. Enter a valid integer: ");
                sc.next();
                continue;
            }
            int val = sc.nextInt();
            if (val < min || val > max) {
                System.out.print("Out of range (" + min + " to " + max + "). Try again: ");
                continue;
            }
            return val;
        }
    }

    static void cpuScheduling() {
        System.out.println("\n1. FCFS | 2. SJF Non-Preemptive | 3. SJF Preemptive | 4. Round Robin");
        System.out.print("Algorithm: ");
        int algo = readInt(1, 4);
        System.out.print("Number of processes: ");
        int n = readInt(1, 50);

        int[] at = new int[n], bt = new int[n], ct = new int[n], tat = new int[n], wt = new int[n], rem = new int[n];
        for (int i = 0; i < n; i++) {
            System.out.print("P" + (i + 1) + " Arrival Time: ");
            at[i] = readInt(0, 100000);
            System.out.print("P" + (i + 1) + " Burst Time (> 0): ");
            bt[i] = readInt(1, 100000);
            rem[i] = bt[i];
        }

        int quantum = 1;
        if (algo == 4) {
            System.out.print("Quantum (> 0): ");
            quantum = readInt(1, 100000);
        }

        List<String> gantt = new ArrayList<>();
        int time = 0, done = 0;
        String lastP = "";
        int startSeg = 0;

        if (algo == 1 || algo == 2) {
            boolean[] vis = new boolean[n];
            while (done < n) {
                int idx = -1;
                for (int i = 0; i < n; i++) {
                    if (!vis[i] && at[i] <= time) {
                        if (idx == -1) idx = i;
                        else if (algo == 1 && (at[i] < at[idx] || (at[i] == at[idx] && i < idx))) idx = i;
                        else if (algo == 2 && (bt[i] < bt[idx] || (bt[i] == bt[idx] && at[i] < at[idx]))) idx = i;
                    }
                }
                if (idx == -1) { time++; continue; }
                int s = time;
                time += bt[idx];
                ct[idx] = time;
                tat[idx] = ct[idx] - at[idx];
                wt[idx] = tat[idx] - bt[idx];
                vis[idx] = true;
                done++;
                gantt.add("P" + (idx + 1) + " (" + s + "-" + time + ")");
            }
        } else if (algo == 3) {
            while (done < n) {
                int idx = -1;
                for (int i = 0; i < n; i++) {
                    if (at[i] <= time && rem[i] > 0) {
                        if (idx == -1 || rem[i] < rem[idx] || (rem[i] == rem[idx] && at[i] < at[idx])) idx = i;
                    }
                }
                if (idx == -1) {
                    if (!lastP.isEmpty()) { gantt.add(lastP + " (" + startSeg + "-" + time + ")"); lastP = ""; }
                    time++;
                    continue;
                }
                String curP = "P" + (idx + 1);
                if (!curP.equals(lastP)) {
                    if (!lastP.isEmpty()) gantt.add(lastP + " (" + startSeg + "-" + time + ")");
                    lastP = curP;
                    startSeg = time;
                }
                rem[idx]--;
                time++;
                if (rem[idx] == 0) {
                    ct[idx] = time;
                    tat[idx] = ct[idx] - at[idx];
                    wt[idx] = tat[idx] - bt[idx];
                    done++;
                }
            }
            if (!lastP.isEmpty()) gantt.add(lastP + " (" + startSeg + "-" + time + ")");
        } else {
            Queue<Integer> q = new LinkedList<>();
            boolean[] added = new boolean[n];
            for (int i = 0; i < n; i++) if (at[i] == 0) { q.add(i); added[i] = true; }
            while (done < n) {
                if (q.isEmpty()) {
                    time++;
                    for (int i = 0; i < n; i++) if (!added[i] && at[i] <= time) { q.add(i); added[i] = true; }
                    continue;
                }
                int idx = q.poll();
                int s = time;
                int run = Math.min(quantum, rem[idx]);
                time += run;
                rem[idx] -= run;
                gantt.add("P" + (idx + 1) + " (" + s + "-" + time + ")");
                for (int i = 0; i < n; i++) if (!added[i] && at[i] <= time) { q.add(i); added[i] = true; }
                if (rem[idx] > 0) q.add(idx);
                else {
                    ct[idx] = time;
                    tat[idx] = ct[idx] - at[idx];
                    wt[idx] = tat[idx] - bt[idx];
                    done++;
                }
            }
        }

        double sumWT = 0, sumTAT = 0;
        System.out.println("\nProcess AT  BT  CT  TAT WT");
        for (int i = 0; i < n; i++) {
            sumWT += wt[i];
            sumTAT += tat[i];
            System.out.printf("P%-2d %-3d %-3d %-3d %-3d %-3d%n", (i + 1), at[i], bt[i], ct[i], tat[i], wt[i]);
        }
        System.out.println("Gantt Chart: | " + String.join(" | ", gantt) + " |");
        System.out.println("Avg WT: " + (sumWT / n) + " | Avg TAT: " + (sumTAT / n));
    }

    static void memoryAllocation() {
        System.out.println("\n1. First Fit | 2. Best Fit | 3. Worst Fit");
        System.out.print("Strategy: ");
        int strat = readInt(1, 3);
        System.out.print("Number of blocks: ");
        int bCount = readInt(1, 100);
        int[] blocks = new int[bCount];
        for (int i = 0; i < bCount; i++) {
            System.out.print("Block " + (i + 1) + " size: ");
            blocks[i] = readInt(1, 1000000);
        }
        System.out.print("Number of processes: ");
        int pCount = readInt(1, 100);
        int[] procs = new int[pCount];
        for (int i = 0; i < pCount; i++) {
            System.out.print("P" + (i + 1) + " size: ");
            procs[i] = readInt(1, 1000000);
        }

        System.out.println("\nProcess Size  Block  Remaining");
        for (int i = 0; i < pCount; i++) {
            int chosen = -1;
            for (int j = 0; j < bCount; j++) {
                if (blocks[j] >= procs[i]) {
                    if (chosen == -1) chosen = j;
                    else if (strat == 2 && blocks[j] < blocks[chosen]) chosen = j;
                    else if (strat == 3 && blocks[j] > blocks[chosen]) chosen = j;
                }
            }
            if (chosen != -1) {
                blocks[chosen] -= procs[i];
                System.out.printf("P%-2d %-7d B%-5d %-5d%n", (i + 1), procs[i], (chosen + 1), blocks[chosen]);
            } else {
                System.out.printf("P%-2d %-7d None   -%n", (i + 1), procs[i]);
            }
        }
    }

    static void pageReplacement() {
        System.out.print("\nFrame size: ");
        int frames = readInt(1, 50);
        System.out.print("Number of references: ");
        int n = readInt(1, 500);
        int[] ref = new int[n];
        System.out.print("Reference string: ");
        for (int i = 0; i < n; i++) {
            while (!sc.hasNextInt()) sc.next();
            ref[i] = sc.nextInt();
        }

        int fifoFaults = simFIFO(ref, frames);
        int optFaults = simOptimal(ref, frames);
        int lruFaults = simLRU(ref, frames);

        System.out.println("\nAlgo    Faults  Hits  Hit%    Miss%");
        printPRRow("FIFO", fifoFaults, n);
        printPRRow("Optimal", optFaults, n);
        printPRRow("LRU", lruFaults, n);
    }

    static void printPRRow(String name, int faults, int total) {
        int hits = total - faults;
        double hitPct = (hits * 100.0) / total;
        double missPct = (faults * 100.0) / total;
        System.out.printf("%-7s %-7d %-5d %-6.1f%% %-6.1f%%%n", name, faults, hits, hitPct, missPct);
    }

    static int simFIFO(int[] ref, int frames) {
        List<Integer> mem = new ArrayList<>();
        int faults = 0;
        for (int p : ref) {
            if (!mem.contains(p)) {
                faults++;
                if (mem.size() == frames) mem.remove(0);
                mem.add(p);
            }
        }
        return faults;
    }

    static int simOptimal(int[] ref, int frames) {
        List<Integer> mem = new ArrayList<>();
        int faults = 0;
        for (int i = 0; i < ref.length; i++) {
            int p = ref[i];
            if (!mem.contains(p)) {
                faults++;
                if (mem.size() < frames) mem.add(p);
                else {
                    int farthest = -1, victimIdx = 0;
                    for (int f = 0; f < mem.size(); f++) {
                        int nextUse = Integer.MAX_VALUE;
                        for (int k = i + 1; k < ref.length; k++) {
                            if (ref[k] == mem.get(f)) { nextUse = k; break; }
                        }
                        if (nextUse > farthest) { farthest = nextUse; victimIdx = f; }
                    }
                    mem.set(victimIdx, p);
                }
            }
        }
        return faults;
    }

    static int simLRU(int[] ref, int frames) {
        List<Integer> mem = new ArrayList<>();
        int faults = 0;
        for (int p : ref) {
            if (mem.contains(p)) {
                mem.remove((Integer) p);
                mem.add(p);
            } else {
                faults++;
                if (mem.size() == frames) mem.remove(0);
                mem.add(p);
            }
        }
        return faults;
    }
}