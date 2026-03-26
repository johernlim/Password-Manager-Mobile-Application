package johern.edu.utar.individualassignmentmobileapplication;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "password_table")
public class Password {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String site;
    private String username;
    private String password;
    private String securityQuestion;
    private String securityAnswer;
    private String bankPin;

    public Password(String site, String username, String password) {
        this.site = site;
        this.username = username;
        this.password = password;
    }


    public int getId() { return id; }
    public String getSite() { return site; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getSecurityQuestion() { return securityQuestion; }
    public String getSecurityAnswer() { return securityAnswer; }
    public String getBankPin() { return bankPin; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setSite(String site) { this.site = site; }
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setSecurityQuestion(String securityQuestion) { this.securityQuestion = securityQuestion; }
    public void setSecurityAnswer(String securityAnswer) { this.securityAnswer = securityAnswer; }
    public void setBankPin(String bankPin) { this.bankPin = bankPin; }
}