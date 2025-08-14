package org.example.util;

import java.sql.*;

public class DBConnection {
    private static Connection connection;
    static {
        try {
            Class.forName("org.postgresql.Driver");
            connection = DriverManager.getConnection("jdbc:postgresql://dpg-d2erohk9c44c739arr00-a.oregon-postgres.render.com/nurulloh_muhammadali_exam_6","exam_user","SMO1F7kdJ0rZA2gMCDXwEV9oJyKa6W3z");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public static Statement getStatement() {
        try {
            return connection.createStatement();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

}
