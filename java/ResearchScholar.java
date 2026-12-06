/**
 * Multi-level inheritance: LibraryUser -> Student -> ResearchScholar
 * (like Appliance -> SmartAppliance -> SmartWashingMachine)
 *
 * A research scholar IS a student, but gets more books and a longer loan.
 */
public class ResearchScholar extends Student {

    ResearchScholar(String memberId, String name) {
        super(memberId, name); // calls Student constructor, which calls LibraryUser
    }

    @Override String getUserType() { return "Research Scholar"; }
    @Override int getMaxBooks()   { return 5; }
    @Override int getLoanDays()   { return 30; }
    @Override int getFinePerDay() { return 5; }
}
