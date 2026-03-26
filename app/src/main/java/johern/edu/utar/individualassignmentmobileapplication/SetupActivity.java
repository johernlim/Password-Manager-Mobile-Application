package johern.edu.utar.individualassignmentmobileapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SetupActivity extends AppCompatActivity {

    private EditText editUserName;
    private EditText editMasterPassword;
    private EditText editConfirmPassword;
    private EditText editSecurityAnswer;
    private Spinner spinnerSecurityQuestion;

    private PasswordDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setup);

        editUserName = findViewById(R.id.editUserName);
        editMasterPassword = findViewById(R.id.editMasterPassword);
        editConfirmPassword = findViewById(R.id.editConfirmPassword);
        editSecurityAnswer = findViewById(R.id.editSecurityAnswer);
        spinnerSecurityQuestion = findViewById(R.id.spinnerSecurityQuestion);
        Button buttonSetup = findViewById(R.id.buttonSetup);

        database = PasswordDatabase.getInstance(this);

        setupSecurityQuestionSpinner();

        buttonSetup.setOnClickListener(v -> {
            String userName = editUserName.getText().toString().trim();
            String password = editMasterPassword.getText().toString().trim();
            String confirmPassword = editConfirmPassword.getText().toString().trim();
            String securityAnswer = editSecurityAnswer.getText().toString().trim();
            String selectedQuestion = spinnerSecurityQuestion.getSelectedItem().toString();

            if (userName.isEmpty() || password.isEmpty() || confirmPassword.isEmpty() || securityAnswer.isEmpty()) {
                Toast.makeText(this, R.string.fill_all_fields, Toast.LENGTH_SHORT).show();
                return;
            }

            if (!password.equals(confirmPassword)) {
                Toast.makeText(this, R.string.passwords_do_not_match, Toast.LENGTH_SHORT).show();
                return;
            }

            if (password.length() < 4) {
                Toast.makeText(this, R.string.password_min_length, Toast.LENGTH_SHORT).show();
                return;
            }

            UserCredentials user = new UserCredentials(userName, password, selectedQuestion, securityAnswer);
            database.userDao().insert(user);

            Toast.makeText(this, R.string.setup_complete_login, Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(SetupActivity.this, Login.class);
            startActivity(intent);
            finish();
        });
    }

    private void setupSecurityQuestionSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.security_questions,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSecurityQuestion.setAdapter(adapter);
    }
}