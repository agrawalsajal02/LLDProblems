package razorpay.wallet;

import java.math.BigDecimal;

/** Demo for: "Wallet System" (Senior Software Engineer, Oct 2024). */
public class WalletDemo {
    public static void main(String[] args) {
        WalletService service = new WalletService();
        service.createWallet("alice");
        service.createWallet("bob");

        service.getWallet("alice").credit(new BigDecimal("1000"), "top-up via UPI");
        System.out.println("Alice balance: " + service.getWallet("alice").getBalance());

        service.transfer("alice", "bob", new BigDecimal("250"), "order#9001");
        System.out.println("Alice balance after transfer: " + service.getWallet("alice").getBalance());
        System.out.println("Bob balance after transfer:   " + service.getWallet("bob").getBalance());

        try {
            service.transfer("bob", "alice", new BigDecimal("10000"), "order#9002");
        } catch (InsufficientBalanceException e) {
            System.out.println("Expected failure: " + e.getMessage());
        }

        System.out.println("\nAlice transaction history:");
        service.getWallet("alice").history().forEach(t -> System.out.println("  " + t));
    }
}
