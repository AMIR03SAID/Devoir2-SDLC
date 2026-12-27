
package inpt.master.data.ai.modelregistry.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ml_models")
public class MLModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 3, max = 50)
    @Column(nullable = false, length = 50)
    private String name;

    @Size(min = 6, max = 1000)
    @Column(length = 1000)
    private String description;

    @NotBlank
    @Pattern(regexp = "^(pytorch|tensorflow|sklearn|xgboost|other)$")
    @Column(nullable = false)
    private String framework;

    @NotBlank
    @Column(nullable = false)
    private String version;

    @URL
    @Size(min = 6, max = 200)
    @Column(length = 200)
    private String artifactUrl;

    @Min(0)
    private Long downloads = 0L;

    @ElementCollection
    @CollectionTable(
            name = "model_tags",
            joinColumns = @JoinColumn(name = "model_id")
    )
    @Column(name = "tag")
    private List<String> tags = new ArrayList<>();

    @Column(updatable = false)
    private LocalDateTime publishDate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @OneToMany(mappedBy = "model", cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<Evaluation> evaluations = new ArrayList<>();

    public MLModel() {}

    @PrePersist
    public void prePersist() {
        if (publishDate == null) {
            publishDate = LocalDateTime.now();
        }
        if (downloads == null) {
            downloads = 0L;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) {
        this.description = description;
    }

    public String getFramework() { return framework; }
    public void setFramework(String framework) {
        this.framework = framework;
    }

    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }

    public String getArtifactUrl() { return artifactUrl; }
    public void setArtifactUrl(String artifactUrl) {
        this.artifactUrl = artifactUrl;
    }

    public Long getDownloads() { return downloads; }
    public void setDownloads(Long downloads) {
        this.downloads = downloads;
    }

    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }

    public LocalDateTime getPublishDate() { return publishDate; }

    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }

    public List<Evaluation> getEvaluations() { return evaluations; }
}
