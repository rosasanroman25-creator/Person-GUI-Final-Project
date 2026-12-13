public class OCCCPerson extends RegisteredPerson {
    private static final long serialVersionUID = 1L;

    private String studentID;

    public OCCCPerson(RegisteredPerson p, String studentID) {
        super(p);
        this.studentID = studentID;
    }

    public OCCCPerson(OCCCPerson p) {
        super(p);
        this.studentID = p.studentID;
    }

    public String getStudentID() {
        return studentID;
    }

    public boolean equals(OCCCPerson p) {
        return super.equals(p) && this.studentID.equals(p.studentID);
    }

    public boolean equals(RegisteredPerson p) {
        return super.equals(p);
    }

    public boolean equals(Person p) {
        return super.equals(p);
    }

    @Override
    public String toString() {
        return super.toString() + " {" + studentID + "}";
    }
}
