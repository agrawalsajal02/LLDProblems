package razorpay.wallet;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Owns wallet creation and cross-wallet operations such as transfers. */
public class WalletService {
    private final Map<String, Wallet> wallets = new ConcurrentHashMap<>();

    public Wallet createWallet(String userId) {
        return wallets.computeIfAbsent(userId, id -> new Wallet(id, BigDecimal.ZERO));
    }

    public Wallet getWallet(String userId) {
        Wallet wallet = wallets.get(userId);
        if (wallet == null) {
            throw new IllegalArgumentException("No wallet for user " + userId);
        }
        return wallet;
    }

    /** Atomically debits the sender and credits the receiver; rolls back on failure. */
    public void transfer(String fromUserId, String toUserId, BigDecimal amount, String reference) {
        Wallet from = getWallet(fromUserId);
        Wallet to = getWallet(toUserId);

        // Lock ordering by userId prevents deadlocks between concurrent opposite-direction transfers.
        Wallet first = fromUserId.compareTo(toUserId) < 0 ? from : to;
        Wallet second = fromUserId.compareTo(toUserId) < 0 ? to : from;

        synchronized (first) {
            synchronized (second) {
                from.debit(amount, reference);
                try {
                    to.credit(amount, reference);
                } catch (RuntimeException e) {
                    from.credit(amount, "ROLLBACK:" + reference); // compensating credit
                    throw e;
                }
            }
        }
    }
}
