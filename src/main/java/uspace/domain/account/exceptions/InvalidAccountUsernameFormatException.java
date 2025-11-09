package uspace.domain.account.exceptions;

public class InvalidAccountUsernameFormatException extends RuntimeException {
    public InvalidAccountUsernameFormatException() {
        super("Invalid account username format.");
    }
}
