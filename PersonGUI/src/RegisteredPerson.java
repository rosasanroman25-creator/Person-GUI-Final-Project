public class RegisteredPerson extends Person {
    private static final long serialVersionUID = 1L;

    private String govID;

    public RegisteredPerson(String firstName, String lastName, String govID) {
        super(firstName, lastName);
        this.govID = govID;
    }

    public RegisteredPerson(Person p, String govID) {
        super(p);
        this.govID = govID;
    }

    public RegisteredPerson(RegisteredPerson p) {
        super(p);
        this.govID = p.govID;
    }

    public String getGovernmentID() {
        return govID;
    }

    public boolean equals(RegisteredPerson p) {
        return super.equals(p) && this.govID.equals(p.govID);
    }

    public boolean equals(Person p) {
        return super.equals(p);
    }

    @Override
    public String toString() {
        return super.toString() + " [" + govID + "]";
    }
}
