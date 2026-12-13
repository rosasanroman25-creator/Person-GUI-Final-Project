import java.io.Serializable;

public class Person implements Serializable {
    private static final long serialVersionUID = 1L;

    private String firstName;
    private String lastName;
    private OCCCDate dob;

    public Person(String firstName, String lastName) {
        this(firstName, lastName, null);
    }

    public Person(String firstName, String lastName, OCCCDate dob) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.dob = dob;
    }

    public Person(Person p) {
        this(p.firstName, p.lastName, p.dob == null ? null : new OCCCDate(p.dob));
    }

    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public OCCCDate getDOB() { return dob; }

    public int getAge() {
        if (dob == null) return 0;
        return dob.getDifferenceInYears();
    }

    @Override
    public String toString() {
        String birth = (dob != null) ? " (" + dob.toString() + ")" : "";
        return String.format("%s, %s%s", lastName, firstName, birth);
    }

    public boolean equals(Person p) {
        return p != null &&
               this.firstName.equalsIgnoreCase(p.firstName) &&
               this.lastName.equalsIgnoreCase(p.lastName);
    }

    private String getClassIdentity() {
        return this.getClass().getSimpleName();
    }

    public void eat() { System.out.println(getClassIdentity() + " is eating..."); }
    public void sleep() { System.out.println(getClassIdentity() + " is sleeping..."); }
    public void play() { System.out.println(getClassIdentity() + " is playing..."); }
    public void run() { System.out.println(getClassIdentity() + " is running..."); }
}
