import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * One borrowing record: which member has which book, and until when.
 */
public class Loan {
    private final int loanId;
    private final LibraryUser member;
    private final Book book;
    private final LocalDate issueDate;
    private final LocalDate dueDate;

    public Loan(int loanId, LibraryUser member, Book book, LocalDate issueDate) {
        this.loanId = loanId;
        this.member = member;
        this.book = book;
        this.issueDate = issueDate;
        // The due date depends on the member type (Student 14 days, Faculty 30 days, ...)
        this.dueDate = issueDate.plusDays(member.getLoanDays());
    }

    public int getLoanId()          { return loanId; }
    public LibraryUser getMember()  { return member; }
    public Book getBook()           { return book; }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getDueDate()   { return dueDate; }

    public long daysOverdue(LocalDate today) {
        return Math.max(0, ChronoUnit.DAYS.between(dueDate, today));
    }

    @Override
    public String toString() {
        return String.format("#%-3d %-16s %-38s due %s",
                loanId, member.getName(), book.getTitle(), dueDate);
    }
}
