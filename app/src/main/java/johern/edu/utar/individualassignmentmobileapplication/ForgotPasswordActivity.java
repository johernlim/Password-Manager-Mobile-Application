package johern.edu.utar.individualassignmentmobileapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText editSecurityAnswer;
    private EditText editNewPassword;
    private EditText editConfirmPassword;
    private Button buttonVerify;
    private Button buttonReset;

    private PasswordDatabase database;
    private UserCredentials user;
    private boolean isVerified = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        TextView textSecurityQuestion = findViewById(R.id.textSecurityQuestion);
        editSecurityAnswer = findViewById(R.id.editSecurityAnswer);
        editNewPassword = findViewById(R.id.editNewPassword);
        editConfirmPassword = findViewById(R.id.editConfirmPassword);
        buttonVerify = findViewById(R.id.buttonVerify);
        buttonReset = findViewById(R.id.buttonReset);

        database = PasswordDatabase.getInstance(this);
        user = database.userDao().getUser();

        if (user == null) {
            Toast.makeText(this, R.string.no_user_found_setup_first, Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, SetupActivity.class));
            finish();
            return;
        }

        textSecurityQuestion.setText(
                getString(R.string.security_question_with_placeholder, user.getSecurityQuestion())
        );

        editNewPassword.setEnabled(false);
        editConfirmPassword.setEnabled(false);
        buttonReset.setEnabled(false);

        buttonVerify.setOnClickListener(v -> {
            String answer = editSecurityAnswer.getText().toString().trim();

            if (answer.isEmpty()) {
                Toast.makeText(this, R.string.enter_security_answer, Toast.LENGTH_SHORT).show();
                return;
            }

            if (answer.equalsIgnoreCase(user.getSecurityAnswer())) {
                isVerified = true;
                Toast.makeText(this, R.string.verification_successful, Toast.LENGTH_SHORT).show();

                editNewPassword.setEnabled(true);
                editConfirmPassword.setEnabled(true);
                buttonReset.setEnabled(true);
                editSecurityAnswer.setEnabled(false);
                buttonVerify.setEnabled(false);
            } else {
                Toast.makeText(this, R.string.incorrect_answer, Toast.LENGTH_SHORT).show();
            }
        });

        buttonReset.setOnClickListener(v -> {
            if (!isVerified) {
                Toast.makeText(this, R.string.verify_identity_first, Toast.LENGTH_SHORT).show();
                return;
            }

            String newPassword = editNewPassword.getText().toString().trim();
            String confirmPassword = editConfirmPassword.getText().toString().trim();

            if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, R.string.fill_all_fields, Toast.LENGTH_SHORT).show();
                return;
            }

            if (!newPassword.equals(confirmPassword)) {
                Toast.makeText(this, R.string.passwords_do_not_match, Toast.LENGTH_SHORT).show();
                return;
            }

            if (newPassword.length() < 4) {
                Toast.makeText(this, R.string.password_min_length, Toast.LENGTH_SHORT).show();
                return;
            }

            user.setMasterPassword(newPassword);
            database.userDao().update(user);

            Toast.makeText(this, R.string.password_reset_successfully, Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(this, Login.class);
            startActivity(intent);
            finish();
        });
    }
}