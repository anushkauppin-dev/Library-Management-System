/**
 * Student: LibraryUser -> Student
 */
public class Student extends LibraryUser {

    Student(String memberId, String name) {
        super(memberId, name); // calls LibraryUser constructor
    }

    @Override String getUserType() { return "Student"; }
    @Override int getMaxBooks()   { return 3; }
    @Override int getLoanDays()   { return 14; }
    @Override int getFinePerDay() { return 10; }
}
