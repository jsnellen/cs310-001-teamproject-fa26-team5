package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import java.sql.*;
import java.util.HashMap;

public class ShiftDAO {

    private static final String QUERY_FIND =
            "SELECT * FROM shift WHERE id = ?";

    private static final String QUERY_FIND_BY_BADGE =
            "SELECT shiftid FROM employee WHERE badgeid = ?";

    private final DAOFactory daoFactory;

    ShiftDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    public Shift find(int id) {

        Connection conn = daoFactory.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(QUERY_FIND)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    HashMap<String, String> ruleSet = new HashMap<>();
                    ResultSetMetaData metadata = rs.getMetaData();

                    for (int i = 1; i <= metadata.getColumnCount(); i++) {
                        ruleSet.put(
                                metadata.getColumnName(i),
                                rs.getString(i)
                        );
                    }

                    return new Shift(ruleSet);
                }
            }

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        return null;
    }

    public Shift find(Badge badge) {

        if (badge == null) {
            return null;
        }

        Integer shiftId = null;
        Connection conn = daoFactory.getConnection();

        try (PreparedStatement ps =
                conn.prepareStatement(QUERY_FIND_BY_BADGE)) {

            ps.setString(1, badge.getId());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    int value = rs.getInt("shiftid");

                    if (!rs.wasNull()) {
                        shiftId = value;
                    }
                }
            }

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        return shiftId == null ? null : find(shiftId);
    }

}