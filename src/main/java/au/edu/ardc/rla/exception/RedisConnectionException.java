package au.edu.ardc.rla.exception;

public class RedisConnectionException extends RuntimeException {

    public RedisConnectionException(String message, Throwable cause) {
        super(message, cause);
    }
}
