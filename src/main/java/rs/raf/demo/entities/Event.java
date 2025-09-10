package rs.raf.demo.entities;

import com.fasterxml.jackson.annotation.JsonFormat;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class Event {
    //tags se obradjuje posebno
    private Integer id;

    @NotNull(message = "Title field is required")
    @NotEmpty(message = "Title field is required")
    private String title;

    @NotNull(message = "Description field is required")
    @NotEmpty(message = "Description field is required")
    private String description;

    @NotNull(message = "Location field is required")
    @NotEmpty(message = "Location field is required")
    private String location;

    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime creationTime;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    private int views;
    private User author;
    private List<Tag> tags;
    private Category category;
    private Integer capacity;

    private int likes;
    private int dislikes;

    public Event() {
    }

    public Event(Integer id, String title, String description, String location, LocalTime creationTime, LocalDate date, int views, User author, Category category, Integer capacity) {
        this(title, description, location, creationTime, date, views, author, category, capacity);
        this.id = id;
    }

    public Event(String title, String description, String location, LocalTime creationTime, LocalDate date, int views, User author, Category category, Integer capacity) {
        this.title = title;
        this.description = description;
        this.location = location;
        this.creationTime = creationTime;
        this.date = date;
        this.views = views;
        this.author = author;
        this.category = category;
        this.capacity = capacity;
        this.tags = new ArrayList<>();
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

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public LocalTime getCreationTime() {
        return creationTime;
    }

    public void setCreationTime(LocalTime creationTime) {
        this.creationTime = creationTime;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public int getViews() {
        return views;
    }

    public void setViews(int views) {
        this.views = views;
    }

    public User getAuthor() {
        return author;
    }

    public void setAuthor(User author) {
        this.author = author;
    }

    public List<Tag> getTags() {
        return tags;
    }

    public void setTags(List<Tag> tags) {
        this.tags = tags;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }
}
