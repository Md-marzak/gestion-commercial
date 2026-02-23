package exception;

public class ProduitNotFoundException extends RuntimeException {
    private String message;

    public ProduitNotFoundException(String message) {
        this.message = message;
    }

    @Override
    public String getMessage() {
        return message;
    }
}