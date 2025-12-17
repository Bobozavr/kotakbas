package llibraryapp;


public class Book {
    public String inventory, title, author, genre;
    public BookState state;
    public boolean archived, damaged;

    public Book(String i, String t, String a, String g){
        inventory = i; title = t; author = a; genre = g;
        state = BookState.AVAILABLE;
        archived = false;
        damaged = false;
    }

    @Override
    public String toString(){
        return inventory + ": " + title + " / " + author + " [" + genre + "] state=" + state +
                (archived?" (ARCHIVED)":"") + (damaged?" (DAMAGED)":"");
    }
}

