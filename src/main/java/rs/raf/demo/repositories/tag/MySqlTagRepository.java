package rs.raf.demo.repositories.tag;

import rs.raf.demo.entities.Tag;
import rs.raf.demo.repositories.MySqlAbstractRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MySqlTagRepository extends MySqlAbstractRepository implements TagRepository {

    @Override
    public Tag addTag(Tag tag) {
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            connection = this.newConnection();
            String[] generatedColumns = {"id"};
            ps = connection.prepareStatement(
                    "INSERT INTO tags (name) VALUES (?)", generatedColumns
            );
            ps.setString(1, tag.getName());
            ps.executeUpdate();

            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                tag.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(ps);
            this.closeResultSet(rs);
            this.closeConnection(connection);
        }

        return tag;
    }

    @Override
    public List<Tag> allTags(int page) {
        List<Tag> tags = new ArrayList<>();
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        int pageSize = 10;
        int offset = (page - 1) * pageSize;

        try {
            connection = this.newConnection();
            ps = connection.prepareStatement(
                    "SELECT * FROM tags LIMIT ? OFFSET ?"
            );
            ps.setInt(1, pageSize);
            ps.setInt(2, offset);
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
    public Tag findTag(Integer id) {
        Tag tag = null;
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            connection = this.newConnection();
            ps = connection.prepareStatement("SELECT * FROM tags WHERE id = ?");
            ps.setInt(1, id);
            rs = ps.executeQuery();

            if (rs.next()) {
                tag = new Tag(rs.getInt("id"), rs.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(ps);
            this.closeResultSet(rs);
            this.closeConnection(connection);
        }

        return tag;
    }

    @Override
    public Tag findByName(String name) {
        Tag tag = null;
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            connection = this.newConnection();
            ps = connection.prepareStatement("SELECT * FROM tags WHERE name = ?");
            ps.setString(1, name);
            rs = ps.executeQuery();

            if (rs.next()) {
                tag = new Tag(rs.getInt("id"), rs.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(ps);
            this.closeResultSet(rs);
            this.closeConnection(connection);
        }

        return tag;
    }

    @Override
    public void deleteTag(Integer id) {
        Connection connection = null;
        PreparedStatement ps = null;

        try {
            connection = this.newConnection();
            ps = connection.prepareStatement("DELETE FROM tags WHERE id = ?");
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
    public Tag updateTag(Tag tag) {
        Connection connection = null;
        PreparedStatement ps = null;

        try {
            connection = this.newConnection();
            ps = connection.prepareStatement("UPDATE tags SET name = ? WHERE id = ?");
            ps.setString(1, tag.getName());
            ps.setInt(2, tag.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(ps);
            this.closeConnection(connection);
        }

        return tag;
    }
}
