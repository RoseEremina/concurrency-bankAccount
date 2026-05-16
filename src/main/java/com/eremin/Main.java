package com.eremin;

public class Main {
    public static void main(String[] args) {
        Bank bank = new Bank();

        BankAccount account1 = bank.createAccount(2784);
        BankAccount account2 = bank.createAccount(567);
        BankAccount account3 = bank.createAccount(753);

        System.out.println("\nInitial state:");
        System.out.println(account1);
        System.out.println(account2);
        System.out.println(account3);
        System.out.println("Total balance: " + bank.getTotalBalance());

        System.out.println("\n--- Starting parallel operations ---\n");

        Thread transferThread1 = new Thread(() -> {
            try {
                bank.transfer(account1, account2, 200);
                Thread.sleep(10);
                bank.transfer(account2, account3, 150);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Transfer-Thread-1");

        Thread transferThread2 = new Thread(() -> {
            try {
                bank.transfer(account2, account1, 100);
                Thread.sleep(20);
                bank.transfer(account3, account1, 300);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Transfer-Thread-2");

        Thread transferThread3 = new Thread(() -> {
            try {
                bank.transfer(account3, account2, 200);
                Thread.sleep(15);
                bank.transfer(account1, account3, 400);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Transfer-Thread-3");

        Thread depositThread = new Thread(() -> {
            for (int i = 0; i < 5; i++) {
                account1.deposit(50);
                try {
                    Thread.sleep(5);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }, "Deposit-Thread");

        Thread withdrawThread = new Thread(() -> {
            for (int i = 0; i < 3; i++) {
                try {
                    account2.withdraw(30);
                    Thread.sleep(7);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }, "Withdraw-Thread");

        transferThread1.start();
        transferThread2.start();
        transferThread3.start();
        depositThread.start();
        withdrawThread.start();

        try {
            transferThread1.join();
            transferThread2.join();
            transferThread3.join();
            depositThread.join();
            withdrawThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Main thread interrupted");
        }

        System.out.println("\n--- Final state ---");
        System.out.println(account1);
        System.out.println(account2);
        System.out.println(account3);
        System.out.println("Total balance: " + bank.getTotalBalance());

        double expectedTotal = 2784 + 567 + 753 + (5 * 50) - (3 * 30);
        double actualTotal = bank.getTotalBalance();
        System.out.println("Expected total: " + expectedTotal);
        System.out.println("Actual total: " + actualTotal);
        System.out.println("Consistency check: " +
                (Math.abs(expectedTotal - actualTotal) < 0.001 ? "PASSED" : "FAILED"));
    }
}
