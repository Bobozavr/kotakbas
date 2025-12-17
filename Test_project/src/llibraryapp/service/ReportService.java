package llibraryapp.service;

import llibraryapp.*;
import java.sql.*;

public class ReportService {

    public static void showBooks(){
        try(Connection conn = Database.getConnection();
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM books")) {
            while(rs.next()){
                System.out.println(rs.getString("inventory") + ": " + rs.getString("title") +
                        " / " + rs.getString("author") + " [" + rs.getString("genre") + "] state=" +
                        rs.getString("state") +
                        (rs.getBoolean("archived")?" (ARCHIVED)":"") +
                        (rs.getBoolean("damaged")?" (DAMAGED)":""));
            }
        } catch(SQLException e){ e.printStackTrace(); }
    }


    public static void showUserRating() {
        System.out.println("\n--- USER RATING ---");
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT u.username, u.role, u.subscribed, " +      //take u,r,sub          //left join with loan tb takes all book which was taken
                             "SUM(CASE WHEN l.returned IS NOT NULL AND l.returned > l.due THEN 1 ELSE 0 END) AS late_count " +      // how many user return book after due
                             "FROM users u LEFT JOIN loans l ON u.username = l.reader_username " +
                             "WHERE u.role='READER' " +
                             "GROUP BY u.username, u.role, u.subscribed"
             )) {

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String username = rs.getString("username");
                int lateCount = rs.getInt("late_count");    //our SQL
                String rating = lateCount == 0 ? "LOYAL" : "NON-LOYAL";
                System.out.println(username + " | late returns: " + lateCount + " | rating: " + rating);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }



    public static void showUsers(){
        try(Connection conn = Database.getConnection();
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM users")) {
            while(rs.next()){
                System.out.println(rs.getString("username") + " (" + rs.getString("role") +
                        "), subscribed=" + rs.getBoolean("subscribed"));
            }
        } catch(SQLException e){ e.printStackTrace(); }
    }

    public static void showLoans(){
        try(Connection conn = Database.getConnection();
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM loans")) {
            while(rs.next()){
                System.out.println("Loan: " + rs.getString("book_inventory") + " → " +
                        rs.getString("reader_username") + " | type=" + rs.getString("loan_type") +
                        " | due=" + rs.getDate("due") +
                        (rs.getDate("returned")!=null?" | returned="+rs.getDate("returned"):""));   //if returned add date of return
            }
        } catch(SQLException e){ e.printStackTrace(); }
    }

    public static void showForms(){
        try(Connection conn = Database.getConnection();
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM forms")) {
            while(rs.next()){
                System.out.println("Form: " + rs.getString("content"));
            }
        } catch(SQLException e){ e.printStackTrace(); }
    }

    public static void showNotifications(){
        try(Connection conn = Database.getConnection();
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM notifications")) {
            while(rs.next()){
                System.out.println("Notification: " + rs.getString("message"));
            }
        } catch(SQLException e){ e.printStackTrace(); }
    }
}
