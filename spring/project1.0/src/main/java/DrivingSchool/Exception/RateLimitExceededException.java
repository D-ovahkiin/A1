package DrivingSchool.Exception;

import java.io.Serializable;

public class RateLimitExceededException extends Exception implements Serializable {
    private static final long serialVersionUID = 1L; // 或者任何其他唯一的长整型值

    public RateLimitExceededException() {
        super();
    }

    public RateLimitExceededException(String message) {
        super(message);
    }

    public RateLimitExceededException(String message, Throwable cause) {
        super(message, cause);
    }

    public RateLimitExceededException(Throwable cause) {
        super(cause);
    }
}

