/**
 * Custom exception for broken library rules
 * (limit reached, no copies left, unknown ID, ...).
 *
 * The console app prints the message; the web server sends it to the page.
 */
public class LibraryException extends RuntimeException {

    public LibraryException(String message) {
        super(message);
    }
}
