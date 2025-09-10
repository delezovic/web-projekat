package rs.raf.demo.entities;

import rs.raf.demo.entities.reaction.ReactionType;
import rs.raf.demo.entities.reaction.TargetType;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class Reaction {
    private Integer id;

    @NotNull(message = "Email field is required")
    private String email;

    @NotNull(message = "Target field is required")
    private Integer targetId;

    @NotNull(message = "Reaction type field is required")
    private ReactionType type;

    @NotNull(message = "Target type field is required")
    private TargetType targetType;

    private LocalDateTime createdAt;

    public Reaction() {}

    public Reaction(String email, Integer targetId, ReactionType type, TargetType targetType, LocalDateTime createdAt) {
        this.email = email;
        this.targetId = targetId;
        this.type = type;
        this.targetType = targetType;
        this.createdAt = createdAt;
    }

    public Reaction(Integer id, String email, Integer targetId, ReactionType type, TargetType targetType, LocalDateTime createdAt) {
        this(email, targetId, type, targetType, createdAt);
        this.id = id;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Integer getTargetId() {
        return targetId;
    }

    public void setTargetId(Integer targetId) {
        this.targetId = targetId;
    }

    public ReactionType getType() {
        return type;
    }

    public void setType(ReactionType type) {
        this.type = type;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public TargetType getTargetType() {
        return targetType;
    }

    public void setTargetType(TargetType targetType) {
        this.targetType = targetType;
    }
}
