# Modelo de base de datos – LuMa Coffee

**Integrantes:** Magali Ismerai Rodriguez Rodriguez (3481988) · Luis Domingo Solano Barrientos (26270321)

**Archivos:** `LuMaCoffee_schema.sql` (script) · `diagrama_base_de_datos.png` (diagrama)

![Diagrama de la base de datos](diagrama_base_de_datos.png)

## Cómo se almacena la información

La app usa una base de datos **SQLite local** (`LuMaCoffee.db`) dentro del teléfono, creada por la clase `DBHelper` (`SQLiteOpenHelper`). Tiene 4 tablas:

| Tabla | Qué guarda |
| --- | --- |
| usuarios | Cuentas: nombre, correo (único), contraseña y puntos acumulados |
| productos | Menú: nombre, precio base y categoría (bebida o alimento). Se llena al crear la base |
| carrito | Productos que el usuario va a comprar, con su personalización, precio final y cantidad |
| compras | Historial: usuario, detalle, total, puntos ganados y fecha |

La relación principal es **usuarios 1 — N compras** mediante `compras.usuario_id`.

## Cómo se consulta

- **Inicio de sesión:** busca un usuario con el correo y la contraseña escritos.
- **Inicio:** consulta el nombre y los puntos del usuario y su historial de compras, de la más reciente a la más antigua.
- **Menú:** lee todos los productos de la tabla `productos`.
- **Carrito:** lee todas las filas de `carrito` y calcula el total.

## Cómo se actualiza

- **Registro:** inserta un usuario nuevo con 0 puntos.
- **Agregar al carrito:** si el mismo producto personalizado ya existe, suma 1 a la cantidad; si no, inserta una fila nueva.
- **Botones (+), (−) y basura:** actualizan la cantidad o eliminan la fila; si la cantidad llega a 0, se borra.
- **Pago:** inserta la compra en `compras`, suma los puntos al usuario (1 punto por cada $10 MXN) y vacía el carrito.

## Decisiones de diseño

- **Carrito y compras guardan texto y precio, no `producto_id`.** Cada producto se personaliza (tamaño, leche, extras), así que se guarda la descripción completa, por ejemplo *"Latte (Grande, Avena, Frío)"*, con el precio final de ese momento. Si después cambia el precio base en `productos`, el historial de compras no se altera.
- **El carrito es temporal.** Como la base vive en el teléfono del cliente, el carrito funciona como memoria de la compra en curso y se vacía al confirmar el pago, cuando el resumen pasa a `compras`.
