package rs.raf.demo.repositories.comment;

import rs.raf.demo.entities.Comment;
import rs.raf.demo.repositories.MySqlAbstractRepository;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MySqlCommentRepository extends MySqlAbstractRepository implements CommentRepository {

    @Override
    public Comment addComment(Comment comment) {
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            connection = this.newConnection();
            String[] generatedColumns = {"id"};
            ps = connection.prepareStatement(
                    "INSERT INTO comments (name, content, creation_date, event_id, likes, dislikes) VALUES (?, ?, ?, ?, ?, ?)",
                    generatedColumns
            );
            ps.setString(1, comment.getName());
            ps.setString(2, comment.getContent());
            ps.setDate(3, Date.valueOf(LocalDate.now()));
            ps.setInt(4, comment.getEvent());
            ps.setInt(5, 0);
            ps.setInt(6, 0);

            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                comment.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(ps);
            this.closeResultSet(rs);
            this.closeConnection(connection);
        }

        return comment;
    }

    @Override
    public List<Comment> findCommentsByEvent(Integer eventId, int page) {
        List<Comment> comments = new ArrayList<>();
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        int pageSize = 10;
        int offset = (page - 1) * pageSize;

        try {
            connection = this.newConnection();
            ps = connection.prepareStatement(
                    "SELECT * FROM comments WHERE event_id = ? ORDER BY creation_date DESC LIMIT ? OFFSET ?"
            );
            ps.setInt(1, eventId);
            ps.setInt(2, pageSize);
            ps.setInt(3, offset);
            rs = ps.executeQuery();

            while (rs.next()) {
                Comment c = new Comment(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("content"),
                        rs.getDate("creation_date").toLocalDate(),
                        rs.getInt("event_id"),
                        rs.getInt("likes"),
                        rs.getInt("dislikes")
                );
                comments.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(ps);
            this.closeResultSet(rs);
            this.closeConnection(connection);
        }

        return comments;
    }

    @Override
    public void deleteComment(Integer id) {
        Connection connection = null;
        PreparedStatement ps = null;
        try {
            connection = this.newConnection();
            ps = connection.prepareStatement("DELETE FROM comments WHERE id = ?");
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
    public Comment updateComment(Comment comment) {
        Connection connection = null;
        PreparedStatement ps = null;
        try {
            connection = this.newConnection();
            ps = connection.prepareStatement(
                    "UPDATE comments SET name = ?, content = ?, likes = ?, dislikes = ? WHERE id = ?"
            );
            ps.setString(1, comment.getName());
            ps.setString(2, comment.getContent());
            ps.setInt(3, comment.getLikes());
            ps.setInt(4, comment.getDislikes());
            ps.setInt(5, comment.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(ps);
            this.closeConnection(connection);
        }
        return comment;
    }

    @Override
    public Comment findComment(Integer id) {
        Comment comment = null;
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            connection = this.newConnection();
            ps = connection.prepareStatement("SELECT * FROM comments WHERE id = ?");
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                comment = new Comment(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("content"),
                        rs.getDate("creation_date").toLocalDate(),
                        rs.getInt("event_id"),
                        rs.getInt("likes"),
                        rs.getInt("dislikes")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(ps);
            this.closeResultSet(rs);
            this.closeConnection(connection);
        }
        return comment;
    }
}
