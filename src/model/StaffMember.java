package model;

public class StaffMember extends User {
    private String staffId;

    public StaffMember(String staffId) {
        super(staffId);
        this.staffId = staffId;
    }

    public String getStaffId() {
        return staffId;
    }

    public void setStaffId(String staffId) {
        this.staffId = staffId;
        setUserId(staffId);
    }
}
