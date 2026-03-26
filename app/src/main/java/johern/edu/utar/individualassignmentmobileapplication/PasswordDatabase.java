package johern.edu.utar.individualassignmentmobileapplication;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {Password.class, UserCredentials.class}, version = 1, exportSchema = false)
public abstract class PasswordDatabase extends RoomDatabase {

    private static PasswordDatabase instance;

    public abstract PasswordDatabaseOperation passwordDatabaseOperation();
    public abstract UserDao userDao();

    public static synchronized PasswordDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            PasswordDatabase.class,
                            "password_database"
                    )
                    .allowMainThreadQueries()
                    .fallbackToDestructiveMigration(true)
                    .build();
        }
        return instance;
    }
}