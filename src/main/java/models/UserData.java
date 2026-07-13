package models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Optional;

/**
 * Root wrapper deserialised from {@code users.json}.
 *
 * <p>Wraps the top-level {@code "users"} array and provides
 * convenience lookup methods used by data providers.</p>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserData {

    @JsonProperty("users")
    private List<User> users;

    /** Required by Jackson. */
    public UserData() {}

    /**
     * Returns all users in the file.
     *
     * @return unmodifiable list of all {@link User} entries
     */
    public List<User> getUsers() {
        return users;
    }

    /**
     * Returns all active users (i.e. {@code active: true}).
     *
     * @return list of active {@link User} entries
     */
    public List<User> getActiveUsers() {
        return users.stream().filter(User::isActive).toList();
    }

    /**
     * Finds the first user matching the given role.
     *
     * @param role the role string to match (e.g. {@code "standard"})
     * @return an {@link Optional} containing the matching user, or empty
     */
    public Optional<User> findByRole(String role) {
        return users.stream()
                .filter(u -> role.equalsIgnoreCase(u.getRole()))
                .findFirst();
    }

    /**
     * Returns the first user with the given role, throwing if not found.
     *
     * @param role the role string
     * @return the matching {@link User}
     * @throws IllegalArgumentException if no user with that role exists
     */
    public User getByRole(String role) {
        return findByRole(role)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No user found with role: '" + role + "'"));
    }
}
