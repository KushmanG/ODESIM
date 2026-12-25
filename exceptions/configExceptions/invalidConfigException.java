package exceptions.configExceptions;

public class invalidConfigException extends RuntimeException {
    public invalidConfigException(String message) {
        super("✗ Invalid input: " + message);    
    }
}
