package com.eremin;

import java.util.ArrayList;
import java.util.List;

public class Bank {
    private final List<BankAccount> accounts;
    private int nextAccountNumber;
    private final Object accountsLock;

    public Bank() {
        this.accounts = new ArrayList<>();
        this.nextAccountNumber = 1;
        this.accountsLock = new Object();
    }

    public BankAccount createAccount(double initialBalance) {
        synchronized (accountsLock) {
            BankAccount account = new BankAccount(nextAccountNumber++, initialBalance);
            accounts.add(account);
            System.out.println("Created " + account);
            return account;
        }
    }

    public void transfer(BankAccount fromAccount, BankAccount toAccount, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive");
        }

        if (fromAccount == toAccount) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }

        validateAccount(fromAccount);
        validateAccount(toAccount);

        BankAccount firstLock, secondLock;

        if (fromAccount.getAccountNumber() < toAccount.getAccountNumber()) {
            firstLock = fromAccount;
            secondLock = toAccount;
        } else {
            firstLock = toAccount;
            secondLock = fromAccount;
        }

        firstLock.getLock().lock();
        try {
            secondLock.getLock().lock();
            try {
                // Проверяем достаточно ли средств
                if (fromAccount.getBalance() < amount) {
                    throw new IllegalStateException(
                            "Transfer failed: insufficient funds in account " +
                                    fromAccount.getAccountNumber() +
                                    " (balance: " + fromAccount.getBalance() +
                                    ", required: " + amount + ")"
                    );
                }

                fromAccount.addToBalance(-amount);
                toAccount.addToBalance(amount);

                System.out.println(Thread.currentThread().getName() +
                        " transferred " + amount +
                        " from account " + fromAccount.getAccountNumber() +
                        " to account " + toAccount.getAccountNumber() +
                        " [from: " + fromAccount.getBalance() +
                        ", to: " + toAccount.getBalance() + "]");

            } finally {
                secondLock.getLock().unlock();
            }
        } finally {
            firstLock.getLock().unlock();
        }
    }

    public double getTotalBalance() {
        synchronized (accountsLock) {
            double total = 0;
            for (BankAccount account : accounts) {
                total += account.getBalance();
            }
            return total;
        }
    }

    public List<BankAccount> getAccounts() {
        synchronized (accountsLock) {
            return new ArrayList<>(accounts);
        }
    }

    private void validateAccount(BankAccount account) {
        synchronized (accountsLock) {
            if (!accounts.contains(account)) {
                throw new IllegalArgumentException(
                        "Account " + account.getAccountNumber() + " does not belong to this bank"
                );
            }
        }
    }
}
