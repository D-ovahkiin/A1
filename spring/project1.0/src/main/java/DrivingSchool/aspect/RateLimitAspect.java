package DrivingSchool.aspect;

import java.util.concurrent.TimeUnit;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;

import DrivingSchool.Exception.RateLimitExceededException;
import jakarta.servlet.http.HttpServletRequest;

@Aspect
@Component

public class RateLimitAspect {
	private static final int MAX_REQUESTS = 80; // 每分钟最大请求数
	private static final long TIME_WINDOW = 60_000; // 时间窗口：60秒

	// 使用Guava Cache存储IP的请求记录
	private final Cache<String, RateLimitInfo> ipCache = CacheBuilder.newBuilder()
			.expireAfterAccess(2, TimeUnit.MINUTES) // 2分钟内无访问则清除
			.build();

	@Around(
	        "@annotation(org.springframework.web.bind.annotation.RequestMapping) || " +
	        "@annotation(org.springframework.web.bind.annotation.GetMapping) || " +
	        "@annotation(org.springframework.web.bind.annotation.PostMapping) || " +
	        "@annotation(org.springframework.web.bind.annotation.PutMapping) || " +
	        "@annotation(org.springframework.web.bind.annotation.DeleteMapping)"
	    )
	public Object checkRateLimit(ProceedingJoinPoint joinPoint) throws Throwable {
		HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes())
				.getRequest();
		String ip = getClientIp(request);

		// 获取或创建RateLimitInfo
		RateLimitInfo rateLimitInfo = ipCache.get(ip, () -> new RateLimitInfo(MAX_REQUESTS, TIME_WINDOW));

		// 检查是否允许请求
		if (!rateLimitInfo.allowRequest()) {
			throw new RateLimitExceededException("请求过于频繁，请稍后再试");
		}

		// 允许请求
		return joinPoint.proceed();
	}

	private String getClientIp(HttpServletRequest request) {
		String ip = request.getHeader("X-Forwarded-For");

		if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
			ip = request.getHeader("Proxy-Client-IP");
		}
		if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
			ip = request.getHeader("WL-Proxy-Client-IP");
		}
		if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
			ip = request.getRemoteAddr();
		}
		return ip.split(",")[0].trim(); // 处理多IP情况
	}
}
