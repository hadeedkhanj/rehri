package src.rehri.data;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// the only class that knows how to reach MySQL
public class Database {
    // where the database is: this computer, port 3306, database "rehri"
    private static final String URL = "jdbc:mysql://localhost:3306/rehri";
    private static final String USER = "root";

    // this will open a new connection
    // whoever calls this must close it
    public static Connection connect() throws SQLException, IOException {
        
        String password = Files.readString(Path.of("db_password.txt")).trim();
        return DriverManager.getConnection(URL, USER, password);
    }

    // temporary test
    public static void main(String[] args) throws Exception {
        try (Connection connection = connect()) {
            System.out.println("Connected to MySQL!");
        }
    }
}
