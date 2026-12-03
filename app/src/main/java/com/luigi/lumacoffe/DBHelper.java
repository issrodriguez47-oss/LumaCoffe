package com.luigi.lumacoffe;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "LuMaCoffee.db";
    private static final int DB_VERSION = 8; // Subimos a 7 para limpiar los duplicados
    public static int usuarioActualId = -1;

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE usuarios (id INTEGER PRIMARY KEY AUTOINCREMENT, nombre TEXT, correo TEXT UNIQUE, password TEXT, puntos INTEGER)");
        db.execSQL("CREATE TABLE carrito (id INTEGER PRIMARY KEY AUTOINCREMENT, producto TEXT, precio REAL, cantidad INTEGER)");
        db.execSQL("CREATE TABLE compras (id INTEGER PRIMARY KEY AUTOINCREMENT, usuario_id INTEGER, detalle TEXT, total REAL, puntos_ganados INTEGER, fecha TEXT)");
        db.execSQL("CREATE TABLE productos (id INTEGER PRIMARY KEY AUTOINCREMENT, nombre TEXT, precio REAL, categoria TEXT)");

        // Única inserción de productos clasificados por categoría ('bebida' o 'alimento')
        db.execSQL("INSERT INTO productos (nombre, precio, categoria) VALUES " +
                "('Latte', 65.00, 'bebida'), " +
                "('Moka', 70.00, 'bebida'), " +
                "('Capuchino', 65.00, 'bebida'), " +
                "('Americano', 45.00, 'bebida'), " +
                "('Frappé Caramel', 80.00, 'bebida'), " +
                "('Croissant', 50.00, 'alimento'), " +
                "('Rol de Canela', 55.00, 'alimento')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS usuarios");
        db.execSQL("DROP TABLE IF EXISTS productos");
        db.execSQL("DROP TABLE IF EXISTS carrito");
        db.execSQL("DROP TABLE IF EXISTS compras");
        onCreate(db);
    }

    public boolean registrarUsuario(String nombre, String correo, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("nombre", nombre);
        values.put("correo", correo);
        values.put("password", password);
        values.put("puntos", 0);
        long result = db.insert("usuarios", null, values);
        if (result != -1) {
            usuarioActualId = (int) result;
            return true;
        }
        return false;
    }

    public boolean validarLogin(String correo, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM usuarios WHERE correo = ? AND password = ?", new String[]{correo, password});
        if (cursor.moveToFirst()) {
            usuarioActualId = cursor.getInt(0);
            cursor.close();
            return true;
        }
        cursor.close();
        return false;
    }

    // Verifica si ya existe al menos una cuenta registrada para permitir huella
    public boolean cargarUsuarioRegistradoHuella() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM usuarios ORDER BY id DESC LIMIT 1", null);
        if (cursor.moveToFirst()) {
            usuarioActualId = cursor.getInt(0);
            cursor.close();
            return true;
        }
        cursor.close();
        return false;
    }

    public Cursor obtenerUsuario() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT nombre, puntos FROM usuarios WHERE id = ?", new String[]{String.valueOf(usuarioActualId)});
    }

    public int registrarCompra(String detalle, double total, String fecha) {
        SQLiteDatabase db = this.getWritableDatabase();
        int puntosGanados = (int) (total / 10);

        ContentValues values = new ContentValues();
        values.put("usuario_id", usuarioActualId);
        values.put("detalle", detalle);
        values.put("total", total);
        values.put("puntos_ganados", puntosGanados);
        values.put("fecha", fecha);
        db.insert("compras", null, values);

        db.execSQL("UPDATE usuarios SET puntos = puntos + " + puntosGanados + " WHERE id = " + usuarioActualId);
        db.execSQL("DELETE FROM carrito");
        return puntosGanados;
    }

    public Cursor obtenerHistorialCompras() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM compras WHERE usuario_id = ? ORDER BY id DESC", new String[]{String.valueOf(usuarioActualId)});
    }

    // Agrega al carrito o suma +1 si el producto personalizado ya existe
    public boolean agregarAlCarrito(String productoPersonalizado, double precioFinal, int cantidad) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT id, cantidad FROM carrito WHERE producto = ?", new String[]{productoPersonalizado});
        if (cursor.moveToFirst()) {
            int idExistente = cursor.getInt(0);
            int nuevaCantidad = cursor.getInt(1) + cantidad;
            cursor.close();

            ContentValues values = new ContentValues();
            values.put("cantidad", nuevaCantidad);
            return db.update("carrito", values, "id = ?", new String[]{String.valueOf(idExistente)}) > 0;
        }
        cursor.close();

        ContentValues values = new ContentValues();
        values.put("producto", productoPersonalizado);
        values.put("precio", precioFinal);
        values.put("cantidad", cantidad);
        return db.insert("carrito", null, values) != -1;
    }

    // Actualiza la cantidad con los botones (-) y (+); si llega a 0, lo borra
    public void actualizarCantidadCarrito(int idCarrito, int nuevaCantidad) {
        SQLiteDatabase db = this.getWritableDatabase();
        if (nuevaCantidad <= 0) {
            db.delete("carrito", "id = ?", new String[]{String.valueOf(idCarrito)});
        } else {
            ContentValues values = new ContentValues();
            values.put("cantidad", nuevaCantidad);
            db.update("carrito", values, "id = ?", new String[]{String.valueOf(idCarrito)});
        }
    }

    // Elimina toda la fila del carrito (botón de basura)
    public void eliminarItemCarrito(int idCarrito) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("carrito", "id = ?", new String[]{String.valueOf(idCarrito)});
    }

    public Cursor obtenerProductos() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT MIN(id), nombre, precio, categoria FROM productos GROUP BY nombre ORDER BY MIN(id) ASC", null);
    }

    public Cursor obtenerCarrito() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM carrito", null);
    }
}