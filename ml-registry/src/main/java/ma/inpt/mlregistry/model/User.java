package ma.inpt.mlregistry.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
@Setter
public class User {

    @Id
    @GeneratedValue
    private UUID id;

    private String title;

    @NotBlank
    @Size(min = 2, max = 50)
    private String firstName;

    @NotBlank
    @Size(min = 2, max = 50)
    private String lastName;

    @NotBlank
    @Email
    @Column(unique = true)
    private String email;

    @Size(min = 2, max = 100)
    private String organization;

    @PastOrPresent
    private LocalDate dateOfBirth;

    private LocalDateTime registerDate;

    private String phone;

    private String picture;

    @Embedded
    @Valid
    private Location location;

    @PrePersist
    void onCreate() {
        registerDate = LocalDateTime.now();
    }

    public User() {
    }

    // Permet de recevoir "owner": "id-du-user" dans le JSON
    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public User(String id) {
        this.id = UUID.fromString(id);
    }
}