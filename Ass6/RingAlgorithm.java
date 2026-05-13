package Ass6;

import java.util.Scanner;

public class RingAlgorithm {

    public static void main(String[] args) {

        int thisProcessId, numProcesses, failedID;

        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter number of processes: ");
        numProcesses = scanner.nextInt();

        // Validation for current process
        while (true) {

            System.out.print("Enter current process ID (1-" + numProcesses + "): ");
            thisProcessId = scanner.nextInt();

            if (thisProcessId <= 0 || thisProcessId > numProcesses) {
                System.out.println("Invalid Process ID");
            } else {
                break;
            }
        }

        // Validation for failed process
        while (true) {

            System.out.print("Enter failed process ID: ");
            failedID = scanner.nextInt();

            if (failedID <= 0 || failedID > numProcesses) {
                System.out.println("Invalid Failed Process ID");
            } else {
                break;
            }
        }

        // Failed process cannot start election
        if (thisProcessId == failedID) {
            System.out.println("Failed process cannot initiate election.");
            return;
        }

        // Create Ring
        RingProcess[] ring = new RingProcess[numProcesses];

        for (int i = 0; i < numProcesses; i++) {
            ring[i] = new RingProcess(i + 1);
        }

        // Set next process
        for (int i = 0; i < numProcesses; i++) {
            ring[i].setNextProcess(ring[(i + 1) % numProcesses]);
        }

        // Start Election
        ring[thisProcessId - 1].startElection(failedID);

        scanner.close();
    }
}

class RingProcess {

    int processId;
    RingProcess nextProcess;

    public RingProcess(int processId) {
        this.processId = processId;
    }

    public void setNextProcess(RingProcess nextProcess) {
        this.nextProcess = nextProcess;
    }

    public void startElection(int failedID) {

        System.out.println("Process " + processId + " starts election.");

        int maxId = processId;

        RingProcess current = this.nextProcess;

        while (current != this) {

            if (current.processId != failedID) {

                System.out.println(
                        "Election message passed to Process " + current.processId);

                if (current.processId > maxId) {
                    maxId = current.processId;
                }
            }

            current = current.nextProcess;
        }

        System.out.println("Process " + maxId + " becomes new coordinator.");
    }
}