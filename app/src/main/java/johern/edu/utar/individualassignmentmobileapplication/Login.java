package johern.edu.utar.individualassignmentmobileapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class Login extends AppCompatActivity {

    private EditText editMasterPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        editMasterPassword = findViewById(R.id.editMasterPassword);
        Button buttonLogin = findViewById(R.id.buttonLogin);
        TextView textForgotPassword = findViewById(R.id.textForgotPassword);

        PasswordDatabase database = PasswordDatabase.getInstance(this);

        UserCredentials user = database.userDao().getUser();
        if (user == null) {
            Intent intent = new Intent(Login.this, SetupActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        buttonLogin.setOnClickListener(v -> {
            String entered = editMasterPassword.getText().toString().trim();

            if (entered.isEmpty()) {
                Toast.makeText(this, R.string.please_enter_password, Toast.LENGTH_SHORT).show();
                return;
            }

            if (entered.equals(user.getMasterPassword())) {
                String welcome = getString(R.string.login_successful_welcome, user.getUserName());
                Toast.makeText(this, welcome, Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(Login.this, MainActivity.class);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, R.string.wrong_password, Toast.LENGTH_SHORT).show();
            }
        });

        textForgotPassword.setOnClickListener(v -> {
            Intent intent = new Intent(Login.this, ForgotPasswordActivity.class);
            startActivity(intent);
        });
    }
}