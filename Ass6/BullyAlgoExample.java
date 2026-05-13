// package Ass6;

import java.util.Scanner;

class BullyAlgoExample {

    static int numberOfProcess;
    static int priorities[] = new int[100];
    static int status[] = new int[100];
    static int cord;

    public static void main(String args[]) {

        Scanner sc = new Scanner(System.in);

        try {

            System.out.println("Enter total number of processes:");
            numberOfProcess = sc.nextInt();

            // Input process details
            for (int i = 0; i < numberOfProcess; i++) {

                System.out.println("Enter status of process " + (i + 1) + " (1=Alive, 0=Dead):");
                status[i] = sc.nextInt();

                System.out.println("Enter priority of process " + (i + 1) + ":");
                priorities[i] = sc.nextInt();
            }

            int ele;

            // Validation loop
            while (true) {

                System.out.println("Enter process which will initiate election:");
                ele = sc.nextInt();

                if (ele <= 0 || ele > numberOfProcess) {
                    System.out.println("Invalid process number.");
                }

                else if (status[ele - 1] == 0) {
                    System.out.println("Selected process is dead. Choose active process.");
                }

                else {
                    break;
                }
            }

            // Start election
            electProcess(ele);

            System.out.println("\nFinal Coordinator is Process " + cord);

        } catch (Exception e) {

            System.out.println("Error: " + e.getMessage());

        }

        sc.close();
    }

    // Election method
    static void electProcess(int ele) {

        ele = ele - 1;

        cord = ele + 1;

        for (int i = 0; i < numberOfProcess; i++) {

            // Higher priority process found
            if (priorities[ele] < priorities[i]) {

                System.out.println(
                        "Election message sent from Process "
                                + (ele + 1)
                                + " to Process "
                                + (i + 1));

                // If higher priority process is alive
                if (status[i] == 1) {

                    electProcess(i + 1);
                }
            }
        }
    }
}