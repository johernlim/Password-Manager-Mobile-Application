package johern.edu.utar.individualassignmentmobileapplication;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "user_table")
public class UserCredentials {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private final String userName;
    private String masterPassword;
    private final String securityQuestion;
    private final String securityAnswer;

    public UserCredentials(String userName, String masterPassword, String securityQuestion, String securityAnswer) {
        this.userName = userName;
        this.masterPassword = masterPassword;
        this.securityQuestion = securityQuestion;
        this.securityAnswer = securityAnswer;
    }

    public int getId() {
        return id;
    }

    public String getUserName() {
        return userName;
    }

    public String getMasterPassword() {
        return masterPassword;
    }

    public String getSecurityQuestion() {
        return securityQuestion;
    }

    public String getSecurityAnswer() {
        return securityAnswer;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setMasterPassword(String masterPassword) {
        this.masterPassword = masterPassword;
    }
}