package razorpay.ratelimiter;

/**
 * Demo for: "Rate Limiter — sliding window algorithm" (Senior Software Engineer, Oct 2024).
 * Allows 3 requests per 1000ms window per client key, then walks a synthetic clock through it.
 */
public class RateLimiterDemo {
    public static void main(String[] args) {
        SlidingWindowRateLimiter limiter = new SlidingWindowRateLimiter(3, 1000);
        String client = "merchant-101";

        long t = 0;
        for (int i = 1; i <= 4; i++) {
            boolean allowed = limiter.allowRequest(client, t);
            System.out.printf("t=%4d  request #%d -> %s (count in window=%d)%n",
                    t, i, allowed ? "ALLOWED" : "REJECTED", limiter.currentCount(client, t));
            t += 100; // 100ms apart
        }

        System.out.println("-- waiting for the window to slide --");
        t = 1150; // first 3 requests (t=0,100,200) have now aged out of the 1000ms window
        boolean allowed = limiter.allowRequest(client, t);
        System.out.printf("t=%4d  request #5 -> %s (count in window=%d)%n",
                t, allowed ? "ALLOWED" : "REJECTED", limiter.currentCount(client, t));

        System.out.println("Independent client is unaffected:");
        System.out.println("  other-client first request -> " + limiter.allowRequest("merchant-202", 0));
    }
}
