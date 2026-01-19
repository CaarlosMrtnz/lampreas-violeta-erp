package view;

import dao.ProductoDAO;
import model.Producto;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

import java.sql.SQLException;
import java.util.List;

public class ProductoView {

    private final BorderPane root = new BorderPane();
    private final ProductoDAO productoDAO = new ProductoDAO();

    // Tabla y datos
    private final TableView<Producto> tabla = new TableView<>();
    private final ObservableList<Producto> datos = FXCollections.observableArrayList();

    // Campos de formulario
    private final TextField txtId = new TextField();
    private final TextField txtNombre = new TextField();
    private final TextField txtPrecio = new TextField();

    // Botones CRUD
    private final Button btnNuevo      = new Button("Nuevo");
    private final Button btnGuardar    = new Button("Guardar");    // Insert
    private final Button btnActualizar = new Button("Actualizar"); // Update
    private final Button btnBorrar     = new Button("Borrar");
    private final Button btnRecargar   = new Button("Recargar");

    // Búsqueda
    private final TextField txtBuscar          = new TextField();
    private final Button    btnBuscar          = new Button("Buscar");
    private final Button    btnLimpiarBusqueda = new Button("Limpiar");

    public ProductoView() {
        configurarTabla();
        configurarFormulario();
        configurarEventos();
        recargarDatos();
    }

    public Parent getRoot() {
        return root;
    }

    /* =========================================================
       CONFIGURACIÓN INTERFAZ
       ========================================================= */

    private void configurarTabla() {
        TableColumn<Producto, Number> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(p ->
                new javafx.beans.property.SimpleIntegerProperty(p.getValue().getId()));

        TableColumn<Producto, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(p ->
                new javafx.beans.property.SimpleStringProperty(p.getValue().getNombre()));

        TableColumn<Producto, Number> colPrecio = new TableColumn<>("Precio");
        colPrecio.setCellValueFactory(p ->
                new javafx.beans.property.SimpleDoubleProperty(p.getValue().getPrecio()));

        tabla.getColumns().addAll(colId, colNombre, colPrecio);
        tabla.setItems(datos);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY); // Ajuste automático ancho

        root.setCenter(tabla);
    }

    private void configurarFormulario() {
        GridPane form = new GridPane();
        form.setPadding(new Insets(10));
        form.setHgap(10);
        form.setVgap(10);

        // Configuración de campos
        txtId.setPromptText("ID (Auto o Manual)");
        txtNombre.setPromptText("Nombre del producto");
        txtPrecio.setPromptText("0.00");

        // Añadir al grid
        form.add(new Label("ID:"), 0, 0);
        form.add(txtId, 1, 0);

        form.add(new Label("Nombre:"), 0, 1);
        form.add(txtNombre, 1, 1);

        form.add(new Label("Precio:"), 0, 2);
        form.add(txtPrecio, 1, 2);

        // Zona botones CRUD
        HBox botonesCrud = new HBox(10, btnNuevo, btnGuardar, btnActualizar, btnBorrar, btnRecargar);
        botonesCrud.setPadding(new Insets(10, 0, 0, 0));

        // Zona de búsqueda
        HBox zonaBusqueda = new HBox(10,
                new Label("Buscar:"), txtBuscar, btnBuscar, btnLimpiarBusqueda);
        zonaBusqueda.setPadding(new Insets(10, 0, 10, 0));

        BorderPane bottom = new BorderPane();
        bottom.setTop(zonaBusqueda);
        bottom.setCenter(form);
        bottom.setBottom(botonesCrud);

        root.setBottom(bottom);
    }

    private void configurarEventos() {
        // Al seleccionar fila, rellenar formulario
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                txtId.setText(String.valueOf(newSel.getId()));
                txtNombre.setText(newSel.getNombre());
                txtPrecio.setText(String.valueOf(newSel.getPrecio()));

                txtId.setDisable(true); // Bloquear ID al editar
            }
        });

        btnNuevo.setOnAction(e -> limpiarFormulario());
        btnGuardar.setOnAction(e -> guardarProducto());
        btnActualizar.setOnAction(e -> actualizarProducto());
        btnBorrar.setOnAction(e -> borrarProductoSeleccionado());

        btnRecargar.setOnAction(e -> {
            txtBuscar.clear();
            recargarDatos();
        });

        btnBuscar.setOnAction(e -> buscarProductos());
        btnLimpiarBusqueda.setOnAction(e -> {
            txtBuscar.clear();
            recargarDatos();
        });
    }

    /* =========================================================
       LÓGICA DE NEGOCIO
       ========================================================= */

    private void recargarDatos() {
        try {
            List<Producto> lista = productoDAO.findAll();
            datos.setAll(lista);
        } catch (SQLException e) {
            mostrarError("Error al cargar productos", e);
        }
    }

    private void buscarProductos() {
        String filtro = txtBuscar.getText().trim();
        if (filtro.isEmpty()) {
            recargarDatos();
            return;
        }

        try {
            List<Producto> lista = productoDAO.search(filtro);
            datos.setAll(lista);
        } catch (SQLException e) {
            mostrarError("Error al buscar", e);
        }
    }

    private void limpiarFormulario() {
        txtId.clear();
        txtNombre.clear();
        txtPrecio.clear();

        txtId.setDisable(false); // Permitir escribir ID para nuevos registros manuales
        tabla.getSelectionModel().clearSelection();
    }

    // Insertar (Guardar nuevo)
    private void guardarProducto() {
        if (txtNombre.getText().isBlank() || txtPrecio.getText().isBlank()) {
            mostrarAlerta("Datos incompletos", "El nombre y el precio son obligatorios.");
            return;
        }

        try {
            // ID Opcional (Manual)
            int id = 0;
            if (!txtId.getText().isBlank()) {
                try {
                    id = Integer.parseInt(txtId.getText().trim());
                } catch (NumberFormatException e) {
                    mostrarAlerta("ID Inválido", "El ID debe ser un número entero.");
                    return;
                }
            }

            // Validar Precio
            double precio;
            try {
                precio = Double.parseDouble(txtPrecio.getText().replace(",", ".")); // Acepta coma o punto
            } catch (NumberFormatException e) {
                mostrarAlerta("Precio Inválido", "El precio debe ser un número válido.");
                return;
            }

            // Comprobar si ya existe ID manual
            if (id > 0 && productoDAO.findById(id) != null) {
                mostrarAlerta("Error", "El ID " + id + " ya existe. Usa 'Actualizar'.");
                return;
            }

            // Crear Objeto
            Producto p = new Producto(id, txtNombre.getText().trim(), precio);

            // Guardar
            productoDAO.insert(p);

            mostrarInfo("Éxito", "Producto insertado correctamente.");
            limpiarFormulario();
            recargarDatos();

        } catch (SQLException e) {
            mostrarError("Error SQL al guardar", e);
        }
    }

    // Actualizar (Update)
    private void actualizarProducto() {
        if (txtId.getText().isBlank()) {
            mostrarAlerta("Selección requerida", "Selecciona un producto para actualizar.");
            return;
        }

        if (txtNombre.getText().isBlank()) {
            mostrarAlerta("Datos incompletos", "El nombre es obligatorio.");
            return;
        }

        try {
            int id = Integer.parseInt(txtId.getText().trim());

            double precio;
            try {
                precio = Double.parseDouble(txtPrecio.getText().replace(",", "."));
            } catch (NumberFormatException e) {
                mostrarAlerta("Precio Inválido", "El precio debe ser numérico.");
                return;
            }

            Producto p = new Producto(id, txtNombre.getText().trim(), precio);

            productoDAO.update(p);

            mostrarInfo("Éxito", "Producto actualizado correctamente.");
            limpiarFormulario();
            recargarDatos();

        } catch (NumberFormatException e) {
            mostrarError("Error ID", new Exception("El ID no es válido."));
        } catch (SQLException e) {
            mostrarError("Error SQL", e);
        }
    }

    // Borrar (Delete)
    private void borrarProductoSeleccionado() {
        Producto sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarAlerta("Selección", "Por favor, selecciona un producto para borrar.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Borrar Producto");
        confirm.setHeaderText("¿Estás seguro?");
        confirm.setContentText("Vas a borrar: " + sel.getNombre() + "\n(Cuidado: Si está en pedidos, podría fallar)");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                productoDAO.delete(sel.getId());

                mostrarInfo("Éxito", "Producto eliminado.");
                recargarDatos();
                limpiarFormulario();

            } catch (SQLException e) {
                mostrarError("Error al borrar", e);
            }
        }
    }

    /* =========================================================
       DIÁLOGOS
       ========================================================= */

    private void mostrarError(String titulo, Exception e) {
        e.printStackTrace();
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(titulo);
        alert.setContentText(e.getMessage());
        alert.showAndWait();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Atención");
        alert.setHeaderText(titulo);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void mostrarInfo(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Información");
        alert.setHeaderText(titulo);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}