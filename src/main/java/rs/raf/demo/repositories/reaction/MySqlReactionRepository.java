package rs.raf.demo.repositories.reaction;

import rs.raf.demo.entities.Reaction;
import rs.raf.demo.entities.reaction.ReactionType;
import rs.raf.demo.entities.reaction.TargetType;
import rs.raf.demo.repositories.MySqlAbstractRepository;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MySqlReactionRepository extends MySqlAbstractRepository implements ReactionRepository {

    @Override
    public Reaction addOrUpdate(Reaction reaction) throws Exception {
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            connection = this.newConnection();

            ps = connection.prepareStatement(
                    "INSERT INTO reactions (email, target_id, target_type, type, created_at) " +
                            "VALUES (?, ?, ?, ?, ?) " +
                            "ON DUPLICATE KEY UPDATE type = VALUES(type), created_at = VALUES(created_at)",
                    Statement.RETURN_GENERATED_KEYS
            );

            ps.setString(1, reaction.getEmail());
            ps.setInt(2, reaction.getTargetId());
            ps.setString(3, reaction.getTargetType().name());
            ps.setString(4, reaction.getType().name());
            ps.setTimestamp(5, Timestamp.valueOf(reaction.getCreatedAt()));
            ps.executeUpdate();

            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                reaction.setId(rs.getInt(1));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new Exception("greska u dodavanju reakcije");
        } finally {
            this.closeStatement(ps);
            this.closeResultSet(rs);
            this.closeConnection(connection);
        }

        return reaction;
    }

    @Override
    public List<Reaction> findByTarget(Integer targetId, TargetType targetType, int page) {
        List<Reaction> reactions = new ArrayList<>();
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        int pageSize = 10;
        int offset = (page - 1) * pageSize;

        try {
            connection = this.newConnection();
            ps = connection.prepareStatement(
                    "SELECT * FROM reactions WHERE target_id = ? AND target_type = ? ORDER BY created_at DESC LIMIT ? OFFSET ?"
            );
            ps.setInt(1, targetId);
            ps.setString(2, targetType.name());
            ps.setInt(3, pageSize);
            ps.setInt(4, offset);

            rs = ps.executeQuery();
            while (rs.next()) {
                Reaction r = new Reaction(
                        rs.getInt("id"),
                        rs.getString("email"),
                        rs.getInt("target_id"),
                        ReactionType.valueOf(rs.getString("type")),
                        TargetType.valueOf(rs.getString("target_type")),
                        rs.getTimestamp("created_at").toLocalDateTime()
                );
                reactions.add(r);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(ps);
            this.closeResultSet(rs);
            this.closeConnection(connection);
        }

        return reactions;
    }

    @Override
    public int countReactions(Integer targetId, TargetType targetType, ReactionType type) {
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        int count = 0;

        try {
            connection = this.newConnection();
            ps = connection.prepareStatement(
                    "SELECT COUNT(*) as total FROM reactions WHERE target_id = ? AND target_type = ? AND type = ?"
            );
            ps.setInt(1, targetId);
            ps.setString(2, targetType.name());
            ps.setString(3, type.name());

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
