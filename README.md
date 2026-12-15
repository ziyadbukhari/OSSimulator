 OS Simulator

A simple Java program for our Operating Systems course project.

the version submitted in the report it didn't include the GUI but this one do 

It has three parts:

1. **CPU Scheduling**: FCFS, SJF (non-preemptive), SJF (preemptive), Round Robin
2. **Memory Allocation**: First Fit, Best Fit, Worst Fit
3. **Page Replacement**: FIFO, Optimal, LRU

How to run

You need Java installed. Then run:

```
javac OSSimulator.java
java OSSimulator
```

 How to use

The program shows a menu. Type a number and press Enter, then answer the questions on the screen.

```
1. CPU Scheduling
2. Contiguous Memory Allocation
3. Page Replacement
4. Exit
```

 **CPU Scheduling:** enter the arrival time and burst time of each process. The program prints a table, a Gantt chart, and the averages.
 **Memory Allocation:** enter the block sizes and process sizes. The program shows which block each process used.
 **Page Replacement:** enter the frames and the pages. The program shows faults and hits for FIFO, Optimal, and LRU.

If you type a wrong value (like a letter), the program asks again.

 Limits

 It shows only the final result, not step by step.
 It does not count the time of context switches.

 Team

Ziyad Bukhari, Mohammad Alzaher, Nawaf j Alzahrani, Hasan T. Alkhamees

Instructor: Dr. Rami Mustafa
