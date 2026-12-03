/*
 * LuMa Coffee - Proyecto final ISW211 Programación de Dispositivos Móviles (UPAEP)
 * Integrantes:
 *   Magali Ismerai Rodriguez Rodriguez - 3481988
 *   Luis Domingo Solano Barrientos - 26270321
 */
package com.luigi.lumacoffe;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new DBHelper(this).getReadableDatabase();

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            finish();
        }, 2000);
    }
}