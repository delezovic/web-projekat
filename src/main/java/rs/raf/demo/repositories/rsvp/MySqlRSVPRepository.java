package rs.raf.demo.repositories.rsvp;

import rs.raf.demo.entities.RSVP;
import rs.raf.demo.repositories.MySqlAbstractRepository;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MySqlRSVPRepository extends MySqlAbstractRepository implements RSVPRepository {

    @Override
    public RSVP addRSVP(RSVP rsvp) throws Exception {
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            connection = this.newConnection();
            String[] generatedColumns = {"id"};
            ps = connection.prepareStatement(
                    "INSERT INTO rsvps (email, event_id, application_date) VALUES (?, ?, ?)",
                    generatedColumns
            );
            ps.setString(1, rsvp.getEmail());
            ps.setInt(2, rsvp.getEvent());
            ps.setTimestamp(3, Timestamp.valueOf(rsvp.getApplicationDate()));

            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                rsvp.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(ps);
            this.closeResultSet(rs);
            this.closeConnection(connection);
        }

        return rsvp;
    }

    @Override
    public List<RSVP> findByEvent(Integer eventId, int page) {
        List<RSVP> rsvps = new ArrayList<>();
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        int pageSize = 10;
        int offset = (page - 1) * pageSize;

        try {
            connection = this.newConnection();
            ps = connection.prepareStatement(
                    "SELECT * FROM rsvps WHERE event_id = ? ORDER BY application_date DESC LIMIT ? OFFSET ?"
            );
            ps.setInt(1, eventId);
            ps.setInt(2, pageSize);
            ps.setInt(3, offset);
            rs = ps.executeQuery();

            while (rs.next()) {
                RSVP r = new RSVP(
                        rs.getInt("id"),
                        rs.getString("email"),
                        rs.getInt("event_id"),
                        rs.getTimestamp("application_date").toLocalDateTime()
                );
                rsvps.add(r);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(ps);
            this.closeResultSet(rs);
            this.closeConnection(connection);
        }

        return rsvps;
    }

    @Override
    public int countRSVPs(Integer eventId) {
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        int count = 0;

        try {
            connection = this.newConnection();
            ps = connection.prepareStatement(
                    "SELECT COUNT(*) as total FROM rsvps WHERE event_id = ?"
            );
            ps.setInt(1, eventId);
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
