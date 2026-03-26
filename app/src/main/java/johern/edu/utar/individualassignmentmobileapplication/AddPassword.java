package johern.edu.utar.individualassignmentmobileapplication;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Arrays;
import java.util.List;

public class AddPassword extends AppCompatActivity {

    private EditText editSite;
    private EditText editUsername;
    private EditText editPassword;
    private EditText editSecurityQuestion;
    private EditText editSecurityAnswer;
    private EditText editBankPin;
    private PasswordDatabase database;


    private static final List<String> BANK_KEYWORDS = Arrays.asList(
            "hongleong", "rhb", "publicbank", "maybank", "cimb",
            "ambank", "gxbank", "ryt", "affin", "citibank"
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_addpassword);

        editSite = findViewById(R.id.editSite);
        editUsername = findViewById(R.id.editUsername);
        editPassword = findViewById(R.id.editPassword);
        editSecurityQuestion = findViewById(R.id.editSecurityQuestion);
        editSecurityAnswer = findViewById(R.id.editSecurityAnswer);
        editBankPin = findViewById(R.id.editBankPin);
        Button buttonSave = findViewById(R.id.buttonAdd);

        database = PasswordDatabase.getInstance(this);

        editSite.setText(getString(R.string.site_prefix));
        editSite.setSelection(editSite.getText().length());

        editSite.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                checkSiteAndShowFields(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        buttonSave.setOnClickListener(v -> {
            String site = editSite.getText().toString().trim();
            String username = editUsername.getText().toString().trim();
            String password = editPassword.getText().toString().trim();

            if (site.isEmpty() || username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, R.string.fill_all_fields, Toast.LENGTH_SHORT).show();
                return;
            }

            Password newPassword = new Password(site, username, password);

            View layoutSecurityQuestion = findViewById(R.id.layoutSecurityQuestion);
            if (layoutSecurityQuestion.getVisibility() == View.VISIBLE) {
                String securityQuestion = editSecurityQuestion.getText().toString().trim();
                String securityAnswer = editSecurityAnswer.getText().toString().trim();
                String bankPin = editBankPin.getText().toString().trim();

                if (securityQuestion.isEmpty() || securityAnswer.isEmpty()) {
                    Toast.makeText(this, R.string.fill_security_fields, Toast.LENGTH_SHORT).show();
                    return;
                }

                if (bankPin.isEmpty() || !bankPin.matches("\\d{6}")) {
                    Toast.makeText(this, R.string.pin_must_be_6_digits, Toast.LENGTH_SHORT).show();
                    return;
                }

                newPassword.setSecurityQuestion(securityQuestion);
                newPassword.setSecurityAnswer(securityAnswer);
                newPassword.setBankPin(bankPin);
            }

            database.passwordDatabaseOperation().insert(newPassword);
            Toast.makeText(this, R.string.password_saved, Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void checkSiteAndShowFields(String site) {
        String lowerSite = site.toLowerCase();
        boolean isBankSite = false;

        for (String keyword : BANK_KEYWORDS) {
            if (lowerSite.contains(keyword)) {
                isBankSite = true;
                break;
            }
        }

        View layoutSecurityQuestion = findViewById(R.id.layoutSecurityQuestion);
        View layoutSecurityAnswer = findViewById(R.id.layoutSecurityAnswer);
        View layoutBankPin = findViewById(R.id.layoutBankPin);

        if (isBankSite) {
            layoutSecurityQuestion.setVisibility(View.VISIBLE);
            layoutSecurityAnswer.setVisibility(View.VISIBLE);
            layoutBankPin.setVisibility(View.VISIBLE);
        } else {
            layoutSecurityQuestion.setVisibility(View.GONE);
            layoutSecurityAnswer.setVisibility(View.GONE);
            layoutBankPin.setVisibility(View.GONE);

            editSecurityQuestion.setText("");
            editSecurityAnswer.setText("");
            editBankPin.setText("");
        }
    }
}