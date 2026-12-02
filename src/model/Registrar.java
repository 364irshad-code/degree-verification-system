package model;

public class Registrar extends User {
    private String staffId;
    private String department;
    private String designation;
    private int loginCount;

    public Registrar(String userId, String username, String password,
                     String staffId, String department, String designation) {
        super(userId, username, password, "Registrar");   // super in constructor
        this.staffId = staffId;
        this.department = department;
        this.designation = designation;
        this.loginCount = 0;
    }

    public Registrar(String userId, String username, String password) {
        this(userId, username, password, "N/A", "Registrar Office", "Officer");
    }

    public String getStaffId() { return staffId; }
    public void setStaffId(String staffId) { this.staffId = staffId; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
    public int getLoginCount() { return loginCount; }

    @Override
    public boolean login(String username, String password) {
        boolean ok = super.login(username, password);      // super in method
        if (ok) {
            loginCount = loginCount + 1;
        }
        return ok;
    }

    @Override
    public String[] getPermissions() {
        return new String[] { "add degree record", "view pending degrees",
                "view all degree records", "issue degree", "revoke degree" };
    }

    public String getTitleLine() {
        return designation + ", " + department + " (" + staffId + ")";
    }
}
