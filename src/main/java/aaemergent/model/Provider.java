package aaemergent.model;

public interface Provider {
    String name();
    String complete(LlmRequest request) throws Exception;
}
