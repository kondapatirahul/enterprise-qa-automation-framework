package models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a single user entry deserialised from {@code users.json}.
 *
 * <p>Covers all roles used across login, cart, and checkout tests:
 * {@code standard}, {@code locked}, {@code problem}, {@code performance_glitch}.</p>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class User {

    @JsonProperty("id")
    private String id;

    @JsonProperty("role")
    private String role;

    @JsonProperty("username")
    private String username;

    @JsonProperty("password")
    private String password;

    @JsonProperty("firstName")
    private String firstName;

    @JsonProperty("lastName")
    private String lastName;

    @JsonProperty("active")
    private boolean active;

    /** Required by Jackson. */
    public User() {}

    public String getId()        { return id; }
    public String getRole()      { return role; }
    public String getUsername()  { return username; }
    public String getPassword()  { return password; }
    public String getFirstName() { return firstName; }
    public String getLastName()  { return lastName; }
    public boolean isActive()    { return active; }

    @Override
    public String toString() {
        return "User{role='" + role + "', username='" + username + "', active=" + active + "}";
    }
}
