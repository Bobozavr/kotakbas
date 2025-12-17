package llibraryapp.service;

import llibraryapp.*;
import java.sql.*;

public class AdminService {                 //vailable only for admin

    public static void createOperator(String u, String p){
        try(Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO users(username,password,role,subscribed) VALUES(?,?,?,?)")) {
            ps.setString(1, u);
            ps.setString(2, p);
            ps.setString(3, Role.OPERATOR.name());          //first we are convert Role.operator(object) to string  //.name method inside Enum
            ps.setBoolean(4, false);
            ps.executeUpdate();                     //execute insert
            System.out.println("Operator created: " + u);
        } catch(SQLException e){ e.printStackTrace(); }
    }

    public static void deleteUser(String u){
        try(Connection conn = Database.getConnection();
            PreparedStatement ps1 = conn.prepareStatement("SELECT role FROM users WHERE username=?")) {
            ps1.setString(1,u);
            ResultSet rs = ps1.executeQuery();                  //rs = result of execution      //cursor before of first row
            if(!rs.next()){ System.out.println("User not found."); return; }            //if( do we have any row in DB ?)
            if(Role.valueOf(rs.getString("role")) == Role.ADMIN){       //.valueOf convert from string in DB to type Enum// getString get this Type and if it admin
                System.out.println("Cannot delete admin!");                         //we use Enum for compare this more safer then string bcs small lettrs
                return;
            }

            PreparedStatement ps2 = conn.prepareStatement("DELETE FROM users WHERE username=?");
            ps2.setString(1,u);
            ps2.executeUpdate();
            System.out.println("User deleted: " + u);

        } catch(SQLException e){ e.printStackTrace(); }
    }
}
