package view;

import dao.ComercialDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import model.Comercial;

import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Vista JavaFX para gestionar comerciales.
 *
 * Encargada de la administración de la tabla 'comercial':
 * - Se comunica con la BD a través de ComercialDAO.
 * - Gestiona los campos: ID, Nombre, Teléfono, Zona y Ventas.
 * - Incluye conversión y validación de tipos para el campo 'Ventas' (Integer).
 *
 * Capacidades actuales:
 * - Carga completa de datos y refresco de tabla.
 * - Creación de nuevos comerciales (con detección de ID manual vs automático).
 * - Modificación de datos (Update) bloqueando el ID para mantener la integridad.
 */
public class ComercialView {

    private final BorderPane root = new BorderPane();
    // Asumimos que existe ComercialDAO con los métodos estándar
    private final ComercialDAO comercialDAO = new ComercialDAO();

    // Tabla y datos
    private final TableView<Comercial> tabla = new TableView<>();
    private final ObservableList<Comercial> datos = FXCollections.observableArrayList();

    // Campos de formulario
    private final TextField txtId     = new TextField();
    private final TextField txtNombre = new TextField();
    private final TextField txtTlf    = new TextField();
    private final TextField txtZona   = new TextField();
    private final TextField txtVentas = new TextField();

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

    public ComercialView() {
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
        TableColumn<Comercial, Number> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(c ->
                new javafx.beans.property.SimpleIntegerProperty(c.getValue().getId()));

        TableColumn<Comercial, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getNombre()));

        TableColumn<Comercial, String> colTlf = new TableColumn<>("Teléfono");
        colTlf.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getTlf()));

        TableColumn<Comercial, String> colZona = new TableColumn<>("Zona");
        colZona.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getZona()));

        TableColumn<Comercial, Number> colVentas = new TableColumn<>("Ventas");
        colVentas.setCellValueFactory(c ->
                new javafx.beans.property.SimpleIntegerProperty(c.getValue().getVentas()));

        tabla.getColumns().addAll(colId, colNombre, colTlf, colZona, colVentas);
        tabla.setItems(datos);

        root.setCenter(tabla);
    }

    private void configurarFormulario() {
        GridPane form = new GridPane();
        form.setPadding(new Insets(10));
        form.setHgap(10);
        form.setVgap(10);

        // Configuración de campos
        txtId.setPromptText("ID (Auto o Manual)");
        txtNombre.setPromptText("Nombre del comercial");
        txtTlf.setPromptText("Teléfono");
        txtZona.setPromptText("Zona (Norte, Sur...)");
        txtVentas.setPromptText("Nº Ventas (Entero)");

        // Añadir al grid
        form.add(new Label("ID:"), 0, 0);
        form.add(txtId, 1, 0);

        form.add(new Label("Nombre:"), 0, 1);
        form.add(txtNombre, 1, 1);

        form.add(new Label("Teléfono:"), 0, 2);
        form.add(txtTlf, 1, 2);

        form.add(new Label("Zona:"), 0, 3);
        form.add(txtZona, 1, 3);

        form.add(new Label("Ventas:"), 0, 4);
        form.add(txtVentas, 1, 4);

        // Botones
        HBox botonesCrud = new HBox(10, btnNuevo, btnGuardar, btnActualizar, btnBorrar, btnRecargar);
        botonesCrud.setPadding(new Insets(10, 0, 0, 0));

        // Búsqueda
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
                txtTlf.setText(newSel.getTlf());
                txtZona.setText(newSel.getZona());
                txtVentas.setText(String.valueOf(newSel.getVentas()));

                txtId.setDisable(true); // Bloquear ID al editar
            }
        });

        btnNuevo.setOnAction(e -> limpiarFormulario());
        btnGuardar.setOnAction(e -> guardarComercial());
        btnActualizar.setOnAction(e -> actualizarComercial());
        btnBorrar.setOnAction(e -> borrarComercial());

        btnRecargar.setOnAction(e -> {
            txtBuscar.clear();
            recargarDatos();
        });

        btnBuscar.setOnAction(e -> buscarEnMemoria());
        btnLimpiarBusqueda.setOnAction(e -> {
            txtBuscar.clear();
            recargarDatos();
        });
    }

    /* =========================================================
       LÓGICA DE NEGOCIO
       ========================================================= */

    /**
     * Carga todos los comerciales desde la BD usando findAll()
     */
    private void recargarDatos() {
        try {
            List<Comercial> lista = comercialDAO.findAll();
            datos.setAll(lista);
        } catch (SQLException e) {
            mostrarError("Error al cargar comerciales", e);
        }
    }

    /**
     * Búsqueda de comerciales en la BD.
     *
     * Se carga toda la lista (findAll) y se filtra con streams.
     */
    private void buscarEnMemoria() {
        String filtro = txtBuscar.getText().trim().toLowerCase();
        if (filtro.isEmpty()) {
            recargarDatos();
            return;
        }
        try {
            List<Comercial> todos = comercialDAO.findAll();
            List<Comercial> filtrados = todos.stream()
                    .filter(c ->
                            String.valueOf(c.getId()).contains(filtro) ||
                                    c.getNombre().toLowerCase().contains(filtro) ||
                                    (c.getZona() != null && c.getZona().toLowerCase().contains(filtro)) ||
                                    (c.getTlf() != null && c.getTlf().contains(filtro))
                    )
                    .collect(Collectors.toList());
            datos.setAll(filtrados);
        } catch (SQLException e) {
            mostrarError("Error al buscar", e);
        }
    }

    private void limpiarFormulario() {
        txtId.clear();
        txtNombre.clear();
        txtTlf.clear();
        txtZona.clear();
        txtVentas.clear();
        txtId.setDisable(false);
        tabla.getSelectionModel().clearSelection();
    }

    /**
     * Guardar repartidor:
     *  - Si no existe en la BD → INSERT usando insert()
     *  - Si existe → por ahora solo muestra un aviso.
     */
    private void guardarComercial() {
        if (txtNombre.getText().isBlank() ||
                txtTlf.getText().isBlank() ||
                txtZona.getText().isBlank()) {
            mostrarAlerta("Datos incompletos", "El nombre, el telefono y la zona son obligatorios.");
            return;
        }

        try {
            // ID Manual opcional
            int id = 0;
            if (!txtId.getText().isBlank()) {
                try {
                    id = Integer.parseInt(txtId.getText().trim());
                } catch (NumberFormatException e) {
                    mostrarAlerta("ID Inválido", "El ID debe ser un número.");
                    return;
                }
            }

            // Validar Ventas (Integer)
            int ventas = 0;
            if (!txtVentas.getText().isBlank()) {
                try {
                    ventas = Integer.parseInt(txtVentas.getText().trim());
                } catch (NumberFormatException e) {
                    mostrarAlerta("Ventas Inválido", "El campo ventas debe ser numérico.");
                    return;
                }
            }

            // Comprobar duplicado si hay ID manual
            if (id > 0 && comercialDAO.findById(id) != null) {
                mostrarAlerta("Error", "El ID " + id + " ya existe. Usa 'Actualizar'.");
                return;
            }

            // Crear Objeto
            Comercial c = new Comercial();
            if (id > 0) c.setId(id);
            c.setNombre(txtNombre.getText().trim());
            c.setTlf(txtTlf.getText().trim());
            c.setZona(txtZona.getText().trim());
            c.setVentas(ventas);

            comercialDAO.insert(c);
            mostrarInfo("Éxito", "Comercial insertado correctamente.");

            limpiarFormulario();
            recargarDatos();

        } catch (SQLException e) {
            mostrarError("Error SQL al guardar", e);
        }
    }

    /**
     * Actualizar comercial seleccionado.
     */
    private void actualizarComercial() {
        // Validamos que haya un ID seleccionado (porque para actualizar necesitamos PK)
        if (txtId.getText().isBlank()) {
            mostrarAlerta("Selección", "Selecciona un comercial para actualizar.");
            return;
        }
        if (txtNombre.getText().isBlank()) {
            mostrarAlerta("Datos", "El nombre es obligatorio.");
            return;
        }

        try {
            int id = Integer.parseInt(txtId.getText().trim());

            int ventas = 0;
            try {
                if(!txtVentas.getText().isBlank())
                    ventas = Integer.parseInt(txtVentas.getText().trim());
            } catch (NumberFormatException e) {
                mostrarAlerta("Error", "Las ventas deben ser un número.");
                return;
            }

            Comercial c = new Comercial(id,
                    txtNombre.getText().trim(),
                    txtTlf.getText().trim(),
                    txtZona.getText().trim(),
                    ventas);

            comercialDAO.update(c);
            mostrarInfo("Éxito", "Comercial actualizado.");

            limpiarFormulario();
            recargarDatos();

        } catch (NumberFormatException e) {
            mostrarError("ID Error", e);
        } catch (SQLException e) {
            mostrarError("Error SQL", e);
        }
    }

    /**
     * Borrar comercial seleccionado.
     */
    private void borrarComercial() {
        Comercial sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarAlerta("Selección", "Selecciona un comercial para borrar.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Borrar Comercial");
        confirm.setHeaderText("¿Seguro que quieres borrar?");
        confirm.setContentText("Se eliminará a: " + sel.getNombre());

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {

                comercialDAO.deleteById(sel.getId());
                recargarDatos();
                limpiarFormulario();

            } catch (Exception e) {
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
        alert.setTitle("Aviso");
        alert.setHeaderText(titulo);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void mostrarInfo(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Info");
        alert.setHeaderText(titulo);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}