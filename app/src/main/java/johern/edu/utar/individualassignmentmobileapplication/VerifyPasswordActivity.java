package johern.edu.utar.individualassignmentmobileapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class VerifyPasswordActivity extends AppCompatActivity {

    private EditText editVerifyMasterPassword;
    private UserCredentials user;
    private int passwordId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verify_password);

        editVerifyMasterPassword = findViewById(R.id.editVerifyMasterPassword);
        Button buttonVerifyAccess = findViewById(R.id.buttonVerifyAccess);

        PasswordDatabase database = PasswordDatabase.getInstance(this);
        user = database.userDao().getUser();

        passwordId = getIntent().getIntExtra("passwordId", -1);

        if (user == null) {
            Toast.makeText(this, R.string.no_user_found_setup_first, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        if (passwordId == -1) {
            Toast.makeText(this, R.string.error_loading_password, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        buttonVerifyAccess.setOnClickListener(v -> {
            String enteredPassword = editVerifyMasterPassword.getText().toString().trim();

            if (enteredPassword.isEmpty()) {
                Toast.makeText(this, R.string.please_enter_password, Toast.LENGTH_SHORT).show();
                return;
            }

            if (enteredPassword.equals(user.getMasterPassword())) {
                Intent intent = new Intent(VerifyPasswordActivity.this, EditPassword.class);
                intent.putExtra("passwordId", passwordId);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, R.string.access_verification_failed, Toast.LENGTH_SHORT).show();
            }
        });
    }
}