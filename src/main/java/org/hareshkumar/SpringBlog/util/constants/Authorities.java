package org.hareshkumar.SpringBlog.util.constants;
public enum Authorities {

    RESET_ANY_USER_PASSWORD(1L, "RESET_ANY_USER_PASSWORD"),
    ACCESS_ADMIN_PANEL(2L, "ACCESS_ADMIN_PANEL"), 
    ROLE_ADMIN(3L,"ROLE_ADMIN"), 
    ROLE_EDITOR(4L,"ROLE_EDITOR");

    private Long id;
    private String privilege;

    Authorities(Long id, String privilege) {
        this.id = id;
        this.privilege = privilege;
    }

    public Long getId() {
        return id;
    }

    public String getPrivilege() {
        return privilege;
    }
}