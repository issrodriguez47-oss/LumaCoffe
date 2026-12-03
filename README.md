<p align="center">
  <img src="app/src/main/res/drawable/lumalogo.png" alt="Logo de LuMa Coffee" width="180">
</p>

# LuMa Coffee

App Android para ordenar, personalizar y pagar productos de la cafetería LuMa Coffee, ubicada junto al Campus Central de la UPAEP (Puebla), y recoger el pedido en tienda con un código QR.

Proyecto final de **ISW211 – Programación de Dispositivos Móviles**, UPAEP, Otoño 2026.

## Integrantes del equipo

- Magali Ismerai Rodriguez Rodriguez - 3481988
- Luis Domingo Solano Barrientos - 26270321

## Descripción general

LuMa Coffee permite que el cliente cree una cuenta, inicie sesión con contraseña o con su huella, consulte el menú y personalice bebidas y alimentos. Los productos se agregan a un carrito donde se ajustan las cantidades. El pago se autoriza con la huella del teléfono y la app genera un código QR que el cliente muestra en caja para recoger su pedido. Cada compra suma puntos de lealtad y queda guardada en un historial.

La app funciona sin conexión a internet: toda la información se guarda en una base de datos SQLite dentro del teléfono.

## Problema o necesidad que atiende

Los estudiantes de la UPAEP tienen recesos cortos entre clases, y en las horas pico las filas de la cafetería hacen que pierdan tiempo o se queden sin comprar. Ordenar en caja tampoco permite revisar con calma el menú y los extras, ni lleva un registro de las compras o recompensas de cada cliente.

LuMa Coffee resuelve esto dejando que el cliente ordene y pague desde su teléfono, y solo pase a recoger su pedido con el QR.

## Funcionalidades principales

| Función | Descripción |
| --- | --- |
| Cuenta de usuario | Registro con nombre, correo y contraseña. Inicio de sesión con contraseña o huella digital. |
| Menú personalizable | Bebidas: tamaño, tipo de leche y preparación. Alimentos: temperatura y complemento. El precio se actualiza con los extras. |
| Carrito | Agregar productos, cambiar cantidades con (+) y (−), eliminar productos y ver el total en MXN. |
| Pago biométrico | El pago se confirma con la huella del teléfono (si el teléfono no tiene huella, se confirma directamente). |
| Código QR | Al pagar se genera un QR con el total y los puntos ganados, y se puede guardar en la galería. |
| Puntos e historial | 1 punto por cada $10 MXN de compra. La pantalla de inicio muestra los puntos y el historial de compras. |
| Ubicación | Muestra la distancia a la sucursal usando el GPS y abre la ruta en una app de mapas. |

### Pantallas

1. **Splash:** logo de bienvenida.
2. **Inicio de sesión:** correo y contraseña, o huella.
3. **Registro:** creación de cuenta.
4. **Inicio:** saludo según la hora, puntos, distancia a la tienda e historial de compras.
5. **Menú:** productos y personalización.
6. **Carrito y pago:** carrito, pago con huella, QR, guardar QR y ruta a la sucursal.

## Cómo clonar, abrir, compilar y ejecutar

### Requisitos

- Android Studio (versión reciente).
- JDK 11 o superior (Android Studio ya incluye uno).
- Un teléfono Android 7.0 (API 24) o superior, o un emulador.
- Opcional: huella digital configurada en el teléfono para probar el inicio de sesión y el pago biométrico.

### 1. Clonar el repositorio

```bash
git clone https://github.com/issrodriguez47-oss/LumaCoffe.git
```

También se puede hacer desde Android Studio: **File → New → Project from Version Control**, pegar la URL del repositorio y dar **Clone**.

### 2. Abrir el proyecto

1. Abrir Android Studio.
2. Seleccionar **Open** y elegir la carpeta `LumaCoffe`.
3. Esperar a que Gradle termine de sincronizar (barra de progreso abajo a la derecha).

### 3. Compilar

- Menú **Build → Make Project** (o `Ctrl + F9`).

### 4. Ejecutar

1. Conectar el teléfono por USB con la **depuración USB** activada (Ajustes → Opciones de desarrollador), o iniciar un emulador desde el **Device Manager**.
2. Elegir el dispositivo en la barra superior y presionar **Run ▶** (`Shift + F10`).
3. Al abrir la app por primera vez, aceptar los permisos de ubicación.

### Uso rápido

1. Crear una cuenta en **Registrarse**.
2. En la pantalla de inicio, tocar **Ver Menú**.
3. Elegir un producto, personalizarlo y agregarlo al carrito.
4. Ir al carrito y tocar **Autorizar pago**; confirmar con la huella.
5. Mostrar el código QR en la cafetería para recoger el pedido.

## Tecnologías utilizadas

| Tecnología | Uso en el proyecto |
| --- | --- |
| Java 11 | Lenguaje de programación de la app |
| Android Studio y Gradle (Kotlin DSL) | Desarrollo y compilación |
| Android SDK (mínimo API 24, objetivo API 37) | Plataforma |
| AndroidX AppCompat, ConstraintLayout y CardView | Interfaz de usuario |
| Material Components | Botones y estilos de Material Design |
| SQLite (`SQLiteOpenHelper`) | Base de datos local: usuarios, productos, carrito y compras |
| AndroidX Biometric | Inicio de sesión y autorización de pago con huella |
| Google Play Services Location | GPS para calcular la distancia a la sucursal |
| ZXing / ZXing Android Embedded | Generación del código QR |
| MediaStore | Guardar el código QR en la galería |
| Git y GitHub | Control de versiones |

## Estructura del proyecto

```
LumaCoffe/
├── app/src/main/
│   ├── java/com/luigi/lumacoffe/
│   │   ├── SplashActivity.java       # Pantalla de bienvenida
│   │   ├── LoginActivity.java        # Inicio de sesión (contraseña y huella)
│   │   ├── RegisterActivity.java     # Registro de cuenta
│   │   ├── HomeActivity.java         # Saludo, puntos, distancia GPS e historial
│   │   ├── MenuActivity.java         # Menú y personalización de productos
│   │   ├── CheckoutQRActivity.java   # Carrito, pago biométrico, QR y ruta
│   │   └── DBHelper.java             # Base de datos SQLite
│   ├── res/layout/                   # Diseños XML de las pantallas
│   └── AndroidManifest.xml           # Actividades y permisos
├── build.gradle.kts
└── README.md
```

## Evidencias visuales

<!-- Para agregar capturas: guardarlas en una carpeta "capturas" dentro del proyecto
     con estos nombres y se mostrarán aquí automáticamente en GitHub. -->

| Inicio de sesión | Inicio | Menú |
| --- | --- | --- |
| ![Inicio de sesión](capturas/login.png) | ![Inicio](capturas/home.png) | ![Menú](capturas/menu.png) |

| Personalización | Carrito | Código QR |
| --- | --- | --- |
| ![Personalización](capturas/personalizar.png) | ![Carrito](capturas/carrito.png) | ![Código QR](capturas/qr.png) |

## Documentación

- Documento de requerimientos: [docs/Documento_de_Requerimientos_LumaCoffe.pdf](docs/Documento_de_Requerimientos_LumaCoffe.pdf)
- Prototipos de interfaz: [docs/prototipos.pdf](docs/prototipos.pdf)
- Modelo de base de datos: [docs/base_de_datos](docs/base_de_datos/Explicacion_base_de_datos.md) (script SQL, diagrama y explicación)
