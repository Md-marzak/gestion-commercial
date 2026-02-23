package exception;

/**
 * Exception levée quand une commande est introuvable en base de données.
 */
public class CommandeNotFoundException extends RuntimeException {

    public CommandeNotFoundException(String message) {
        super(message);
    }
}