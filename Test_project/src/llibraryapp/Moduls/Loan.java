package llibraryapp;

import java.time.LocalDate;

public class Loan {
    public int id;
    public String bookInventory;
    public String readerUsername;
    public LoanType type;
    public LocalDate date;
    public LocalDate due;
    public LocalDate returned;

    public Loan(String bInv, String rUser, LoanType t){
        bookInventory = bInv;
        readerUsername = rUser;
        type = t;
        date = LocalDate.now();
        due = (t == LoanType.TAKEOUT) ? date.plusDays(14) : date;       // ternator operator
    }

    @Override
    public String toString(){
        return "Loan: " + bookInventory + " → " + readerUsername + " | type=" + type +
                " | due=" + due + (returned != null ? " | returned=" + returned : "");
    }
}
