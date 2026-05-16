package com.eremin;

import lombok.Getter;
import java.util.concurrent.locks.ReentrantLock;

public class BankAccount {
    @Getter
    private final int accountNumber;
    private double balance;
    @Getter
    private final ReentrantLock lock;

    public BankAccount(int accountNumber, double initialBalance) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative");
        }

        this.accountNumber = accountNumber;
        this.balance = initialBalance;
        this.lock = new ReentrantLock();
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }

        lock.lock();
        try {
            balance += amount;
            System.out.println(Thread.currentThread().getName() +
                    " deposited " + amount +
                    " to account " + accountNumber +
                    " (new balance: " + balance + ")");
        } finally {
            lock.unlock();
        }
    }

    public void withdraw(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }

        lock.lock();
        try {
            if (balance < amount) {
                throw new IllegalStateException("Insufficient funds in account " +
                        accountNumber +
                        " (balance: " + balance +
                        ", required: " + amount + ")");
            }
            balance -= amount;
            System.out.println(Thread.currentThread().getName() +
                    " withdrew " + amount +
                    " from account " + accountNumber +
                    " (new balance: " + balance + ")");
        } finally {
            lock.unlock();
        }
    }

    public double getBalance() {
        lock.lock();
        try {
            return balance;
        } finally {
            lock.unlock();
        }
    }

    void addToBalance(double amount) {
        balance += amount;
    }

    @Override
    public String toString() {
        return "Account " + accountNumber + " (balance: " + getBalance() + ")";
    }
}
