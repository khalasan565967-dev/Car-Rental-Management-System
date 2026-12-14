package Controller;

import Model.UserManager;
import database.DataBaseConnection;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LoginController {

    // READ / AUTHENTICATE
    public boolean login(String username, String password) throws SQLException {
        if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {
            return false;
        }

        UserManager user = new UserManager();
        user.setUsername(username.trim());
        user.setPassword(password);

        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = DataBaseConnection.getConnection()) {
            if (conn == null) {
                throw new SQLException("Unable to connect to the database.");
            }

            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setString(1, user.getUsername());

                try (ResultSet rs = pst.executeQuery()) {
                    if (!rs.next()) {
                        return false;
                    }

                    String storedPassword = extractPasswordValue(rs);
                    if (storedPassword == null) {
                        throw new SQLException("Could not locate a password column in `users`.");
                    }

                    boolean matches = storedPassword.equals(password)
                            || (storedPassword.length() == 64
                                && storedPassword.equalsIgnoreCase(sha256(password)));

                    if (matches) {
                        populateUserModel(rs, user);
                        return true;
                    }
                    return false;
                }
            }
        }
    }

    // CREATE ACCOUNT
    public boolean register(String fullName, String username, String password) throws SQLException {
        if (fullName == null || fullName.trim().isEmpty()
                || username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {
            return false;
        }

        UserManager newUser = new UserManager(fullName.trim(), username.trim(), password);

        if (usernameExists(newUser.getUsername())) {
            return false;
        }

        try (Connection conn = DataBaseConnection.getConnection()) {
            if (conn == null) {
                throw new SQLException("Unable to connect to the database.");
            }

            String fullNameCol = null;
            String usernameCol = "username";
            String passwordCol = null;

            try (PreparedStatement pst = conn.prepareStatement("SHOW COLUMNS FROM users");
                 ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {
                    String field = rs.getString("Field");
                    if (field == null) continue;
                    String lower = field.toLowerCase();

                    if (lower.equals("full_name") || lower.equals("fullname") || lower.equals("name")) {
                        fullNameCol = field;
                    } else if (lower.equals("username") || lower.equals("user_name")) {
                        usernameCol = field;
                    } else if (lower.contains("pass") || lower.contains("pwd") || lower.contains("hash")) {
                        passwordCol = field;
                    }
                }
            }

            if (passwordCol == null) {
                throw new SQLException("No password column found in the `users` table.");
            }

            List<String> cols = new ArrayList<>();
            List<String> vals = new ArrayList<>();

            if (fullNameCol != null) {
                cols.add("`" + fullNameCol + "`");
                vals.add(newUser.getFullName());
            }
            cols.add("`" + usernameCol + "`");
            vals.add(newUser.getUsername());
            cols.add("`" + passwordCol + "`");
            vals.add(newUser.getPassword());

            String placeholders = String.join(", ", java.util.Collections.nCopies(cols.size(), "?"));
            String sql = "INSERT INTO users (" + String.join(", ", cols) + ") VALUES (" + placeholders + ")";

            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                for (int i = 0; i < vals.size(); i++) {
                    pst.setString(i + 1, vals.get(i));
                }
                return pst.executeUpdate() > 0;
            }
        }
    }

    // CHECK DUPLICATE USERNAME
    public boolean usernameExists(String username) throws SQLException {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }

        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";

        try (Connection conn = DataBaseConnection.getConnection()) {
            if (conn == null) {
                throw new SQLException("Unable to connect to the database.");
            }

            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setString(1, username.trim());

                try (ResultSet rs = pst.executeQuery()) {
                    return rs.next() && rs.getInt(1) > 0;
                }
            }
        }
    }

    private String extractPasswordValue(ResultSet rs) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        int count = meta.getColumnCount();
        String fallback = null;

        for (int i = 1; i <= count; i++) {
            String col = meta.getColumnLabel(i);
            String lower = col.toLowerCase();

            if (lower.contains("pass") || lower.contains("pwd") || lower.contains("hash")) {
                return rs.getString(i);
            }
            if (fallback == null
                    && !lower.contains("id")
                    && !lower.contains("user")
                    && !lower.contains("name")
                    && !lower.contains("email")
                    && !lower.contains("role")
                    && !lower.contains("date")
                    && !lower.contains("created")) {
                fallback = rs.getString(i);
            }
        }
        return fallback;
    }

    private void populateUserModel(ResultSet rs, UserManager user) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        for (int i = 1; i <= meta.getColumnCount(); i++) {
            String lower = meta.getColumnLabel(i).toLowerCase();
            if (lower.equals("user_id") || lower.equals("id")) {
                user.setUserId(rs.getInt(i));
            } else if (lower.equals("full_name") || lower.equals("fullname") || lower.equals("name")) {
                user.setFullName(rs.getString(i));
            }
        }
    }

    private String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            return input;
        }
    }
}