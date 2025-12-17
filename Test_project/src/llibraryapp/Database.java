package llibraryapp;

import java.sql.*;

public class Database {
    private static final String URL = "jdbc:h2:./libraryDB";            //connect h2 to project
    private static final String USER = "sa";            //standart login
    private static final String PASS = "";          //empty password

    public static Connection getConnection() throws SQLException {          //static bcs method  initilizat without object
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public static void init() {
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {        //try )close when block end //crate object which can execute SQL  ST
            st.execute("CREATE TABLE IF NOT EXISTS users(" +
                    "username VARCHAR(50) PRIMARY KEY," +
                    "password VARCHAR(50)," +
                    "role VARCHAR(20)," +
                    "subscribed BOOLEAN)");

            st.execute("CREATE TABLE IF NOT EXISTS books(" +
                    "inventory VARCHAR(20) PRIMARY KEY," +
                    "title VARCHAR(100)," +
                    "author VARCHAR(100)," +
                    "genre VARCHAR(50)," +
                    "state VARCHAR(20)," +
                    "archived BOOLEAN," +
                    "damaged BOOLEAN)");

            st.execute("CREATE TABLE IF NOT EXISTS loans(" +
                    "id IDENTITY PRIMARY KEY," +                                        //automatic numeration ++
                    "book_inventory VARCHAR(20)," +
                    "reader_username VARCHAR(50)," +
                    "loan_type VARCHAR(20)," +
                    "date DATE," +
                    "due DATE," +
                    "returned DATE)");                      // can be null

            st.execute("CREATE TABLE IF NOT EXISTS forms(" +
                    "id IDENTITY PRIMARY KEY," +
                    "content VARCHAR(255))");

            st.execute("CREATE TABLE IF NOT EXISTS notifications(" +
                    "id IDENTITY PRIMARY KEY," +
                    "message VARCHAR(255))");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
