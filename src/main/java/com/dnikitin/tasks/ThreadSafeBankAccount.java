package com.dnikitin.tasks;

import java.math.BigDecimal;
import java.util.concurrent.ThreadLocalRandom;

public class ThreadSafeBankAccount {
    private interface BankAccount {
        void deposit(BigDecimal amount);

        boolean withdraw(BigDecimal amount);

        BigDecimal getBalance();
    }

    private static class SafeBankAccount implements BankAccount {
        private BigDecimal balance = BigDecimal.ZERO;
        private final Object lock = new Object();

        @Override
        public void deposit(BigDecimal amount) {

            if (amount.compareTo(BigDecimal.ZERO) < 0) {
                return;
            }

            synchronized (lock) {
                balance = balance.add(amount);
                System.out.println(Thread.currentThread().getName()
                        + " - balance increased: "
                        + balance);
            }
        }

        @Override
        public boolean withdraw(BigDecimal amount) {

            if (amount.compareTo(BigDecimal.ZERO) < 0) {
                return false;
            }

            synchronized (lock) {
                if (amount.compareTo(balance) > 0) {
                    System.out.println(
                            Thread.currentThread().getName()
                                    + " - not enough money. Current balance: "
                                    + balance
                    );
                    return false;
                }

                balance = balance.subtract(amount);
                System.out.println(Thread.currentThread().getName()
                        + " - balance decreased: "
                        + balance);
                return true;
            }
        }

        @Override
        public BigDecimal getBalance() {
            synchronized (lock) {
                return balance;
            }
        }
    }

    private static BigDecimal randomAmount(long maximumCents) {
        long cents = ThreadLocalRandom.current()
                .nextLong(1, maximumCents + 1);

        return BigDecimal.valueOf(cents, 2);
    }

    private static void completeOperation(BankAccount bankAccount) {
        int operation = ThreadLocalRandom.current().nextInt(3);
        switch (operation) {
            case 0 -> System.out.println(
                    Thread.currentThread().getName()
                            + " - current balance: "
                            + bankAccount.getBalance()
            );
            case 1 -> bankAccount.deposit(randomAmount(5_000));
            case 2 -> bankAccount.withdraw(randomAmount(10_000));
        }
    }

    static void main() throws InterruptedException {
        BankAccount bankAccount = new SafeBankAccount();

        Thread[] threads = new Thread[5];
        for (int i = 0; i < 5; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 10; j++) {
                    completeOperation(bankAccount);
                }
            });
            threads[i].start();
        }

        for (Thread thread : threads) {
            thread.join();
        }
        System.out.println(bankAccount.getBalance());
        System.out.println("Main finished");
    }
}
