/**
 * Faculty: LibraryUser -> Faculty
 */
public class Faculty extends LibraryUser {

    Faculty(String memberId, String name) {
        super(memberId, name);
    }

    @Override String getUserType() { return "Faculty"; }
    @Override int getMaxBooks()   { return 10; }
    @Override int getLoanDays()   { return 30; }
    @Override int getFinePerDay() { return 0; } // faculty pay no late fee

    // Overriding a DEFAULT interface method
    // (like CreditCardPayment overriding printConfirmation)
    @Override
    public String borrowSlip(Book book, int loanDays) {
        return "Faculty loan: \"" + book.getTitle() + "\" issued for "
                + loanDays + " days. No late fee applies.";
    }
}
