package com.luigi.lumacoffe;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import com.google.android.material.button.MaterialButton;
import java.util.concurrent.Executor;

public class LoginActivity extends AppCompatActivity {

    private EditText etLoginEmail, etLoginPassword;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DBHelper(this);

        etLoginEmail = findViewById(R.id.etLoginEmail);
        etLoginPassword = findViewById(R.id.etLoginPassword);
        MaterialButton btnLogin = findViewById(R.id.btnLogin);
        MaterialButton btnGoToRegister = findViewById(R.id.btnGoToRegister);
        FrameLayout btnFingerprintBox = findViewById(R.id.btnFingerprintBox);

        btnLogin.setOnClickListener(v -> {
            String correo = etLoginEmail.getText().toString().trim();
            String password = etLoginPassword.getText().toString().trim();

            if (correo.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Ingresa tu correo y contraseña", Toast.LENGTH_SHORT).show();
                return;
            }

            if (dbHelper.validarLogin(correo, password)) {
                Toast.makeText(this, "¡Bienvenido a LuMa Coffee!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(LoginActivity.this, HomeActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Correo o contraseña incorrectos. Regístrate si no tienes cuenta.", Toast.LENGTH_LONG).show();
            }
        });

        btnGoToRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));

        btnFingerprintBox.setOnClickListener(v -> iniciarBiometriaSegura());
    }

    private void iniciarBiometriaSegura() {
        // Primero verifica que ya exista un usuario registrado en la base de datos
        if (!dbHelper.cargarUsuarioRegistradoHuella()) {
            Toast.makeText(this, "Primero debes crear una cuenta para poder iniciar con huella.", Toast.LENGTH_LONG).show();
            return;
        }

        try {
            BiometricManager biometricManager = BiometricManager.from(this);
            int canAuthenticate = biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK);

            if (canAuthenticate != BiometricManager.BIOMETRIC_SUCCESS) {
                Toast.makeText(this, "Tu teléfono no tiene huella configurada. Inicia con correo y contraseña.", Toast.LENGTH_LONG).show();
                return;
            }

            Executor executor = ContextCompat.getMainExecutor(this);
            BiometricPrompt biometricPrompt = new BiometricPrompt(LoginActivity.this, executor,
                    new BiometricPrompt.AuthenticationCallback() {
                        @Override
                        public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                            super.onAuthenticationSucceeded(result);
                            Toast.makeText(getApplicationContext(), "Huella verificada", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(LoginActivity.this, HomeActivity.class));
                            finish();
                        }

                        @Override
                        public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                            super.onAuthenticationError(errorCode, errString);
                            Toast.makeText(getApplicationContext(), "Cancelado: " + errString, Toast.LENGTH_SHORT).show();
                        }
                    });

            BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder()
                    .setTitle("LuMa Coffee")
                    .setSubtitle("Coloca tu huella para iniciar sesión")
                    .setNegativeButtonText("Usar contraseña")
                    .build();

            biometricPrompt.authenticate(promptInfo);

        } catch (Exception e) {
            Toast.makeText(this, "Error con el lector biométrico. Usa correo y contraseña.", Toast.LENGTH_LONG).show();
        }
    }
}