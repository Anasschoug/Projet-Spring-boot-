package ma.inpt.mlregistry.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "evaluations")
@Getter
@Setter
public class Evaluation {

    @Id
    @GeneratedValue
    private UUID id;

    @NotBlank
    @Pattern(regexp = "accuracy|f1|auc|rmse|mae")
    private String metric;

    @NotNull
    @Column(name = "metric_value")
    private Double value;

    @Size(min = 2, max = 100)
    private String datasetName;

    @Size(min = 2, max = 500)
    @Column(name = "eval_comment")
    private String comment;

    @NotNull
    @ManyToOne(optional = false)
    @JsonIgnoreProperties({"email", "organization", "dateOfBirth", "registerDate", "phone", "location"})
    private User author;

    @NotNull
    @ManyToOne(optional = false)
    @JsonIgnoreProperties({"name", "description", "framework", "version", "artifactUrl",
            "downloads", "tags", "publishDate", "owner"})
    private Model model;   // Mouad pourra améliorer ce JSON dans sa branche

    private LocalDateTime publishDate;

    @PrePersist
    void onCreate() {
        publishDate = LocalDateTime.now();
    }
}