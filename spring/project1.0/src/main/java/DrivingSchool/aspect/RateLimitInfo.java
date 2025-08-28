package DrivingSchool.aspect;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class RateLimitInfo {
    private Queue<Long> timestamps; // 存储请求时间戳
    private int limit;              // 限制的请求次数
    private long timeWindow;        // 时间窗口（毫秒）

    public RateLimitInfo(int limit, long timeWindow) {
        this.timestamps = new ConcurrentLinkedQueue<>();
        this.limit = limit;
        this.timeWindow = timeWindow;
    }

    public boolean allowRequest() {
        long now = System.currentTimeMillis();
        long cutoff = now - timeWindow;

        // 清理过期的请求记录
        while (!timestamps.isEmpty() && timestamps.peek() < cutoff) {
            timestamps.poll();
        }

        // 检查是否超过限制
        if (timestamps.size() >= limit) {
            return false;
        }

        // 记录本次请求时间
        timestamps.add(now);
        return true;
    }
}
