package rapport;

public class RapportException extends RuntimeException {
    public RapportException(String message) { super(message); }
    public RapportException(String message, Throwable cause) { super(message, cause); }
}