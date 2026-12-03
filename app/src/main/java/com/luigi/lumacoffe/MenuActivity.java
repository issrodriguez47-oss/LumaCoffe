package com.luigi.lumacoffe;

import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.Locale;

public class MenuActivity extends AppCompatActivity {

    private ListView lvMenu;
    private DBHelper dbHelper;
    private ArrayList<String> listaVisual = new ArrayList<>();
    private ArrayList<String> nombresProductos = new ArrayList<>();
    private ArrayList<Double> preciosProductos = new ArrayList<>();
    private ArrayList<String> categoriasProductos = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        lvMenu = findViewById(R.id.lvMenu);
        MaterialButton btnGoToCheckout = findViewById(R.id.btnGoToCheckout);
        MaterialButton btnBackHome = findViewById(R.id.btnBackHome);

        dbHelper = new DBHelper(this);
        cargarMenuDesdeSQLite();

        lvMenu.setOnItemClickListener((parent, view, position, id) -> {
            String prod = nombresProductos.get(position);
            double precBase = preciosProductos.get(position);
            String cat = categoriasProductos.get(position);

            if ("alimento".equalsIgnoreCase(cat)) {
                mostrarDialogoAlimento(prod, precBase);
            } else {
                mostrarDialogoBebida(prod, precBase);
            }
        });

        btnGoToCheckout.setOnClickListener(v ->
                startActivity(new Intent(MenuActivity.this, CheckoutQRActivity.class)));

        btnBackHome.setOnClickListener(v -> finish());
    }

    // Personalización para BEBIDAS
    private void mostrarDialogoBebida(String nombreProducto, double precioBase) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Personaliza tu " + nombreProducto);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 30, 50, 10);

        TextView lblTamano = new TextView(this);
        lblTamano.setText("Tamaño:");
        Spinner spTamano = new Spinner(this);
        String[] tamanos = {"Chico (+$0.00)", "Mediano (+$10.00)", "Grande (+$20.00)"};
        spTamano.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, tamanos));

        TextView lblLeche = new TextView(this);
        lblLeche.setText("\nTipo de leche:");
        Spinner spLeche = new Spinner(this);
        String[] leches = {"Entera (+$0.00)", "Deslactosada (+$0.00)", "Leche de Avena (+$12.00)", "Leche de Almendra (+$12.00)", "Sin leche"};
        spLeche.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, leches));

        TextView lblExtra = new TextView(this);
        lblExtra.setText("\nPreparación / Extra:");
        Spinner spExtra = new Spinner(this);
        String[] extras = {"Caliente", "Frío", "Con Crema Batida (+$8.00)"};
        spExtra.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, extras));

        layout.addView(lblTamano);
        layout.addView(spTamano);
        layout.addView(lblLeche);
        layout.addView(spLeche);
        layout.addView(lblExtra);
        layout.addView(spExtra);

        builder.setView(layout);

        builder.setPositiveButton("Agregar al Carrito", (dialog, which) -> {
            double extraPrecio = 0.0;

            int posTam = spTamano.getSelectedItemPosition();
            String tamTexto = "Chico";
            if (posTam == 1) { extraPrecio += 10.0; tamTexto = "Mediano"; }
            else if (posTam == 2) { extraPrecio += 20.0; tamTexto = "Grande"; }

            int posLeche = spLeche.getSelectedItemPosition();
            String lecheTexto = "Entera";
            if (posLeche == 1) lecheTexto = "Deslactosada";
            else if (posLeche == 2) { extraPrecio += 12.0; lecheTexto = "Avena"; }
            else if (posLeche == 3) { extraPrecio += 12.0; lecheTexto = "Almendra"; }
            else if (posLeche == 4) lecheTexto = "Sin leche";

            int posExtra = spExtra.getSelectedItemPosition();
            String extraTexto = "Caliente";
            if (posExtra == 1) extraTexto = "Frío";
            else if (posExtra == 2) { extraPrecio += 8.0; extraTexto = "Con Crema Batida"; }

            double precioFinal = precioBase + extraPrecio;
            String descripcionCompleta = nombreProducto + " (" + tamTexto + ", " + lecheTexto + ", " + extraTexto + ")";

            if (dbHelper.agregarAlCarrito(descripcionCompleta, precioFinal, 1)) {
                int pts = (int) (precioFinal / 10);
                Toast.makeText(this, "Agregado: $" + String.format(Locale.US, "%.2f", precioFinal) + " (+" + pts + " pts)", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    // Personalización para PAN / ALIMENTOS
    private void mostrarDialogoAlimento(String nombreProducto, double precioBase) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Prepara tu " + nombreProducto);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 30, 50, 10);

        TextView lblTemp = new TextView(this);
        lblTemp.setText("Temperatura:");
        Spinner spTemp = new Spinner(this);
        String[] temperaturas = {"Horneado", "Al tiempo"};
        spTemp.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, temperaturas));

        TextView lblUntable = new TextView(this);
        lblUntable.setText("\nComplemento:");
        Spinner spUntable = new Spinner(this);
        String[] untables = {"Sin complemento (+$0.00)", "Con chipotle (+$5.00)", "Con Nutella (+$10.00)"};
        spUntable.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, untables));

        layout.addView(lblTemp);
        layout.addView(spTemp);
        layout.addView(lblUntable);
        layout.addView(spUntable);

        builder.setView(layout);

        builder.setPositiveButton("Agregar al Carrito", (dialog, which) -> {
            double extraPrecio = 0.0;

            String tempTexto = (spTemp.getSelectedItemPosition() == 0) ? "Calentito" : "Al tiempo";

            int posUntable = spUntable.getSelectedItemPosition();
            String untableTexto = "Natural";
            if (posUntable == 1) { extraPrecio += 5.0; untableTexto = "Con chipotle"; }
            else if (posUntable == 2) { extraPrecio += 10.0; untableTexto = "Con Nutella"; }

            double precioFinal = precioBase + extraPrecio;
            String descripcionCompleta = nombreProducto + " (" + tempTexto + ", " + untableTexto + ")";

            if (dbHelper.agregarAlCarrito(descripcionCompleta, precioFinal, 1)) {
                int pts = (int) (precioFinal / 10);
                Toast.makeText(this, "Agregado: $" + String.format(Locale.US, "%.2f", precioFinal) + " (+" + pts + " pts)", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    private void cargarMenuDesdeSQLite() {
        listaVisual.clear();
        nombresProductos.clear();
        preciosProductos.clear();
        categoriasProductos.clear();

        Cursor cursor = dbHelper.obtenerProductos();
        if (cursor.moveToFirst()) {
            do {
                String nombre = cursor.getString(1);
                double precio = cursor.getDouble(2);
                String categoria = cursor.getString(3);

                nombresProductos.add(nombre);
                preciosProductos.add(precio);
                categoriasProductos.add(categoria);

                String icono = "alimento".equalsIgnoreCase(categoria) ? "🥐  " : "☕  ";
                listaVisual.add(icono + nombre + "\n      Desde $" + String.format(Locale.US, "%.2f MXN", precio));
            } while (cursor.moveToNext());
        }
        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.item_menu_card, android.R.id.text1, listaVisual);
        lvMenu.setAdapter(adapter);
    }
}