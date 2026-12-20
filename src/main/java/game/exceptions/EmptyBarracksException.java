package game.exceptions;

public class EmptyBarracksException extends RuntimeException {
    public EmptyBarracksException(String message) {
        super(message);
    }
}