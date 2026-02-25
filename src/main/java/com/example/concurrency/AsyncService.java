package com.example.concurrency;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class AsyncService {

    public String getProfileSync(String id) {
        sleep(250);
        return "profile-" + id;
    }

    public String getBalanceSync(String id) {
        sleep(250);
        return "balance-1000-for-" + id;
    }

    @Async("appExecutor")
    public CompletableFuture<String> getProfileAsync(String id) {
        sleep(250);
        return CompletableFuture.completedFuture("profile-" + id);
    }

    @Async("appExecutor")
    public CompletableFuture<String> getBalanceAsync(String id) {
        sleep(250);
        return CompletableFuture.completedFuture("balance-1000-for-" + id);
    }

    private void sleep(int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
