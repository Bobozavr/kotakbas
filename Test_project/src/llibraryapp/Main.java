package llibraryapp;

import llibraryapp.service.*;       //connect all srvice for see their
import java.util.Scanner;   //input

public class Main {
    static Scanner sc = new Scanner(System.in);   //congratilaion we can read all

    public static void main(String[] args){
        Database.init();            // our DB

        // Conn and create admin
        try(var conn = Database.getConnection();
            var rs = conn.createStatement().executeQuery("SELECT * FROM users WHERE role='ADMIN'")) {       //do we have admin or no //rc - Result set saved data in table
            if(!rs.next()){         //if empty create
                var ps = conn.prepareStatement("INSERT INTO users(username,password,role,subscribed) VALUES('admin','admin','ADMIN',true)");
                ps.executeUpdate();
            }
        } catch(Exception e){ e.printStackTrace(); }        //try var conn auth close connect

        while(true){
            System.out.println("\nLOGIN");
            System.out.print("Username: "); String u=sc.nextLine();
            System.out.print("Password: "); String p=sc.nextLine();
            User user = AuthService.login(u,p);         // checking data in BD from login tb
            if(user==null){ System.out.println("Wrong!"); continue; }

            switch(user.role){
                case ADMIN -> adminMenu();         //-> ==( user.role == Role.ADMIN)
                case OPERATOR -> operatorMenu();
                case READER -> readerMenu(user);
            }
        }
    }


    static void adminMenu(){
        while(true){
            System.out.println("\n--- ADMIN ---");
            System.out.println("1. Create operator");
            System.out.println("2. Delete user");
            System.out.println("3. Show users");
            System.out.println("4. UserRating");
            System.out.println("5. Show loans");
            System.out.println("6. Show forms");
            System.out.println("7. Show notifications");
            System.out.println("0. Logout");
            switch(sc.nextLine()){
                case "1" -> {
                    System.out.print("Operator username: "); String u = sc.nextLine();  //return all row  sc name from keyb
                    System.out.print("Password: "); String p = sc.nextLine();
                    AdminService.createOperator(u,p);
                }
                case "2" -> {
                    System.out.print("Username to delete: "); String u = sc.nextLine();
                    AdminService.deleteUser(u);
                }
                case "3" -> ReportService.showUsers();
                case "4" -> ReportService.showUserRating();
                case "5" -> ReportService.showLoans();
                case "6" -> ReportService.showForms();
                case "7" -> ReportService.showNotifications();
                case "0" -> { return; }
                default -> System.out.println("Invalid option.");
            }
        }
    }


    static void operatorMenu(){
        while(true){
            System.out.println("\n--- OPERATOR ---");
            System.out.println("1. Subscribe reader");
            System.out.println("2. Add book");
            System.out.println("3. Write off book");
            System.out.println("4. Archive book");
            System.out.println("5. Lend book");
            System.out.println("6. Return book");
            System.out.println("7. Show books");
            System.out.println("0. Logout");

            switch(sc.nextLine()){
                case "1" -> {
                    System.out.print("Reader username: "); String u=sc.nextLine();
                    System.out.print("Password: "); String p=sc.nextLine();
                    OperatorService.subscribeReader(u,p);       //crearing readr
                }
                case "2" -> {
                    System.out.print("Inventory: "); String i=sc.nextLine();
                    System.out.print("Title: "); String t=sc.nextLine();
                    System.out.print("Author: "); String a=sc.nextLine();
                    System.out.print("Genre: "); String g=sc.nextLine();
                    OperatorService.addBook(i,t,a,g);
                }
                case "3" -> {
                    System.out.print("Inventory: "); String i = sc.nextLine();
                    OperatorService.writeOffBook(i);
                }
                case "4" -> {
                    System.out.print("Inventory: "); String i = sc.nextLine();
                    OperatorService.archiveBook(i);
                }
                case "5" -> {
                    System.out.print("Inventory: "); String i = sc.nextLine();
                    System.out.print("Reader username: "); String u = sc.nextLine();
                    System.out.print("Type (1=TAKEOUT, 2=READING_ROOM): ");
                    LoanType t = sc.nextLine().equals("1") ? LoanType.TAKEOUT : LoanType.READING_ROOM;
                    LoanService.lend(i,u,t);
                }
                case "6" -> {
                    System.out.print("Inventory: "); String i = sc.nextLine();
                    System.out.print("Reader username: "); String u = sc.nextLine();
                    LoanService.returnBook(i,u);
                }
                case "7" -> ReportService.showBooks();
                case "0" -> { return; }
                default -> System.out.println("Invalid option.");
            }
        }
    }


    static void readerMenu(User user){
        while(true){
            System.out.println("\n--- READER ---");
            System.out.println("1. Borrow book");
            System.out.println("2. Return book");
            System.out.println("3. My loans");
            System.out.println("0. Logout");

            switch(sc.nextLine()){
                case "1" -> {
                    System.out.print("Inventory: "); String i=sc.nextLine();
                    LoanService.lend(i,user.username,LoanType.TAKEOUT);
                }
                case "2" -> {
                    System.out.print("Inventory: "); String i=sc.nextLine();
                    LoanService.returnBook(i,user.username);
                }
                case "3" -> {
                    try(var conn = Database.getConnection();
                        var ps = conn.prepareStatement("SELECT * FROM loans WHERE reader_username=?")) {        //prepareStatement we use to not have SQL
                                                                                                                    // attack and same sql with difftrent parametrs
                        ps.setString(1,user.username);          //for PLSholder
                        var rs = ps.executeQuery();
                        while(rs.next()){       //move to the next line searching
                            System.out.println("Loan: " + rs.getString("book_inventory") +
                                    " | type=" + rs.getString("loan_type") +
                                    " | due=" + rs.getDate("due") +
                                    (rs.getDate("returned")!=null?" | returned="+rs.getDate("returned"):""));
                        }
                    } catch(Exception e){ e.printStackTrace(); }
                }
                case "0" -> { return; }
                default -> System.out.println("Invalid option.");
            }
        }
    }
}
