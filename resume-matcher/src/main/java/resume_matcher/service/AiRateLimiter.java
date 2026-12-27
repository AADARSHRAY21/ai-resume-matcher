package resume_matcher.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AiRateLimiter {

    private final Map<String, Deque<Instant>> calls = new ConcurrentHashMap<>();
    private final int limit;

    public AiRateLimiter(@Value("${app.ai.hourly-limit:10}") int limit) {
        this.limit = limit;
    }

    public boolean tryAcquire(String user) {
        Instant now = Instant.now();
        Instant cutoff = now.minus(Duration.ofHours(1));
        boolean[] allowed = {false};

        calls.compute(user, (key, existing) -> {
            Deque<Instant> times = existing == null ? new ArrayDeque<>() : existing;
            while (!times.isEmpty() && times.peekFirst().isBefore(cutoff)) {
                times.pollFirst();
            }
            if (times.size() < limit) {
                times.addLast(now);
                allowed[0] = true;
            }
            return times;
        });
        return allowed[0];
    }
}