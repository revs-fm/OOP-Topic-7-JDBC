package application;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

public class DBConnection {

    public static Connection connect() {
        try {
            Properties props = new Properties();
            InputStream input = DBConnection.class.getResourceAsStream("config.properties");
            props.load(input);

            Class.forName("org.postgresql.Driver");
            return DriverManager.getConnection(
                    props.getProperty("db.url"),
                    props.getProperty("db.user"),
                    props.getProperty("db.password")
            );
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}