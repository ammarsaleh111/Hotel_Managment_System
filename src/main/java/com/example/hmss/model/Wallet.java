package com.example.hmss.model;
import java.io.Serializable;
public class Wallet implements Serializable {
    private double balance;

    public Wallet(double initialBalance) {
        this.balance = initialBalance;
    }

    public void deposit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Deposit amount must be positive.");
        this.balance += amount;
    }

    public void withdraw(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Withdrawal amount must be positive.");
        if (this.balance < amount) throw new IllegalStateException("Insufficient funds.");
        this.balance -= amount;
    }

    public double getBalance() { return balance; }

    @Override
    public String toString() {
        return "Wallet{balance=" + String.format("%.2f", balance) + "}";
    }
}
