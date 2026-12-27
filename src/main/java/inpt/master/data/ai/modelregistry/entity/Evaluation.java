package inpt.master.data.ai.modelregistry.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "evaluations")
public class Evaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Pattern(regexp = "^(accuracy|f1|auc|rmse|mae)$")
    @Column(nullable = false)
    private String metric;

    @NotNull
    @DecimalMin("0.0")
    @Column(name = "metric_value", nullable = false)
    private Double value;

    @Size(min = 2, max = 100)
    @Column(length = 100)
    private String datasetName;

    @Size(min = 2, max = 500)
    @Column(length = 500)
    private String comment;

    @Column(updatable = false)
    private LocalDateTime publishDate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "model_id", nullable = false)
    private MLModel model;

    public Evaluation() {}

    @PrePersist
    public void prePersist() {
        if (publishDate == null) {
            publishDate = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMetric() { return metric; }
    public void setMetric(String metric) { this.metric = metric; }

    public Double getValue() { return value; }
    public void setValue(Double value) { this.value = value; }

    public String getDatasetName() { return datasetName; }
    public void setDatasetName(String datasetName) {
        this.datasetName = datasetName;
    }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public LocalDateTime getPublishDate() { return publishDate; }

    public User getAuthor() { return author; }
    public void setAuthor(User author) { this.author = author; }

    public MLModel getModel() { return model; }
    public void setModel(MLModel model) { this.model = model; }
}
