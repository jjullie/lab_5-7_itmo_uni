package server;

public class User {
    private int id;
    private String passwordHash;
    private String username;
    private String salt;

    public User(int id, String passwordHash, String username, String salt){
        this.id = id;
        this.passwordHash = passwordHash;
        this.username = username;
        this.salt = salt;
    }

    public int getId() { return id; }
    public String getPasswordHash() { return  passwordHash; }
    public String getusername() { return username; }
    public String getSalt() { return salt; }

    public void setId(int id) { this.id = id; }

    public void setusername(String username) { this.username = username; }


}
