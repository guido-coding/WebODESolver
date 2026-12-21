package nl.guidobreuer.webodesolver.util;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import io.github.bucket4j.Bucket;
import jakarta.servlet.http.HttpServletRequest;

public class BucketManager {

	// bucket with capacity 10 tokens and with refilling speed 1 token per each 30 second
	private static Bucket createBucket(String ip) {
		return Bucket.builder()
			      .addLimit(limit -> limit.capacity(10).refillGreedy(2, Duration.ofMinutes(1)))
			      .build();
	}
	
	private static final Map<String, Bucket> bucketMap = new ConcurrentHashMap<>();
	
	private static String extractClientIp(HttpServletRequest request) {
	    String header = request.getHeader("X-Forwarded-For");
	    if (header != null && !header.isBlank()) {
	        String[] ips = header.split(",");
	        return ips[0].trim();
	    }

	    String fallback = request.getHeader("X-Real-IP");
	    if (fallback != null && !fallback.isBlank()) {
	        return fallback.trim();
	    }

	    return request.getRemoteAddr();
	}
	
	public static String checkBucket(HttpServletRequest request) {
		String ip = extractClientIp(request);
		Bucket bucket = bucketMap.computeIfAbsent(ip, BucketManager::createBucket);
		if (!bucket.tryConsume(1)) {
			throw new IllegalStateException("Server timeout. Too many requests. Please wait and try again.");
		}
		return ip;
	}
	
}
