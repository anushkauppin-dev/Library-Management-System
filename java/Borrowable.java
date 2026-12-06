/**
 * Interface that defines the BORROWING operation.
 * Every library member who can borrow books must implement it.
 */
public interface Borrowable {

    // Abstract method: throws LibraryException if the member may not borrow the book
    void borrowBook(Book book);

    // Default method: the message shown after a successful borrow.
    // A class MAY override it (same idea as printConfirmation() in PaymentMethod).
    default String borrowSlip(Book book, int loanDays) {
        return "Issued \"" + book.getTitle() + "\". Please return within " + loanDays + " days.";
    }
}
