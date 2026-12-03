package com.luigi.lumacoffe;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import com.google.android.material.button.MaterialButton;
import com.google.zxing.BarcodeFormat;
import com.journeyapps.barcodescanner.BarcodeEncoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executor;
import android.content.ContentValues;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import java.io.OutputStream;

public class CheckoutQRActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private double totalPagar = 0.0;
    private StringBuilder resumen = new StringBuilder();

    private ListView lvCartItems;
    private TextView tvTotal, tvEmptyCart, tvQrInstructions, tvSheetTitle;
    private ImageView ivQrCode;
    private ArrayList<ItemCarrito> listaCarrito = new ArrayList<>();
    private CarritoAdapter adapter;
    private MaterialButton btnAuthorizePay, btnBackHomeAfterPay, btnSaveQrGallery;
    private Bitmap qrBitmapGenerado = null;

    // Modelo interno para cada fila del carrito
    private static class ItemCarrito {
        int id;
        String nombre;
        double precioUnitario;
        int cantidad;

        ItemCarrito(int id, String nombre, double precioUnitario, int cantidad) {
            this.id = id;
            this.nombre = nombre;
            this.precioUnitario = precioUnitario;
            this.cantidad = cantidad;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout_qr);

        tvSheetTitle = findViewById(R.id.tvSheetTitle);
        lvCartItems = findViewById(R.id.lvCartItems);
        tvEmptyCart = findViewById(R.id.tvEmptyCart);
        tvTotal = findViewById(R.id.tvTotal);
        btnAuthorizePay = findViewById(R.id.btnAuthorizePay);
        btnBackHomeAfterPay = findViewById(R.id.btnBackHomeAfterPay);
        ivQrCode = findViewById(R.id.ivQrCode);
        tvQrInstructions = findViewById(R.id.tvQrInstructions);

        dbHelper = new DBHelper(this);

        adapter = new CarritoAdapter(this, listaCarrito);
        lvCartItems.setAdapter(adapter);

        recargarCarritoDesdeSQLite();

        btnAuthorizePay.setOnClickListener(v -> {
            if (totalPagar > 0) {
                confirmarPagoConHuella();
            } else {
                Toast.makeText(this, "Agrega productos desde el menú primero", Toast.LENGTH_SHORT).show();
            }
        });

        btnBackHomeAfterPay.setOnClickListener(v -> {
            Intent intent = new Intent(CheckoutQRActivity.this, HomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        btnSaveQrGallery = findViewById(R.id.btnSaveQrGallery);

        btnSaveQrGallery.setOnClickListener(v -> {
            if (qrBitmapGenerado != null) {
                guardarQrEnGaleria(qrBitmapGenerado);
            }
        });
        androidx.cardview.widget.CardView cardSucursal = findViewById(R.id.cardSucursal);
        MaterialButton btnDirections = findViewById(R.id.btnDirections);

        View.OnClickListener abrirMapaListener = v -> abrirNavegacionSucursal();
        cardSucursal.setOnClickListener(abrirMapaListener);
        btnDirections.setOnClickListener(abrirMapaListener);
    }

    private void recargarCarritoDesdeSQLite() {
        listaCarrito.clear();
        totalPagar = 0.0;
        resumen = new StringBuilder();

        Cursor cursor = dbHelper.obtenerCarrito();
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String prod = cursor.getString(1);
                double precio = cursor.getDouble(2);
                int cant = cursor.getInt(3);

                listaCarrito.add(new ItemCarrito(id, prod, precio, cant));
                totalPagar += (precio * cant);
                resumen.append("• ").append(cant).append("x ").append(prod)
                        .append(" ($").append(String.format(Locale.US, "%.2f", precio * cant)).append(")\n");
            } while (cursor.moveToNext());
        }
        cursor.close();

        adapter.notifyDataSetChanged();

        if (listaCarrito.isEmpty()) {
            lvCartItems.setVisibility(View.GONE);
            tvEmptyCart.setVisibility(View.VISIBLE);
        } else {
            lvCartItems.setVisibility(View.VISIBLE);
            tvEmptyCart.setVisibility(View.GONE);
        }

        tvTotal.setText(String.format(Locale.US, "Total a pagar: $%.2f MXN", totalPagar));
    }

    // ArrayAdapter personalizado para el control y basura
    private class CarritoAdapter extends ArrayAdapter<ItemCarrito> {
        CarritoAdapter(Context context, List<ItemCarrito> items) {
            super(context, 0, items);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_cart_row, parent, false);
            }

            ItemCarrito item = getItem(position);

            TextView tvName = convertView.findViewById(R.id.tvCartItemName);
            TextView tvQty = convertView.findViewById(R.id.tvItemQuantity);
            TextView tvPrice = convertView.findViewById(R.id.tvItemUnitPrice);
            TextView btnMinus = convertView.findViewById(R.id.btnMinusItem);
            TextView btnPlus = convertView.findViewById(R.id.btnPlusItem);
            ImageButton btnDelete = convertView.findViewById(R.id.btnDeleteItem);

            if (item != null) {
                tvName.setText(item.nombre);
                tvQty.setText(String.valueOf(item.cantidad));
                tvPrice.setText(String.format(Locale.US, "× $%.2f", item.precioUnitario));

                // Botón (-)
                btnMinus.setOnClickListener(v -> {
                    dbHelper.actualizarCantidadCarrito(item.id, item.cantidad - 1);
                    recargarCarritoDesdeSQLite();
                });

                // Botón (+)
                btnPlus.setOnClickListener(v -> {
                    dbHelper.actualizarCantidadCarrito(item.id, item.cantidad + 1);
                    recargarCarritoDesdeSQLite();
                });

                // Botón Bote de Basura (Eliminar fila completa)
                btnDelete.setOnClickListener(v -> {
                    dbHelper.eliminarItemCarrito(item.id);
                    recargarCarritoDesdeSQLite();
                    Toast.makeText(getContext(), "Producto eliminado", Toast.LENGTH_SHORT).show();
                });
            }

            return convertView;
        }
    }

    private void confirmarPagoConHuella() {
        try {
            BiometricManager biometricManager = BiometricManager.from(this);
            if (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK) != BiometricManager.BIOMETRIC_SUCCESS) {
                procesarCompraYGenerarQR();
                return;
            }

            Executor executor = ContextCompat.getMainExecutor(this);
            BiometricPrompt biometricPrompt = new BiometricPrompt(this, executor,
                    new BiometricPrompt.AuthenticationCallback() {
                        @Override
                        public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                            super.onAuthenticationSucceeded(result);
                            procesarCompraYGenerarQR();
                        }

                        @Override
                        public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                            super.onAuthenticationError(errorCode, errString);
                            Toast.makeText(getApplicationContext(), "Pago cancelado: " + errString, Toast.LENGTH_SHORT).show();
                        }
                    });

            BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder()
                    .setTitle("Confirmar pago con huella")
                    .setSubtitle("Autoriza tu pedido de $" + String.format(Locale.US, "%.2f MXN", totalPagar))
                    .setNegativeButtonText("Cancelar")
                    .build();

            biometricPrompt.authenticate(promptInfo);

        } catch (Exception e) {
            procesarCompraYGenerarQR();
        }
    }

    private void procesarCompraYGenerarQR() {
        String fechaActual = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
        int puntosGanados = dbHelper.registrarCompra(resumen.toString().trim(), totalPagar, fechaActual);

        String contenidoQR = "PEDIDO_LUMA_COFFEE|TOTAL:$" + String.format(Locale.US, "%.2f", totalPagar)
                + "|PUNTOS:+" + puntosGanados + "|RECOGER_EN_TIENDA";

        try {
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            qrBitmapGenerado = barcodeEncoder.encodeBitmap(contenidoQR, BarcodeFormat.QR_CODE, 600, 600);

            lvCartItems.setVisibility(View.GONE);
            tvEmptyCart.setVisibility(View.GONE);
            ivQrCode.setImageBitmap(qrBitmapGenerado);
            ivQrCode.setVisibility(View.VISIBLE);
            tvQrInstructions.setVisibility(View.VISIBLE);
            btnSaveQrGallery.setVisibility(View.VISIBLE);
            tvSheetTitle.setText("Código QR de Pago y Recolección");
            btnAuthorizePay.setVisibility(View.GONE);
            btnBackHomeAfterPay.setVisibility(View.VISIBLE);

            Toast.makeText(this, "¡Pago confirmado! Ganaste +" + puntosGanados + " puntos", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void guardarQrEnGaleria(Bitmap bitmap) {
        String nombreArchivo = "QR_LuMaCoffee_" + System.currentTimeMillis() + ".png";
        OutputStream fos;

        try {
            ContentValues values = new ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME, nombreArchivo);
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/LuMaCoffee");
                values.put(MediaStore.Images.Media.IS_PENDING, 1);
            }

            Uri imageUri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
            if (imageUri != null) {
                fos = getContentResolver().openOutputStream(imageUri);
                if (fos != null) {
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
                    fos.close();
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    values.clear();
                    values.put(MediaStore.Images.Media.IS_PENDING, 0);
                    getContentResolver().update(imageUri, values, null, null);
                }
                Toast.makeText(this, "Código QR guardado en tu Galería", Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al guardar el QR en la galería", Toast.LENGTH_SHORT).show();
        }
    }
    private void abrirNavegacionSucursal() {
        // Coordenadas reales de UPAEP Campus Central, Puebla
        double latitud = 19.0481;
        double longitud = -98.2156;
        String etiqueta = Uri.encode("LuMa Coffee - Campus UPAEP");

        // URI estándar compatible con Google Maps, Waze y Petal Maps (Huawei)
        Uri geoUri = Uri.parse("geo:" + latitud + "," + longitud + "?q=" + latitud + "," + longitud + "(" + etiqueta + ")");
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, geoUri);

        try {
            startActivity(Intent.createChooser(mapIntent, "Abrir ruta con..."));
        } catch (Exception e) {
            // Respaldo en navegador web si el teléfono no tiene ninguna app de mapas instalada
            Uri webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=" + latitud + "," + longitud);
            startActivity(new Intent(Intent.ACTION_VIEW, webUri));
        }
    }
}