package com.luigi.lumacoffe;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.location.Location;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    private TextView tvGreeting, tvUserPoints, tvDistance;
    private ListView lvPurchaseHistory;
    private DBHelper dbHelper;
    private FusedLocationProviderClient fusedLocationClient;

    private final double CAFE_LAT = 19.0478;
    private final double CAFE_LON = -98.2145;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        tvGreeting = findViewById(R.id.tvGreeting);
        tvUserPoints = findViewById(R.id.tvUserPoints);
        tvDistance = findViewById(R.id.tvDistance);
        lvPurchaseHistory = findViewById(R.id.lvPurchaseHistory);
        MaterialButton btnOpenMenu = findViewById(R.id.btnOpenMenu);

        dbHelper = new DBHelper(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        obtenerDistanciaSucursal();

        btnOpenMenu.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, MenuActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarDatosUsuario();
        cargarHistorialCompras();
    }

    private String obtenerSaludoPorHora() {
        int hora = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hora >= 5 && hora < 12) {
            return "Buenos días,";
        } else if (hora >= 12 && hora < 19) {
            return "Buenas tardes,";
        } else {
            return "Buenas noches,";
        }
    }

    private void cargarDatosUsuario() {
        Cursor cursor = dbHelper.obtenerUsuario();
        if (cursor.moveToFirst()) {
            String nombre = cursor.getString(0);
            int puntos = cursor.getInt(1);
            tvGreeting.setText(obtenerSaludoPorHora() + "\n" + nombre + "!");
            tvUserPoints.setText("🪙 " + puntos + " pts");
        }
        cursor.close();
    }

    private void cargarHistorialCompras() {
        ArrayList<String> listaCompras = new ArrayList<>();
        Cursor cursor = dbHelper.obtenerHistorialCompras();
        if (cursor.moveToFirst()) {
            do {
                String detalle = cursor.getString(2);
                double total = cursor.getDouble(3);
                int puntos = cursor.getInt(4);
                String fecha = cursor.getString(5);

                listaCompras.add(fecha + " • Total: $" + String.format(Locale.US, "%.2f", total)
                        + " (+" + puntos + " pts)\n" + detalle);
            } while (cursor.moveToNext());
        } else {
            listaCompras.add("Aún no tienes compras registradas. ¡Toca 'Ver Menú' para ordenar!");
        }
        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                R.layout.item_menu_card,
                android.R.id.text1,
                listaCompras
        );
        lvPurchaseHistory.setAdapter(adapter);
    }

    private void obtenerDistanciaSucursal() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 100);
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                float[] results = new float[1];
                Location.distanceBetween(location.getLatitude(), location.getLongitude(), CAFE_LAT, CAFE_LON, results);
                float distanceInKm = results[0] / 1000f;
                tvDistance.setText(String.format(Locale.US, "Distancia a la tienda: %.2f km", distanceInKm));
            } else {
                tvDistance.setText("Distancia a la tienda: 0.80 km");
            }
        });
    }
}