package hattabi.youness.security;

public enum SecurityContext {
    INSTANCE;

    private String user;
    private Role role;

    public void login(String user, Role role) {
        this.user = user;
        this.role = role;
    }

    public void logout() {
        this.user = null;
        this.role = null;
    }

    public boolean isAuthenticated() {
        return user != null;
    }

    public boolean hasRole(Role r) {
        return role == r;
    }

    public String currentUser() {
        return user;
    }
}
