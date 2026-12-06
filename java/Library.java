import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * The Library manages books, members, loans and the activity log.
 * It holds all the logic; the console app and the web server only call it.
 * Every broken rule throws a LibraryException with a readable message.
 */
public class Library {

    /** One line in the activity log. */
    public static class Activity {
        public final LocalDate date;
        public final String kind; // "ISSUE" or "RETURN"
        public final String text;

        Activity(LocalDate date, String kind, String text) {
            this.date = date;
            this.kind = kind;
            this.text = text;
        }
    }

    private final List<Book> books = new ArrayList<>();
    // One list holds Student, ResearchScholar and Faculty objects (polymorphism)
    private final List<LibraryUser> members = new ArrayList<>();
    private final List<Loan> loans = new ArrayList<>();
    private final List<Activity> activityLog = new ArrayList<>();
    private int nextLoanId = 1;

    // ---------------- books and members ----------------

    public Book addBook(String title, String author, String genre, int copies) {
        if (title.isBlank() || author.isBlank()) {
            throw new LibraryException("Title and author are required.");
        }
        if (copies < 1) {
            throw new LibraryException("A book needs at least 1 copy.");
        }
        Book book = new Book("B" + (101 + books.size()), title.trim(), author.trim(), genre, copies);
        books.add(book);
        return book;
    }

    public LibraryUser addMember(String name, String type) {
        if (name.isBlank()) {
            throw new LibraryException("Member name is required.");
        }
        String number = String.valueOf(101 + members.size());
        LibraryUser member; // parent reference, child object chosen at runtime
        switch (type) {
            case "Student":          member = new Student("S" + number, name.trim()); break;
            case "Research Scholar": member = new ResearchScholar("R" + number, name.trim()); break;
            case "Faculty":          member = new Faculty("F" + number, name.trim()); break;
            default: throw new LibraryException("Unknown member type: " + type);
        }
        members.add(member);
        return member;
    }

    public Book findBook(String bookId) {
        for (Book b : books) {
            if (b.getBookId().equalsIgnoreCase(bookId)) return b;
        }
        throw new LibraryException("No book with ID " + bookId);
    }

    public LibraryUser findMember(String memberId) {
        for (LibraryUser m : members) {
            if (m.getMemberId().equalsIgnoreCase(memberId)) return m;
        }
        throw new LibraryException("No member with ID " + memberId);
    }

    public Loan findLoan(int loanId) {
        for (Loan loan : loans) {
            if (loan.getLoanId() == loanId) return loan;
        }
        throw new LibraryException("No active loan #" + loanId);
    }

    // ---------------- borrowing and returning ----------------

    /** Issues a book and returns the message to show the user. */
    public String issueBook(String memberId, String bookId, LocalDate issueDate) {
        LibraryUser member = findMember(memberId);
        Book book = findBook(bookId);

        member.borrowBook(book); // throws LibraryException if a rule is broken

        Loan loan = new Loan(nextLoanId++, member, book, issueDate);
        loans.add(loan);
        log(issueDate, "ISSUE", member.getName() + " borrowed \"" + book.getTitle() + "\"");

        // borrowSlip() is the interface default, or Faculty's override (dynamic dispatch)
        return member.borrowSlip(book, member.getLoanDays()) + " Due " + loan.getDueDate() + ".";
    }

    /** Returns a book and returns the message to show the user (including any fine). */
    public String returnBook(int loanId, LocalDate returnDate) {
        Loan loan = findLoan(loanId);
        if (returnDate.isBefore(loan.getIssueDate())) {
            throw new LibraryException("Return date cannot be before the issue date.");
        }
        LibraryUser member = loan.getMember();
        Book book = loan.getBook();
        int daysKept = (int) ChronoUnit.DAYS.between(loan.getIssueDate(), returnDate);

        int fine = member.returnBook(book, daysKept);
        loans.remove(loan);
        log(returnDate, "RETURN", member.getName() + " returned \"" + book.getTitle() + "\""
                + (fine > 0 ? " (fine Rs." + fine + ")" : ""));

        return member.returnSlip(book, fine);
    }

    private void log(LocalDate date, String kind, String text) {
        activityLog.add(new Activity(date, kind, text));
        activityLog.sort(Comparator.comparing(a -> a.date)); // oldest first
    }

    // ---------------- read-only views ----------------

    public List<Book> getBooks()             { return Collections.unmodifiableList(books); }
    public List<LibraryUser> getMembers()    { return Collections.unmodifiableList(members); }
    public List<Loan> getLoans()             { return Collections.unmodifiableList(loans); }
    public List<Activity> getActivityLog()   { return Collections.unmodifiableList(activityLog); }

    public List<Loan> getLoansOf(LibraryUser member) {
        List<Loan> result = new ArrayList<>();
        for (Loan loan : loans) {
            if (loan.getMember() == member) result.add(loan);
        }
        return result;
    }

    // ---------------- sample data ----------------

    /** A library with sample books, members and a few loans. */
    public static Library withSampleData() {
        Library lib = new Library();
        lib.addBook("Designing Data-Intensive Applications", "Martin Kleppmann", "Technology", 4); // B101
        lib.addBook("The Design of Everyday Things", "Don Norman", "Design", 2);                  // B102
        lib.addBook("Cosmos", "Carl Sagan", "Science", 2);                                        // B103
        lib.addBook("Norwegian Wood", "Haruki Murakami", "Fiction", 3);                           // B104
        lib.addBook("Deep Learning", "Ian Goodfellow", "Technology", 5);                          // B105
        lib.addBook("A Brief History of Time", "Stephen Hawking", "Science", 2);                  // B106
        lib.addBook("The Shadow of the Wind", "Carlos Ruiz Zafon", "Fiction", 1);                 // B107
        lib.addBook("Thinking with Type", "Ellen Lupton", "Design", 3);                           // B108

        lib.addMember("Rohan Kulkarni", "Student");          // S101
        lib.addMember("Meera Nair", "Student");              // S102
        lib.addMember("Aarav Sharma", "Research Scholar");   // R103
        lib.addMember("Dr. Diya Menon", "Faculty");          // F104

        LocalDate today = LocalDate.now();
        lib.issueBook("S101", "B102", today.minusDays(3));
        lib.issueBook("S102", "B101", today.minusDays(16)); // 2 days overdue
        lib.issueBook("R103", "B103", today.minusDays(10));
        lib.issueBook("F104", "B104", today.minusDays(29)); // due tomorrow
        lib.issueBook("S101", "B103", today.minusDays(5));
        return lib;
    }
}
