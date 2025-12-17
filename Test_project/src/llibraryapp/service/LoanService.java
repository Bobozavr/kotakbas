package llibraryapp.service;

import llibraryapp.*;
import java.sql.*;
import java.time.LocalDate;

public class LoanService {

    public static void lend(String i,String u,LoanType t){
        try(Connection conn = Database.getConnection()){

            // searching for book we start with inventory
            PreparedStatement pb = conn.prepareStatement("SELECT * FROM books WHERE inventory=?");
            pb.setString(1,i);
            ResultSet rb = pb.executeQuery();
            if(!rb.next()){ System.out.println("Book not found."); return; }        //do we have a book?       //,next put cursor to first row
            boolean damaged = rb.getBoolean("damaged");         //rb result of table        //getboolean and getstring copy data to Java
            boolean archived = rb.getBoolean("archived");
            String state = rb.getString("state");           //taking "AVAILABLE", "LENT" etc,
            if(damaged){
                System.out.println("Book damaged.");
                return;
            }
            if(t==LoanType.TAKEOUT && archived){
                System.out.println("Archived books cannot be taken home.");
                return;
            }
            if(!state.equals(BookState.AVAILABLE.name())){
                System.out.println("Book unavailable.");
                return;
            }

            // checking for subs
            PreparedStatement pu = conn.prepareStatement("SELECT subscribed FROM users WHERE username=?");
            pu.setString(1,u);
            ResultSet ru = pu.executeQuery();       //sata of users
            if(!ru.next() || !ru.getBoolean("subscribed")){ System.out.println("Reader not subscribed."); return; }     //if he hasn;t subscribe and if he not exist

            LocalDate date = LocalDate.now();       //date at the moment
            LocalDate due = (t==LoanType.TAKEOUT) ? date.plusDays(14) : date;

            PreparedStatement pl = conn.prepareStatement(       //insert to DB
                    "INSERT INTO loans(book_inventory,reader_username,loan_type,date,due) VALUES(?,?,?,?,?)");
            pl.setString(1,i);
            pl.setString(2,u);
            pl.setString(3,t.name());           //t.name =LoanType.TAKEOUT  "TAKEOUT //LoanType.READING_ROOM  "READING_ROOM" we convert bcs in DB string not type
            pl.setDate(4, Date.valueOf(date));
            pl.setDate(5, Date.valueOf(due));
            pl.executeUpdate();

            //update //rewrite type of boook
            PreparedStatement ps = conn.prepareStatement("UPDATE books SET state=? WHERE inventory=?");
            ps.setString(1, t==LoanType.READING_ROOM?BookState.READING_ROOM.name():BookState.LENT.name());
            ps.setString(2,i);
            ps.executeUpdate();

            System.out.println("Book lent: " + i + " to " + u);

        } catch(SQLException e){ e.printStackTrace(); }
    }

    public static void returnBook(String i,String u){
        try(Connection conn = Database.getConnection()){
            PreparedStatement pl = conn.prepareStatement(
                    "SELECT * FROM loans WHERE book_inventory=? AND reader_username=? AND returned IS NULL");
            pl.setString(1,i);
            pl.setString(2,u);
            ResultSet rl = pl.executeQuery();
            if(!rl.next()){ System.out.println("No active loan."); return; }
            //update date
            int loanId = rl.getInt("id");       //take id of lend to which update       //rl = resultset of our select
            PreparedStatement ps = conn.prepareStatement("UPDATE loans SET returned=? WHERE id=?");
            ps.setDate(1, Date.valueOf(LocalDate.now()));       //convert LocalDAte to object java.sql.Date which save date in correct form for SQL date
            ps.setInt(2,loanId);
            ps.executeUpdate();
            //update state of book
            PreparedStatement pb = conn.prepareStatement("UPDATE books SET state=? WHERE inventory=?");
            pb.setString(1,BookState.AVAILABLE.name());
            pb.setString(2,i);
            pb.executeUpdate();

            System.out.println("Book returned: " + i);

        } catch(SQLException e){ e.printStackTrace(); }
    }
}
