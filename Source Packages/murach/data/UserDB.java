package murach.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import murach.business.User;

public class UserDB {
    private static String lastError = null;

    public static String getLastError() {
        return lastError;
    }

    public static int insert(User user) {
        lastError = null;
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;

        if (connection == null) {
            lastError = pool.getLastError() != null
                    ? pool.getLastError()
                    : "PostgreSQL connection is unavailable.";
            System.err.println("Cannot execute database insert: " + lastError);
            return 0;
        }

        String query = "INSERT INTO \"User\" (Email, FirstName, LastName) "
                     + "VALUES (?, ?, ?)";
        try {
            ps = connection.prepareStatement(query);
            ps.setString(1, user.getEmail());
            ps.setString(2, user.getFirstName());
            ps.setString(3, user.getLastName());
            return ps.executeUpdate();
        } catch (SQLException e) {
            lastError = e.getMessage();
            System.out.println(e);
            return 0;
        } finally {
            DBUtil.closePreparedStatement(ps);
            pool.freeConnection(connection);
        }
    }

    public static boolean emailExists(String email) {
        lastError = null;
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;

        if (connection == null) {
            lastError = pool.getLastError() != null
                    ? pool.getLastError()
                    : "PostgreSQL connection is unavailable.";
            System.err.println("Cannot check email: " + lastError);
            return false;
        }

        String query = "SELECT Email FROM \"User\" WHERE Email = ?";
        try {
            ps = connection.prepareStatement(query);
            ps.setString(1, email);
            rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            lastError = e.getMessage();
            System.out.println(e);
            return false;
        } finally {
            DBUtil.closeResultSet(rs);
            DBUtil.closePreparedStatement(ps);
            pool.freeConnection(connection);
        }
    }
}