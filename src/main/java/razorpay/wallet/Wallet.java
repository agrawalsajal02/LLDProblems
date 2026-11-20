package razorpay.wallet;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

/** A single user's wallet — balance + ordered transaction history, thread-safe. */
public class Wallet {
    private final String ownerId;
    private final ReentrantLock lock = new ReentrantLock();
    private final AtomicInteger txnSequence = new AtomicInteger(1);
    private final List<Transaction> history = new CopyOnWriteArrayList<>();
    private BigDecimal balance;

    public Wallet(String ownerId, BigDecimal openingBalance) {
        this.ownerId = ownerId;
        this.balance = openingBalance == null ? BigDecimal.ZERO : openingBalance;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public BigDecimal getBalance() {
        lock.lock();
        try {
            return balance;
        } finally {
            lock.unlock();
        }
    }

    public Transaction credit(BigDecimal amount, String reference) {
        requirePositive(amount);
        lock.lock();
        try {
            balance = balance.add(amount);
            Transaction txn = new Transaction(nextTxnId(), TransactionType.CREDIT, amount, balance, reference);
            history.add(txn);
            return txn;
        } finally {
            lock.unlock();
        }
    }

    public Transaction debit(BigDecimal amount, String reference) {
        requirePositive(amount);
        lock.lock();
        try {
            if (balance.compareTo(amount) < 0) {
                throw new InsufficientBalanceException(
                        "Wallet " + ownerId + " has " + balance + " but debit of " + amount + " was requested");
            }
            balance = balance.subtract(amount);
            Transaction txn = new Transaction(nextTxnId(), TransactionType.DEBIT, amount, balance, reference);
            history.add(txn);
            return txn;
        } finally {
            lock.unlock();
        }
    }

    public List<Transaction> history() {
        return Collections.unmodifiableList(history);
    }

    private String nextTxnId() {
        return "TXN-" + ownerId + "-" + txnSequence.getAndIncrement();
    }

    private static void requirePositive(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be a positive value");
        }
    }
}
