package johern.edu.utar.individualassignmentmobileapplication;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

@Dao
public interface UserDao {

    @Insert
    void insert(UserCredentials user);

    @Update
    void update(UserCredentials user);

    @Query("SELECT * FROM user_table LIMIT 1")
    UserCredentials getUser();

}