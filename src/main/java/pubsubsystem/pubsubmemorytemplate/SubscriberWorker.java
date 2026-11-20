package pubsubsystem.pubsubmemorytemplate;

public final class SubscriberWorker implements Runnable {
    private final Topic topic;
    private final TopicSubscriber topicSubscriber;

    public SubscriberWorker(Topic topic, TopicSubscriber topicSubscriber) {
        this.topic = topic;
        this.topicSubscriber = topicSubscriber;
    }

//Worker kabhi khud se band nahi hoga. Iska kaam hai — message aaya? consume karo. Nahi aaya? wait karo. Yeh cycle forever chalti hai.
    //Lock lo → check karo message hai ya nahi → nahi hai toh wait → hai toh lock chhodо → consume karo → safely offset badhao → repeat.
//
    @Override
    public void run() {
        while (true) {
            try {
                int currentOffset;
                //Lock topicSubscriber pe isliye nahi liya ki data protect karna tha —
                // liya isliye kyunki wait() ke liye Java ko us object ka monitor chahiye tha. Yeh Java ka constraint hai, design ka nahi.
                synchronized (topicSubscriber) {
                    currentOffset = topicSubscriber.getOffset().get();

                    //Inner while kyun, if kyun nahi?
                    //Kyunki notify() spurious wakeup kar sakta hai — bina kisi reason ke thread uth sakta hai.
                    // if hota toh bina message ke aage badh jaata. while hota hai toh uthne ke baad dobara check karta hai — "sach mein message aaya kya?"
                    while (currentOffset >= topic.messageCount()) {
                        // Intuition: message nahi hai toh worker wait kare, busy loop CPU waste karega.
                        topicSubscriber.wait();
                        currentOffset = topicSubscriber.getOffset().get();
                    }
                }


                // do it outside the lock, so that lock should be released for producting more messages
                Message message = topic.getMessageAt(currentOffset);
                topicSubscriber.getSubscriber().consume(message);

                // Intuition: resetOffset parallel me ho sakta hai, isliye sirf same offset ho toh increment karo.
                topicSubscriber.getOffset().compareAndSet(currentOffset, currentOffset + 1);
            } catch (InterruptedException interruptedException) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    public void wakeUpIfNeeded() {
        //synchronized is mandatory for notifyAll()This is a Java rule, not optional. If you call notifyAll()
        // (or notify() or wait()) without holding the object's monitor lock, Java throws:IllegalMonitorStateException
        //notifyAll() and wait() are coordination tools between threads. For them to work correctly,
        // the thread must own the lock on that object first.
        synchronized (topicSubscriber) {
            // Intuition: publish/reset ke baad sleeping worker ko notify karo taaki woh new offset check kare.
            topicSubscriber.notify();
        }
    }
}
