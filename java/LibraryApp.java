import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * Smart Library Management System - console version.
 * (For the web page, run LibraryServer instead.)
 *
 * Compile:  javac *.java
 * Run:      java LibraryApp
 */
public class LibraryApp {

    private static final Scanner sc = new Scanner(System.in);
    private static final Library library = Library.withSampleData();

    public static void main(String[] args) {
        System.out.println("=== Athenaeum - Smart Library Management System ===");

        while (true) {
            System.out.println();
            System.out.println("1. View books      2. View members    3. Current loans");
            System.out.println("4. Borrow a book   5. Return a book   6. Member card");
            System.out.println("7. Activity log    8. Add book        9. Add member");
            System.out.println("0. Exit");
            String choice = readLine("Enter choice: ");

            try {
                switch (choice) {
                    case "1": showBooks(); break;
                    case "2": showMembers(); break;
                    case "3": showLoans(); break;
                    case "4": borrow(); break;
                    case "5": giveBack(); break;
                    case "6": library.findMember(readLine("Member ID: ")).showMemberCard(); break;
                    case "7": showActivityLog(); break;
                    case "8": addBook(); break;
                    case "9": addMember(); break;
                    case "0": System.out.println("Goodbye!"); return;
                    default:  System.out.println("Invalid choice, try again.");
                }
            } catch (LibraryException e) {
                // Every broken rule (limit reached, no copies, wrong ID...) ends up here
                System.out.println("! " + e.getMessage());
            }
        }
    }

    private static void showBooks() {
        System.out.println("\n--- Book Catalog ---");
        for (Book b : library.getBooks()) System.out.println(b);
    }

    private static void showMembers() {
        System.out.println("\n--- Members ---");
        for (LibraryUser m : library.getMembers()) System.out.println(m); // overridden toString()
    }

    private static void showLoans() {
        System.out.println("\n--- Current Loans ---");
        if (library.getLoans().isEmpty()) System.out.println("No books are out.");
        LocalDate today = LocalDate.now();
        for (Loan loan : library.getLoans()) {
            long late = loan.daysOverdue(today);
            System.out.println(loan + (late > 0 ? "  OVERDUE by " + late + " days" : ""));
        }
    }

    private static void showActivityLog() {
        System.out.println("\n--- Borrowing Activity ---");
        for (Library.Activity a : library.getActivityLog()) {
            System.out.printf("%s  %-6s  %s%n", a.date, a.kind, a.text);
        }
    }

    private static void borrow() {
        showMembers();
        String memberId = readLine("Member ID: ");
        showBooks();
        String bookId = readLine("Book ID: ");
        System.out.println(library.issueBook(memberId, bookId, LocalDate.now()));
    }

    private static void giveBack() {
        LibraryUser member = library.findMember(readLine("Member ID: "));
        List<Loan> memberLoans = library.getLoansOf(member);
        if (memberLoans.isEmpty()) {
            System.out.println(member.getName() + " has no books to return.");
            return;
        }
        for (Loan loan : memberLoans) System.out.println(loan);

        Loan loan = library.findLoan(readInt("Loan # to return: "));
        if (loan.getMember() != member) {
            throw new LibraryException("Loan #" + loan.getLoanId() + " is not " + member.getName() + "'s.");
        }
        LocalDate returnDate = readDate("Return date (YYYY-MM-DD, Enter = today): ");
        System.out.println(library.returnBook(loan.getLoanId(), returnDate));
    }

    private static void addBook() {
        String title = readLine("Title: ");
        String author = readLine("Author: ");
        String genre = readLine("Genre (Technology/Fiction/Science/Design): ");
        int copies = readInt("Number of copies: ");
        Book book = library.addBook(title, author, genre, copies);
        System.out.println("Added " + book.getBookId() + " - " + book.getTitle());
    }

    private static void addMember() {
        String name = readLine("Name: ");
        int choice = readInt("Type (1 = Student, 2 = Research Scholar, 3 = Faculty): ");
        String[] types = {"Student", "Research Scholar", "Faculty"};
        if (choice < 1 || choice > 3) {
            System.out.println("Invalid type.");
            return;
        }
        LibraryUser member = library.addMember(name, types[choice - 1]);
        System.out.println("Added " + member.getUserType() + " " + member.getName() + " with ID " + member.getMemberId());
    }

    // ---------------- input helpers ----------------

    private static String readLine(String prompt) {
        System.out.print(prompt);
        if (!sc.hasNextLine()) {
            System.out.println("\nInput ended. Goodbye!");
            System.exit(0);
        }
        return sc.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readLine(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }

    private static LocalDate readDate(String prompt) {
        while (true) {
            String text = readLine(prompt);
            if (text.isEmpty()) return LocalDate.now();
            try {
                return LocalDate.parse(text);
            } catch (DateTimeParseException e) {
                System.out.println("Please use the format YYYY-MM-DD.");
            }
        }
    }
}
