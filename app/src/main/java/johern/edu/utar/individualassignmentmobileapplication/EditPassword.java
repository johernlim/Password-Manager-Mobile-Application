package johern.edu.utar.individualassignmentmobileapplication;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

import java.util.Arrays;
import java.util.List;

public class EditPassword extends AppCompatActivity {

    private EditText editSite;
    private EditText editUsername;
    private EditText editPassword;
    private EditText editSecurityQuestion;
    private EditText editSecurityAnswer;
    private EditText editBankPin;

    private PasswordDatabase database;
    private Password currentPassword;

    private String originalSite, originalUsername, originalPassword,
            originalSecurityQuestion, originalSecurityAnswer, originalBankPin;

    private boolean isDataModified = false;

    @SuppressWarnings("SpellCheckingInspection")
    private static final List<String> BANK_KEYWORDS = Arrays.asList(
            "hongleong", "rhb", "publicbank", "maybank", "cimb",
            "ambank", "gxbank", "ryt", "affin", "citibank"
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_password);

        editSite = findViewById(R.id.editSite);
        editUsername = findViewById(R.id.editUsername);
        editPassword = findViewById(R.id.editPassword);
        editSecurityQuestion = findViewById(R.id.editSecurityQuestion);
        editSecurityAnswer = findViewById(R.id.editSecurityAnswer);
        editBankPin = findViewById(R.id.editBankPin);
        Button buttonUpdate = findViewById(R.id.buttonUpdate);
        Button buttonDelete = findViewById(R.id.buttonDelete);

        database = PasswordDatabase.getInstance(this);

        int passwordId = getIntent().getIntExtra("passwordId", -1);
        if (passwordId == -1) {
            Toast.makeText(this, R.string.error_loading_password, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        for (Password p : database.passwordDatabaseOperation().getAllPasswords()) {
            if (p.getId() == passwordId) {
                currentPassword = p;
                break;
            }
        }

        if (currentPassword == null) {
            Toast.makeText(this, R.string.password_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        originalSite = currentPassword.getSite();
        originalUsername = currentPassword.getUsername();
        originalPassword = currentPassword.getPassword();
        originalSecurityQuestion = currentPassword.getSecurityQuestion();
        originalSecurityAnswer = currentPassword.getSecurityAnswer();
        originalBankPin = currentPassword.getBankPin();

        editSite.setText(originalSite);
        editUsername.setText(originalUsername);
        editPassword.setText(originalPassword);

        checkSiteAndShowFields(originalSite);

        if (originalSecurityQuestion != null) editSecurityQuestion.setText(originalSecurityQuestion);
        if (originalSecurityAnswer != null) editSecurityAnswer.setText(originalSecurityAnswer);
        if (originalBankPin != null) editBankPin.setText(originalBankPin);

        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                checkIfModified();
            }
        };
        editSite.addTextChangedListener(watcher);
        editUsername.addTextChangedListener(watcher);
        editPassword.addTextChangedListener(watcher);
        editSecurityQuestion.addTextChangedListener(watcher);
        editSecurityAnswer.addTextChangedListener(watcher);
        editBankPin.addTextChangedListener(watcher);

        editSite.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                checkSiteAndShowFields(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        buttonUpdate.setOnClickListener(v -> {
            if (!isDataModified) {
                Toast.makeText(this, R.string.no_changes_toast, Toast.LENGTH_LONG).show();
                return;
            }
            showVerificationDialog(this::performUpdate);
        });

        buttonDelete.setOnClickListener(v -> showVerificationDialog(this::performDelete));
    }

    @SuppressWarnings("ConstantConditions")
    private void checkIfModified() {
        String site = editSite.getText().toString().trim();
        String username = editUsername.getText().toString().trim();
        String password = editPassword.getText().toString().trim();
        String securityQuestion = editSecurityQuestion.getText().toString().trim();
        String securityAnswer = editSecurityAnswer.getText().toString().trim();
        String bankPin = editBankPin.getText().toString().trim();

        isDataModified =
                !site.equals(originalSite) ||
                        !username.equals(originalUsername) ||
                        !password.equals(originalPassword) ||
                        !securityQuestion.equals(nullToEmpty(originalSecurityQuestion)) ||
                        !securityAnswer.equals(nullToEmpty(originalSecurityAnswer)) ||
                        !bankPin.equals(nullToEmpty(originalBankPin));
    }

    private String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    @SuppressWarnings("ConstantConditions")
    private void showVerificationDialog(Runnable onSuccess) {
        UserCredentials user = database.userDao().getUser();
        if (user == null) {
            Toast.makeText(this, R.string.no_user_found_setup_first, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_verify_password, null);
        TextInputEditText editPassword = dialogView.findViewById(R.id.editMasterPassword);
        Button buttonCancel = dialogView.findViewById(R.id.buttonCancel);
        Button buttonVerify = dialogView.findViewById(R.id.buttonVerify);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(false)
                .create();

        buttonCancel.setOnClickListener(v -> dialog.dismiss());

        buttonVerify.setOnClickListener(v -> {
            String entered = editPassword.getText().toString().trim();
            if (entered.isEmpty()) {
                Toast.makeText(this, R.string.please_enter_password, Toast.LENGTH_SHORT).show();
            } else if (entered.equals(user.getMasterPassword())) {
                dialog.dismiss();
                onSuccess.run();
            } else {
                Toast.makeText(this, R.string.access_verification_failed, Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    private void performUpdate() {
        String site = editSite.getText().toString().trim();
        String username = editUsername.getText().toString().trim();
        String password = editPassword.getText().toString().trim();

        if (site.isEmpty() || username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, R.string.fill_all_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        currentPassword.setSite(site);
        currentPassword.setUsername(username);
        currentPassword.setPassword(password);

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

            currentPassword.setSecurityQuestion(securityQuestion);
            currentPassword.setSecurityAnswer(securityAnswer);
            currentPassword.setBankPin(bankPin);
        } else {
            currentPassword.setSecurityQuestion(null);
            currentPassword.setSecurityAnswer(null);
            currentPassword.setBankPin(null);
        }

        database.passwordDatabaseOperation().update(currentPassword);
        Toast.makeText(this, R.string.password_updated, Toast.LENGTH_SHORT).show();
        finish();
    }

    private void performDelete() {
        database.passwordDatabaseOperation().delete(currentPassword);
        Toast.makeText(this, R.string.password_deleted, Toast.LENGTH_SHORT).show();
        finish();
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