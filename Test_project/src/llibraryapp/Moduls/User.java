package llibraryapp;

public class User {
    public String username;
    public String password;
    public Role role;
    public boolean subscribed;

    public User(String u, String p, Role r, boolean sub){
        username = u; password = p; role = r; subscribed = sub;
    }

    @Override
    public String toString(){
        return username + " (" + role + "), subscribed=" + subscribed;
    }
}
