package ma.inpt.mlregistry.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "models")
@Getter
@Setter
public class Model {

    @Id
    @GeneratedValue
    private UUID id;

    @NotBlank
    @Size(min = 3, max = 50)
    private String name;

    @Size(min = 6, max = 1000)
    @Column(length = 1000)
    private String description;

    @NotBlank
    @Pattern(regexp = "pytorch|tensorflow|sklearn|xgboost|other")
    private String framework;

    @NotBlank
    private String version;

    @Size(min = 6, max = 200)
    @JsonInclude(JsonInclude.Include.NON_NULL)   // absent dans les aperçus
    private String artifactUrl;

    private int downloads = 0;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "model_tags", joinColumns = @JoinColumn(name = "model_id"))
    @Column(name = "tag")
    private List<String> tags = new ArrayList<>();

    private LocalDateTime publishDate;

    @NotNull
    @ManyToOne(optional = false)
    @JsonIgnoreProperties({"email", "organization", "dateOfBirth", "registerDate", "phone", "location"})
    private User owner;   // sorti comme "User Preview"

    @PrePersist
    void onCreate() {
        publishDate = LocalDateTime.now();
    }

    public Model() {
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public Model(String id) {
        this.id = UUID.fromString(id);
    }

    // Version "aperçu" pour les listes : description courte, sans artifactUrl
    public Model toPreview() {
        Model m = new Model();
        m.id = id;
        m.name = name;
        m.description = (description != null && description.length() > 50)
                ? description.substring(0, 50) : description;
        m.framework = framework;
        m.version = version;
        m.downloads = downloads;
        m.tags = tags;
        m.publishDate = publishDate;
        m.owner = owner;
        return m;
    }
}