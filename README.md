# 🚀 JavaFX + JDBC: Gestión de Lampreas Violeta

> **Sistema ERP (Enterprise Resource Planning) de escritorio desarrollado en Java para la gestión integral de inventario, ventas y logística de una empresa comercial.**

---

<br>

<div align="center">
  <table>
    <tr>
      <td align="center"><b>Gestión de pedidos</b><br><br>
        <img src="capturas/pedidos.png" width="250" alt="Gestión de pedidos">
      </td>
      <td align="center"><b>Gestión de Entidades</b><br><br>
        <img src="capturas/comerciales.png" width="250" alt="Vista de entidades">
      </td>
      <td align="center"><b>Diseño y estilos</b><br><br>
        <img src="capturas/notificacion_guardado.png" width="250" alt="Estilos CSS Violeta">
      </td>
    </tr>
  </table>
</div>

<br>

---

## 📖 Descripción del proyecto

Este proyecto es un sistema CRUD completo (Create, Read, Update, Delete) diseñado para gestionar el flujo de negocio de una empresa. La aplicación permite administrar clientes, productos, pedidos, comerciales y repartidores, conectándose a una base de datos **PostgreSQL**.

Uno de los puntos fuertes del sistema es el cuidado en la gestión de datos (evitando pérdidas en la información mediante **Borrado Lógico**) y su capacidad de exportación/importación de datos en formato **JSON**.

## 🚀 Ampliación y funcionalidades desarrolladas

Evolución del proyecto y nuevas funcionalidades:

* **⚡ Funcionalidades CRUD completas:** Implementación de funciones para **Buscar, Actualizar y Borrar** en todas las entidades, no solo insertar.
* **👥 Nuevos módulos:** Desarrollo desde cero de la gestión para **Comerciales** y **Repartidores** (Modelos, DAOs y Vistas).
* **👁️ Vistas unificadas:** Todas las entidades se gestionan desde pestañas integradas (`View`), ofreciendo una experiencia de usuario coherente..
* **🔎 Buscador dinámico:** Filtrado en tiempo real por ID o texto en todas las tablas.
* **🗑️ Borrado lógico:** Los productos no se eliminan físicamente, sino que se marcan como "descatalogados".
* **🎨 UI/UX Azul:** Diseño de interfaz moderno mediante **CSS externo**.
* **💾 Exportación JSON:** Uso avanzado de **Jackson**, adaptado para trabajar correctamente con fechas (`LocalDate`) y evitar problemas de recursividad.

## 📂 Arquitectura del proyecto

La aplicación sigue el patrón **MVC (Modelo–Vista–Controlador)**, separando claramente responsabilidades para facilitar el mantenimiento y futuras ampliaciones:

| Paquete | Responsabilidad                                                                                              |
| :--- |:-------------------------------------------------------------------------------------------------------------|
| **`model`** | **(POJOs)** Clases que representan las entidades (Cliente, Pedido, Comercial, etc.), preparadas para JSON.   |
| **`dao`** | **(Data Access Object)** Capa de acceso a datos: consultas SQL, operaciones CRUD y gestión de transacciones. |
| **`view`** | **(Interfaz)** Clases JavaFX: tablas, formularios y controles de interacción.                                |
| **`db / services`** | **(Servicios)** Conexión a Base de Datos (`Db.java`) y utilidades de exportación (`JsonIO`).                 |
| **`resources`** | **(Assets)** Archivos de configuración y hojas de estilo (`estilos.css`).                                    |

## 🛠️ Stack tecnológico

* **Lenguaje:** Java 17+
* **Interfaz Gráfica:** JavaFX 20+
* **Base de Datos:** PostgreSQL
* **Persistencia:** JDBC (Java Database Connectivity)
* **Estilos:** CSS3 (JavaFX CSS)
* **Librerías Externas:** Jackson (para serialización JSON)

## 🧠 Aspectos clave de la implementación

### 1. Gestión de fechas en JSON
Se ha adaptado el modelo `Pedido` para que JavaFX trabaje cómodamente con `LocalDate`, mientras que Jackson gestiona las fechas en formato texto durante la serialización.

### 2. Cuidado de la integridad de los datos
El sistema impide borrar clientes o productos que tienen pedidos asociados. En su lugar:
* El **borrado lógico** (`activo = false`) oculta productos descatalogados sin afectar a pedidos antiguos.
* El **borrado físico** solo se permite desde SQL o cuando no existen relaciones dependientes.

### 3. Arquitectura maestro-detalle
La vista de **Pedidos** implementa una lógica compleja de eventos: al seleccionar un pedido (Maestro), se desbloquea y carga dinámicamente la tabla de líneas de pedido (Detalle), gestionando los totales automáticamente.

## 🚀 Cómo ejecutar el proyecto

1.  **Configuración de Base de Datos:**
    Asegúrate de tener PostgreSQL en funcionamiento y revisa el archivo `src/db/Db.java` con tus credenciales de conexión (`URL`, `USER`, `PASS`).

2.  **Ejecución de la aplicación (ERP Completo):**
    Para iniciar la aplicación con interfaz gráfica y todas sus funcionalidades, ejecuta la clase principal:
    > **Archivo:** `src/app/LampreasVioletaApp.java`

    Esta clase se encarga de arrancar JavaFX, aplicar los estilos visuales y mostrar la ventana principal de la aplicación.

3.  **Prueba de Backend (Consola):**
    Si prefieres verificar la lógica de negocio, la conexión con la bases de datos sin abrir la interfaz gráfica, puedes ejecutar:
    > **Archivo:** `DemoRelaciones.java`

    Este script lanza varias consultas de prueba y muestra los resultados por consola, permitiendo comprobar que los pedidos y sus líneas asociadas se recuperan correctamente.

---

*Repo creado como parte de mi aprendizaje en Java. ¡Todo feedback es bienvenido!*