package rs.raf.demo.entities;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

public class Comment {
    private Integer id;

    @NotNull(message = "Name field is required")
    @NotEmpty(message = "Name field is required")
    private String name;

    @NotNull(message = "Content field is required")
    @NotEmpty(message = "Content field is required")
    private String content;

    private LocalDate creationDate;
    private Integer event;
    private int likes;
    private int dislikes;

    public Comment() {
    }

    public Comment(String name, String content, LocalDate creationDate, Integer event, int likes, int dislikes) {
        this();
        this.name = name;
        this.content = content;
        this.creationDate = creationDate;
        this.event = event;
        this.likes = likes;
        this.dislikes = dislikes;
    }

    public Comment(Integer id, String name, String content, LocalDate creationDate, Integer event, int likes, int dislikes) {
        this(name, content, creationDate, event, likes, dislikes);
        this.id = id;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDate getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDate creationDate) {
        this.creationDate = creationDate;
    }

    public Integer getEvent() {
        return event;
    }

    public void setEvent(Integer event) {
        this.event = event;
    }

    public int getLikes() {
        return likes;
    }

    public void setLikes(int likes) {
        this.likes = likes;
    }

    public int getDislikes() {
        return dislikes;
    }

    public void setDislikes(int dislikes) {
        this.dislikes = dislikes;
    }
}
