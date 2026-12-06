import java.util.ArrayList;
import java.util.List;

/**
 * Abstract base class for every kind of library member.
 *
 * - abstract: you cannot write "new LibraryUser(...)" (like Appliance)
 * - implements BOTH interfaces (like UpiPayment implements PaymentMethod, Auditable)
 * - the borrow/return logic is written ONCE here; subclasses only supply their rules
 */
public abstract class LibraryUser implements Borrowable, Returnable {
    protected final String memberId;
    protected final String name;
    protected final List<Book> borrowedBooks = new ArrayList<>();
    protected int finesPaid = 0;

    LibraryUser(String memberId, String name) {
        this.memberId = memberId;
        this.name = name;
    }

    // Abstract methods: every concrete user type MUST define its own rules
    abstract String getUserType();
    abstract int getMaxBooks();
    abstract int getLoanDays();
    abstract int getFinePerDay();

    @Override
    public void borrowBook(Book book) {
        // getMaxBooks() runs the subclass version at runtime (dynamic method dispatch)
        if (borrowedBooks.size() >= getMaxBooks()) {
            throw new LibraryException(name + " has reached the " + getUserType()
                    + " limit of " + getMaxBooks() + " books.");
        }
        if (borrowedBooks.contains(book)) {
            throw new LibraryException(name + " already has a copy of \"" + book.getTitle() + "\".");
        }
        if (!book.isAvailable()) {
            throw new LibraryException("All copies of \"" + book.getTitle() + "\" are issued.");
        }
        book.issueCopy();
        borrowedBooks.add(book);
    }

    @Override
    public int returnBook(Book book, int daysKept) {
        if (!borrowedBooks.remove(book)) {
            throw new LibraryException(name + " has not borrowed \"" + book.getTitle() + "\".");
        }
        book.returnCopy();
        int fine = fineFor(daysKept);
        finesPaid += fine;
        return fine;
    }

    // Late days x fine per day. The numbers come from the subclass.
    public int fineFor(int daysKept) {
        int lateDays = Math.max(0, daysKept - getLoanDays());
        return lateDays * getFinePerDay();
    }

    // final: no subclass can change how a member card is printed
    final void showMemberCard() {
        System.out.println("+------------------------------------------+");
        System.out.println("  " + name + " (" + memberId + ")");
        System.out.println("  Type       : " + getUserType());
        System.out.println("  Borrowed   : " + borrowedBooks.size() + " / " + getMaxBooks() + " books");
        System.out.println("  Loan period: " + getLoanDays() + " days, fine Rs." + getFinePerDay() + "/day");
        for (Book b : borrowedBooks) {
            System.out.println("    - " + b.getTitle());
        }
        System.out.println("  Fines paid : Rs." + finesPaid);
        System.out.println("+------------------------------------------+");
    }

    public String getMemberId()          { return memberId; }
    public String getName()              { return name; }
    public int getFinesPaid()            { return finesPaid; }
    public List<Book> getBorrowedBooks() { return borrowedBooks; }

    // Overriding a method from java.lang.Object
    @Override
    public String toString() {
        return String.format("%-6s %-18s %-17s %d/%d books",
                memberId, name, getUserType(), borrowedBooks.size(), getMaxBooks());
    }
}
