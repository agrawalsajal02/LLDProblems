package aaemergent.routing;

import java.nio.charset.StandardCharsets;

// Consistent routing: requestId -> bucket
public final class RequestHasher {
    private RequestHasher() {}

//    public static int bucket(String requestId) {
//        // String.hashCode() similar IDs ("req-1", "req-2") ke liye kam spread deta hai,
//        // isliye murmur3 ka finalizer laga ke bits mix karte hain
//        int h = 0;
//        for (byte b : requestId.getBytes(StandardCharsets.UTF_8)) h = 31 * h + b;
//        h ^= h >>> 16; h *= 0x85ebca6b;
//        h ^= h >>> 13; h *= 0xc2b2ae35;
//        h ^= h >>> 16;
//        return Math.floorMod(h, 100);   // Math.abs(h) % 100 mat likhna: Integer.MIN_VALUE pe negative aata hai
//    }

    public static int bucket(String requestId) {
        return Math.floorMod(requestId.hashCode(), 100);
    }
}
