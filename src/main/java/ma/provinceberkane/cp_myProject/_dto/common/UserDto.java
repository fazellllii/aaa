package ma.provinceberkane.cp_myProject._dto.common;

import ma.provinceberkane.cp_myProject._dto._entities.Role;

import java.util.List;

public record UserDto(Long id, String username, String password, boolean enabled, List<Role> roles) {

    public UserDto(Long id, String username, boolean enabled, List<Role> roles) {
        this(id, username, null, enabled, roles);
    }

    public UserDto(String username, String password) {
        this(null, username, password, false, null);
    }

    public UserDto(String username, String password, List<Role> roles) {
        this(null, username, password, false, roles);
    }
}
