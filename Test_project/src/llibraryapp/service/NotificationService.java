package llibraryapp.service;

import llibraryapp.*;
import java.sql.*;

public class NotificationService {
        //this is just to call in main notification
    public static void addNotification(String message){
        try(Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement("INSERT INTO notifications(message) VALUES(?)")) {
            ps.setString(1,message);
            ps.executeUpdate();
        } catch(SQLException e){ e.printStackTrace(); }
    }
}
