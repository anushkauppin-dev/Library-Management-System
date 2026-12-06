/**
 * Interface that defines the RETURNING operation.
 */
public interface Returnable {

    // Returns the fine (in rupees) for this return
    int returnBook(Book book, int daysKept);

    // Default method shared by everyone who returns books
    default String returnSlip(Book book, int fine) {
        if (fine > 0) {
            return "Returned \"" + book.getTitle() + "\" late. Fine to pay: Rs." + fine;
        }
        return "Returned \"" + book.getTitle() + "\". No fine due.";
    }
}
