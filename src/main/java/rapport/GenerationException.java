// src/main/java/rapport/GenerationException.java
package rapport;  // IMPORTANT : Même package que les autres fichiers

public class GenerationException extends RapportException {
    public GenerationException(String message) {
        super(message);
    }

    public GenerationException(String message, Throwable cause) {
        super(message, cause);
    }
}