package com.example.concurrency;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@RestController
public class DemoController {

    private final AsyncService asyncService;

    public DemoController(AsyncService asyncService) {
        this.asyncService = asyncService;
    }

    @GetMapping("/demo/sync")
    public Map<String, Object> sync(@RequestParam(defaultValue = "1") String id) {
        long start = System.currentTimeMillis();

        String profile = asyncService.getProfileSync(id);
        String balance = asyncService.getBalanceSync(id);

        long elapsed = System.currentTimeMillis() - start;

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("mode", "sync");
        response.put("profile", profile);
        response.put("balance", balance);
        response.put("elapsedMs", elapsed);
        return response;
    }

    @GetMapping("/demo/async")
    public CompletableFuture<Map<String, Object>> async(@RequestParam(defaultValue = "1") String id) {
        long start = System.currentTimeMillis();

        CompletableFuture<String> profileFuture = asyncService.getProfileAsync(id);
        CompletableFuture<String> balanceFuture = asyncService.getBalanceAsync(id);

        return profileFuture.thenCombine(balanceFuture, (profile, balance) -> {
                long elapsed = System.currentTimeMillis() - start;
                Map<String, Object> response = new LinkedHashMap<>();
                response.put("mode", "async");
                response.put("profile", profile);
                response.put("balance", balance);
                response.put("elapsedMs", elapsed);
                return response;
            })
            .orTimeout(2, TimeUnit.SECONDS);
    }

    @GetMapping("/demo/combined")
    public CompletableFuture<Map<String, Object>> combined(@RequestParam(defaultValue = "1") String id) {
        long start = System.currentTimeMillis();

        return asyncService.getProfileAsync(id)
            .thenCombine(asyncService.getBalanceAsync(id), (profile, balance) -> profile + " | " + balance)
            .thenApply(result -> {
                Map<String, Object> response = new LinkedHashMap<>();
                response.put("mode", "combined-executor-plus-completablefuture");
                response.put("result", result);
                response.put("elapsedMs", System.currentTimeMillis() - start);
                response.put("note", "@Async runs on appExecutor, CompletableFuture composes the flow");
                return response;
            })
            .exceptionally(ex -> {
                Map<String, Object> fallback = new LinkedHashMap<>();
                fallback.put("mode", "combined-executor-plus-completablefuture");
                fallback.put("error", ex.getMessage());
                fallback.put("elapsedMs", System.currentTimeMillis() - start);
                return fallback;
            });
    }
}
