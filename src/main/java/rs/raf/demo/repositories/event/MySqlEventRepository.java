package rs.raf.demo.repositories.event;

import rs.raf.demo.entities.Category;
import rs.raf.demo.entities.Event;
import rs.raf.demo.entities.Tag;
import rs.raf.demo.entities.User;
import rs.raf.demo.repositories.MySqlAbstractRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MySqlEventRepository extends MySqlAbstractRepository implements EventRepository {

    @Override
    public Event addEvent(Event event) {
        Event savedEvent = null;

        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            connection = this.newConnection();
            String[] generatedColumns = {"id"};
            ps = connection.prepareStatement(
                    "INSERT INTO events (title, description, location, creation_time, date, views, author_email, category_id, capacity) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    generatedColumns
            );

            ps.setString(1, event.getTitle());
            ps.setString(2, event.getDescription());
            ps.setString(3, event.getLocation());
            ps.setTime(4, Time.valueOf(event.getCreationTime()));
            ps.setDate(5, Date.valueOf(event.getDate()));
            ps.setInt(6, event.getViews());
            ps.setString(7, event.getAuthor().getEmail());
            ps.setInt(8, event.getCategory().getId());
            ps.setInt(9, event.getCapacity());

            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                event.setId(rs.getInt(1));
            }

            if (event.getTags() != null && !event.getTags().isEmpty()) {
                List<Integer> tagIds = new ArrayList<>();
                for (Tag t : event.getTags()) {
                    tagIds.add(t.getId());
                }
                this.setTags(event.getId(), tagIds);
            }

            savedEvent = event;

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(ps);
            this.closeResultSet(rs);
            this.closeConnection(connection);
        }

        return savedEvent;
    }

    @Override
    public List<Event> allEvents(int page) {
        List<Event> events = new ArrayList<>();
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        int pageSize = 10;
        int offset = (page - 1) * pageSize;

        try {
            connection = this.newConnection();
            ps = connection.prepareStatement(
                    "SELECT e.id, e.title, e.description, e.location, e.creation_time, e.date, e.views, e.capacity, " +
                            "       e.author_email, c.id AS category_id, c.name AS category_name, c.description AS category_description " +
                            "FROM events e " +
                            "JOIN categories c ON e.category_id = c.id " +
                            "ORDER BY e.date DESC, e.creation_time DESC LIMIT ? OFFSET ?"
            );
            ps.setInt(1, pageSize);
            ps.setInt(2, offset);
            rs = ps.executeQuery();

            while (rs.next()) {
                User author = new User();
                author.setEmail(rs.getString("author_email"));

                Category category = new Category(
                        rs.getInt("category_id"),
                        rs.getString("category_name"),
                        rs.getString("category_description")
                );

                Event event = new Event(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("location"),
                        rs.getTime("creation_time").toLocalTime(),
                        rs.getDate("date").toLocalDate(),
                        rs.getInt("views"),
                        author,
                        category,
                        rs.getInt("capacity")
                );

                event.setTags(this.getTags(event.getId()));

                events.add(event);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(ps);
            this.closeResultSet(rs);
            this.closeConnection(connection);
        }

        return events;
    }


    @Override
    public Event findEvent(Integer id) {
        Event event = null;
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            connection = this.newConnection();
            ps = connection.prepareStatement("SELECT e.id, e.title, e.description, e.location, e.creation_time, e.date, e.views, e.capacity, " +
                    "       e.author_email, c.id AS category_id, c.name AS category_name, c.description AS category_description " +
                    "FROM events e " +
                    "JOIN categories c ON e.category_id = c.id WHERE e.id = ?");
            ps.setInt(1, id);
            rs = ps.executeQuery();

            if (rs.next()) {
                User author = new User();
                author.setEmail(rs.getString("author_email"));

                Category category = new Category(
                        rs.getInt("category_id"),
                        rs.getString("category_name"),
                        rs.getString("category_description")
                );

                event = new Event(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("location"),
                        rs.getTime("creation_time").toLocalTime(),
                        rs.getDate("date").toLocalDate(),
                        rs.getInt("views"),
                        author,
                        category,
                        rs.getInt("capacity")
                );

                event.setTags(this.getTags(event.getId()));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(ps);
            this.closeResultSet(rs);
            this.closeConnection(connection);
        }

        return event;
    }

    @Override
    public void deleteEvent(Integer id) {
        Connection connection = null;
        PreparedStatement ps = null;

        try {
            connection = this.newConnection();

            ps = connection.prepareStatement("DELETE FROM comments WHERE event_id = ?");
            ps.setInt(1, id);
            ps.executeUpdate();
            this.closeStatement(ps);

            ps = connection.prepareStatement("DELETE FROM rsvps WHERE event_id = ?");
            ps.setInt(1, id);
            ps.executeUpdate();
            this.closeStatement(ps);

            ps = connection.prepareStatement("DELETE FROM events WHERE id = ?");
            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(ps);
            this.closeConnection(connection);
        }
    }

    @Override
    public Event updateEvent(Event event) {
        Connection connection = null;
        PreparedStatement ps = null;

        try {
            connection = this.newConnection();
            ps = connection.prepareStatement(
                    "UPDATE events SET title = ?, description = ?, location = ?, date = ?, capacity = ?, category_id = ? WHERE id = ?"
            );

            ps.setString(1, event.getTitle());
            ps.setString(2, event.getDescription());
            ps.setString(3, event.getLocation());
            ps.setDate(4, Date.valueOf(event.getDate()));
            ps.setInt(5, event.getCapacity());
            ps.setInt(6, event.getCategory().getId());
            ps.setInt(7, event.getId());

            ps.executeUpdate();

            if (event.getTags() != null) {
                List<Integer> tagIds = new ArrayList<>();
                for (Tag t : event.getTags()) {
                    tagIds.add(t.getId());
                }
                this.setTags(event.getId(), tagIds);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(ps);
            this.closeConnection(connection);
        }

        return event;
    }

    @Override
    public List<Tag> getTags(Integer eventId) {
        List<Tag> tags = new ArrayList<>();
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            connection = this.newConnection();
            ps = connection.prepareStatement(
                    "SELECT t.id, t.name FROM tags t " +
                            "JOIN event_tags et ON t.id = et.tag_id " +
                            "WHERE et.event_id = ?"
            );
            ps.setInt(1, eventId);
            rs = ps.executeQuery();

            while (rs.next()) {
                tags.add(new Tag(rs.getInt("id"), rs.getString("name")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(ps);
            this.closeResultSet(rs);
            this.closeConnection(connection);
        }

        return tags;
    }

    @Override
    public void setTags(Integer eventId, List<Integer> tagIds) {
        Connection connection = null;
        PreparedStatement ps = null;

        try {
            connection = this.newConnection();
            connection.setAutoCommit(false);

            ps = connection.prepareStatement("DELETE FROM event_tags WHERE event_id = ?");
            ps.setInt(1, eventId);
            ps.executeUpdate();
            ps.close();

            ps = connection.prepareStatement("INSERT INTO event_tags (event_id, tag_id) VALUES (?, ?)");
            for (Integer tagId : tagIds) {
                ps.setInt(1, eventId);
                ps.setInt(2, tagId);
                ps.addBatch();
            }
            ps.executeBatch();

            connection.commit();
        } catch (SQLException e) {
            if (connection != null) {
                try { connection.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
        } finally {
            if (connection != null) {
                try { connection.setAutoCommit(true); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            this.closeStatement(ps);
            this.closeConnection(connection);
        }
    }

    @Override
    public List<Event> findByTag(Integer tagId, int page) {
        List<Event> events = new ArrayList<>();
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        int pageSize = 10;
        int offset = (page - 1) * pageSize;

        try {
            connection = this.newConnection();
            ps = connection.prepareStatement(
                    "SELECT e.* FROM events e " +
                            "JOIN event_tags et ON e.id = et.event_id " +
                            "WHERE et.tag_id = ? " +
                            "ORDER BY e.creation_time DESC " +
                            "LIMIT ? OFFSET ?"
            );
            ps.setInt(1, tagId);
            ps.setInt(2, pageSize);
            ps.setInt(3, offset);
            rs = ps.executeQuery();

            while (rs.next()) {
                User author = new User();
                author.setEmail(rs.getString("author_email"));

                Event event = new Event(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("location"),
                        rs.getTime("creation_time").toLocalTime(),
                        rs.getDate("date").toLocalDate(),
                        rs.getInt("views"),
                        author,
                        new Category(rs.getInt("category_id"), null, null),
                        rs.getInt("capacity")
                );

                event.setTags(this.getTags(event.getId()));
                events.add(event);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(ps);
            this.closeResultSet(rs);
            this.closeConnection(connection);
        }

        return events;
    }

    @Override
    public List<Event> mostViewedSince(int daysBack, int limit) {
        List<Event> events = new ArrayList<>();
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            connection = this.newConnection();
            ps = connection.prepareStatement(
                    "SELECT e.*, COUNT(v.id) AS view_count " +
                            "FROM events e " +
                            "JOIN event_views v ON v.event_id = e.id " +
                            "WHERE v.created_at >= DATE_SUB(NOW(), INTERVAL ? DAY) " +
                            "GROUP BY e.id " +
                            "ORDER BY view_count DESC " +
                            "LIMIT ?"
            );
            ps.setInt(1, daysBack);
            ps.setInt(2, limit);
            rs = ps.executeQuery();

            while (rs.next()) {
                Event event = new Event(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("location"),
                        rs.getTime("creation_time").toLocalTime(),
                        rs.getDate("date").toLocalDate(),
                        rs.getInt("views"),
                        null, null, rs.getInt("capacity")
                );
                try {
                    event.setViews(rs.getInt("view_count"));
                } catch (Exception ignored) {}
                events.add(event);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(ps);
            this.closeResultSet(rs);
            this.closeConnection(connection);
        }
        return events;
    }

    @Override
    public void recordView(Integer eventId) {
        Connection connection = null;
        PreparedStatement ps = null;

        try {
            connection = this.newConnection();
            ps = connection.prepareStatement(
                    "INSERT INTO event_views (event_id, created_at) VALUES (?, NOW())"
            );
            ps.setInt(1, eventId);
            ps.executeUpdate();

            try (PreparedStatement ps2 = connection.prepareStatement(
                    "UPDATE events SET views = views + 1 WHERE id = ?")) {
                ps2.setInt(1, eventId);
                ps2.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(ps);
            this.closeConnection(connection);
        }
    }

    @Override
    public List<Event> mostReacted(int limit) {
        List<Event> events = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = this.newConnection();
            ps = conn.prepareStatement(
                    "SELECT e.*, " +
                            "       SUM(CASE WHEN r.type = 'LIKE' THEN 1 ELSE 0 END) AS likes, " +
                            "       SUM(CASE WHEN r.type = 'DISLIKE' THEN 1 ELSE 0 END) AS dislikes " +
                            "FROM events e " +
                            "LEFT JOIN reactions r ON r.target_id = e.id AND r.target_type = 'EVENT' " +
                            "GROUP BY e.id " +
                            "ORDER BY (COALESCE(likes,0) + COALESCE(dislikes,0)) DESC " +
                            "LIMIT ?"
            );
            ps.setInt(1, limit);
            rs = ps.executeQuery();

            while (rs.next()) {
                Event e = new Event();
                e.setId(rs.getInt("id"));
                e.setTitle(rs.getString("title"));
                e.setDescription(rs.getString("description"));
                e.setLocation(rs.getString("location"));
                e.setCreationTime(rs.getTime("creation_time").toLocalTime());
                e.setDate(rs.getDate("date").toLocalDate());
                e.setViews(rs.getInt("views"));
                e.setCapacity(rs.getInt("capacity"));

                e.setLikes(rs.getInt("likes"));
                e.setDislikes(rs.getInt("dislikes"));

                events.add(e);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        } finally {
            this.closeResultSet(rs);
            this.closeStatement(ps);
            this.closeConnection(conn);
        }

        return events;
    }


    @Override
    public List<Event> relatedEvents(Integer eventId, int limit) {
        List<Event> events = new ArrayList<>();
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            connection = this.newConnection();

            ps = connection.prepareStatement(
                    "SELECT DISTINCT e.* " +
                            "FROM events e " +
                            "JOIN event_tags et ON e.id = et.event_id " +
                            "WHERE et.tag_id IN (SELECT tag_id FROM event_tags WHERE event_id = ?) " +
                            "AND e.id <> ? " +
                            "ORDER BY e.creation_time DESC " +
                            "LIMIT ?"
            );
            ps.setInt(1, eventId);
            ps.setInt(2, eventId);
            ps.setInt(3, limit);

            rs = ps.executeQuery();
            while (rs.next()) {
                Event event = new Event(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("location"),
                        rs.getTime("creation_time").toLocalTime(),
                        rs.getDate("date").toLocalDate(),
                        rs.getInt("views"),
                        null, null, rs.getInt("capacity")
                );
                event.setTags(this.getTags(event.getId()));
                events.add(event);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(ps);
            this.closeResultSet(rs);
            this.closeConnection(connection);
        }

        return events;
    }

    @Override
    public List<Event> findByCategory(int categoryId, int page, int limit) {
        List<Event> events = new ArrayList<>();
        int offset = (page - 1) * limit;

        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            connection = this.newConnection();
            ps = connection.prepareStatement(
                    "SELECT * FROM events WHERE category_id = ? ORDER BY creation_time DESC LIMIT ? OFFSET ?"
            );
            ps.setInt(1, categoryId);
            ps.setInt(2, limit);
            ps.setInt(3, offset);

            rs = ps.executeQuery();
            while (rs.next()) {
                User author = new User();
                author.setEmail(rs.getString("author_email"));

                Category category = new Category();
                category.setId(rs.getInt("category_id"));

                Event event = new Event(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("location"),
                        rs.getTime("creation_time").toLocalTime(),
                        rs.getDate("date").toLocalDate(),
                        rs.getInt("views"),
                        author,
                        category,
                        rs.getInt("capacity")
                );

                event.setTags(this.getTags(event.getId()));
                events.add(event);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(ps);
            this.closeResultSet(rs);
            this.closeConnection(connection);
        }

        return events;
    }

    @Override
    public List<Event> search(String query, int page, int limit) {
        List<Event> events = new ArrayList<>();
        int offset = (page - 1) * limit;

        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            connection = this.newConnection();
            ps = connection.prepareStatement(
                    "SELECT * FROM events " +
                            "WHERE title LIKE ? OR description LIKE ? " +
                            "ORDER BY creation_time DESC " +
                            "LIMIT ? OFFSET ?"
            );
            String like = "%" + query + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setInt(3, limit);
            ps.setInt(4, offset);

            rs = ps.executeQuery();
            while (rs.next()) {
                User author = new User();
                author.setEmail(rs.getString("author_email"));

                Category category = new Category();
                category.setId(rs.getInt("category_id"));

                Event event = new Event(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("location"),
                        rs.getTime("creation_time").toLocalTime(),
                        rs.getDate("date").toLocalDate(),
                        rs.getInt("views"),
                        author,
                        category,
                        rs.getInt("capacity")
                );

                event.setTags(this.getTags(event.getId()));
                events.add(event);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(ps);
            this.closeResultSet(rs);
            this.closeConnection(connection);
        }

        return events;
    }

    @Override
    public int countSearchResults(String query) {
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        int count = 0;

        try {
            connection = this.newConnection();
            ps = connection.prepareStatement(
                    "SELECT COUNT(*) AS total FROM events " +
                            "WHERE title LIKE ? OR description LIKE ?"
            );
            String like = "%" + query + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            rs = ps.executeQuery();

            if (rs.next()) {
                count = rs.getInt("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(ps);
            this.closeResultSet(rs);
            this.closeConnection(connection);
        }

        return count;
    }

    @Override
    public int countByCategory(int categoryId) {
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        int count = 0;

        try {
            connection = this.newConnection();
            ps = connection.prepareStatement("SELECT COUNT(*) AS total FROM events WHERE category_id = ?");
            ps.setInt(1, categoryId);
            rs = ps.executeQuery();

            if (rs.next()) {
                count = rs.getInt("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(ps);
            this.closeResultSet(rs);
            this.closeConnection(connection);
        }

        return count;
    }

    @Override
    public int countByTag(int tagId) {
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        int count = 0;

        try {
            connection = this.newConnection();
            ps = connection.prepareStatement(
                    "SELECT COUNT(*) AS total FROM events e " +
                            "JOIN event_tags et ON e.id = et.event_id " +
                            "WHERE et.tag_id = ?"
            );
            ps.setInt(1, tagId);
            rs = ps.executeQuery();

            if (rs.next()) {
                count = rs.getInt("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(ps);
            this.closeResultSet(rs);
            this.closeConnection(connection);
        }

        return count;
    }


}
