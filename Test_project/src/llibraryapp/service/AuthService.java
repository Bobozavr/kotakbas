package llibraryapp.service;

import llibraryapp.*;
import java.sql.*;

public class AuthService {
    public static User login(String u, String p){
        try(Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE username=? AND password=?")) {
            ps.setString(1, u);
            ps.setString(2, p);
            ResultSet rs = ps.executeQuery();           //ResultSet return data from table to rs //only for reading from DB
            if(rs.next()){
                return new User(                            //here we are checking do we have user in DB which was written from upside
                        rs.getString("username"),
                        rs.getString("password"),
                        Role.valueOf(rs.getString("role")),     //convert row from DB to enum
                        rs.getBoolean("subscribed")
                );
            }
        } catch(SQLException e){ e.printStackTrace(); }
        return null;
    }
}
