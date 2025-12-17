package llibraryapp.service;

import llibraryapp.*;
import java.sql.*;

public class OperatorService {


    public static void subscribeReader(String u, String p){
        User r = new User(u, p, Role.READER, true);     //create new User u,p,roale and sub by default
        try(Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO users(username,password,role,subscribed) VALUES(?,?,?,?)")) {
            ps.setString(1, u);
            ps.setString(2, p);
            ps.setString(3, Role.READER.name());
            ps.setBoolean(4, true);
            ps.executeUpdate();
            //form of subscribe
            PreparedStatement pf = conn.prepareStatement("INSERT INTO forms(content) VALUES(?)");
            pf.setString(1, "Reader subscription form: " + u);
            pf.executeUpdate();

            System.out.println("Reader subscribed: " + u);
            NotificationService.addNotification("New reader subscription created: " + u);
        } catch(SQLException e){ e.printStackTrace(); }
    }

    // Добавление книги
    public static void addBook(String i,String t,String a,String g){
        try(Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO books(inventory,title,author,genre,state,archived,damaged) VALUES(?,?,?,?,?,?,?)")) {
            ps.setString(1,i);
            ps.setString(2,t);
            ps.setString(3,a);
            ps.setString(4,g);
            ps.setString(5, BookState.AVAILABLE.name());
            ps.setBoolean(6,false);
            ps.setBoolean(7,false);
            ps.executeUpdate();
            System.out.println("Book added: " + t);
            NotificationService.addNotification("New book added: " + t + " (Inventory: " + i + ")");
        } catch(SQLException e){ e.printStackTrace(); }
    }

    //
    public static void writeOffBook(String i){
        try(Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement("UPDATE books SET damaged=? WHERE inventory=?")) {
            ps.setBoolean(1,true);      //we damaged the book
            ps.setString(2,i);
            int updated = ps.executeUpdate();       //we saved to check is it updated or no//update value of row
            if(updated>0)
            {
                System.out.println("Book damaged: " + i);
                NotificationService.addNotification("Book marked as damaged: " + i);
            }
            else System.out.println("Book not found.");
        } catch(SQLException e){ e.printStackTrace(); }
    }

    // archive
    public static void archiveBook(String i){
        try(Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement("UPDATE books SET archived=? WHERE inventory=?")) {
            ps.setBoolean(1,true);
            ps.setString(2,i);
            int updated = ps.executeUpdate();
            if(updated>0) {
                System.out.println("Book archived: " + i);
                NotificationService.addNotification("Book archived: " + i);
            } else System.out.println("Book not found.");

        } catch(SQLException e){ e.printStackTrace(); }
    }
}
