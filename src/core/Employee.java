package core;

public class Employee {
    private final String id;
    private String name;
    private String managerId;
    private Role role;

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getManagerId() {
        return managerId;
    }

    public void setManagerId(String managerId) {
        this.managerId = managerId;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public Employee(String id, String name, String managerId, Role role) {
        this.id = id;
        this.name = name;
        this.managerId = managerId;
        this.role = role;
    }

}
