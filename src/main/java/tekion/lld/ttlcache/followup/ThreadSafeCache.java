package tekion.lld.ttlcache.followup;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import tekion.lld.ttlcache.Cache;

/** Decorator: adds locking to any Cache. */
public final class ThreadSafeCache implements Cache {
    private final Cache delegate;
    // Not a ReadWriteLock: get() and size() purge expired keys, so they are writes too.
    private final Lock lock = new ReentrantLock();
    private int lastNow = 0;

    public ThreadSafeCache(Cache delegate) {
        this.delegate = delegate;
    }

    @Override
    public void put(String key, int value, int ttl, int now) {
        lock.lock();
        try {
            delegate.put(key, value, ttl, advanceClock(now));
        } finally {
            lock.unlock();
        }
    }

    @Override
    public int get(String key, int now) {
        lock.lock();
        try {
            return delegate.get(key, advanceClock(now));
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean remove(String key, int now) {
        lock.lock();
        try {
            return delegate.remove(key, advanceClock(now));
        } finally {
            lock.unlock();
        }
    }

    @Override
    public int size(int now) {
        lock.lock();
        try {
            return delegate.size(advanceClock(now));
        } finally {
            lock.unlock();
        }
    }

    /**
     * A thread can read now=5, then lose the lock race to a thread with now=6.
     * Its call is ordered after now=6, so it runs at 6 instead of moving time backwards.
     */
    private int advanceClock(int now) {
        lastNow = Math.max(lastNow, now);
        return lastNow;
    }
}
