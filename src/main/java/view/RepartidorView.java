package view;

import dao.RepartidorDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import model.Repartidor;

import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Vista JavaFX para gestionar repartidores.
 *
 * Gestiona la entidad Repartidor de forma directa (tabla única):
 * - Usa RepartidorDAO para las operaciones CRUD (insert, update, findAll).
 * - La tabla y el formulario gestionan: ID, Nombre, Teléfono y Vehículo.
 *
 * Funcionalidades implementadas:
 * - Inserción: Soporta ID autogenerado o manual (si no existe).
 * - Actualización: Permite modificar datos de un repartidor existente.
 * - Búsqueda: Filtrado en memoria mediante Streams sobre la lista cargada.
 */
public class RepartidorView {

    private final BorderPane root = new BorderPane();
    private final RepartidorDAO repartidorDAO = new RepartidorDAO();

    // Tabla y datos
    private final TableView<Repartidor> tabla = new TableView<>();
    private final ObservableList<Repartidor> datos = FXCollections.observableArrayList();

    // Campos de formulario
    private final TextField txtId = new TextField();
    private final TextField txtNombre = new TextField();
    private final TextField txtTlf = new TextField();
    private final TextField txtVehiculo = new TextField();

    // Botones CRUD
    private final Button btnNuevo      = new Button("Nuevo");
    private final Button btnGuardar    = new Button("Guardar");    // Para Insert
    private final Button btnActualizar = new Button("Actualizar"); // Para Update
    private final Button btnBorrar     = new Button("Borrar");
    private final Button btnRecargar   = new Button("Recargar");

    // Búsqueda
    private final TextField txtBuscar          = new TextField();
    private final Button    btnBuscar          = new Button("Buscar");
    private final Button    btnLimpiarBusqueda = new Button("Limpiar");

    public RepartidorView() {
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
        TableColumn<Repartidor, Number> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(r ->
                new javafx.beans.property.SimpleIntegerProperty(r.getValue().getId()));

        TableColumn<Repartidor, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(r ->
                new javafx.beans.property.SimpleStringProperty(r.getValue().getNombre()));

        TableColumn<Repartidor, String> colTlf = new TableColumn<>("Teléfono");
        colTlf.setCellValueFactory(r ->
                new javafx.beans.property.SimpleStringProperty(r.getValue().getTlf()));

        TableColumn<Repartidor, String> colVehiculo = new TableColumn<>("Vehículo");
        colVehiculo.setCellValueFactory(r ->
                new javafx.beans.property.SimpleStringProperty(r.getValue().getVehiculo()));

        tabla.getColumns().addAll(colId, colNombre, colTlf, colVehiculo);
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
        txtNombre.setPromptText("Nombre del repartidor");
        txtTlf.setPromptText("Teléfono");
        txtVehiculo.setPromptText("Ej: Moto, Furgoneta...");

        // Añadir al grid
        form.add(new Label("ID:"), 0, 0);
        form.add(txtId, 1, 0);

        form.add(new Label("Nombre:"), 0, 1);
        form.add(txtNombre, 1, 1);

        form.add(new Label("Teléfono:"), 0, 2);
        form.add(txtTlf, 1, 2);

        form.add(new Label("Vehículo:"), 0, 3);
        form.add(txtVehiculo, 1, 3);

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
        // Al seleccionar una fila, rellenar el formulario
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                txtId.setText(String.valueOf(newSel.getId()));
                txtNombre.setText(newSel.getNombre());
                txtTlf.setText(newSel.getTlf());
                txtVehiculo.setText(newSel.getVehiculo());

                txtId.setDisable(true); // Bloquear ID al editar
            }
        });

        btnNuevo.setOnAction(e -> limpiarFormulario());
        btnGuardar.setOnAction(e -> guardarRepartidor());
        btnActualizar.setOnAction(e -> actualizarRepartidor());
        btnBorrar.setOnAction(e -> borrarRepartidorSeleccionado());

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
     * Carga todos los repartidores desde la BD usando findAll()
     */
    private void recargarDatos() {
        try {
            List<Repartidor> lista = repartidorDAO.findAll();
            datos.setAll(lista);
        } catch (SQLException e) {
            mostrarError("Error al cargar repartidores", e);
        }
    }

    /**
     * Búsqueda de repartidores en la BD.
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
            List<Repartidor> todos = repartidorDAO.findAll();
            List<Repartidor> filtrados = todos.stream()
                    .filter(r ->
                            String.valueOf(r.getId()).contains(filtro) ||
                                    r.getNombre().toLowerCase().contains(filtro) ||
                                    (r.getTlf() != null && r.getTlf().contains(filtro)) ||
                                    (r.getVehiculo() != null && r.getVehiculo().toLowerCase().contains(filtro))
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
        txtVehiculo.clear();
        txtId.setDisable(false);
        tabla.getSelectionModel().clearSelection();
    }

    /**
     * Guardar repartidor:
     *  - Si no existe en la BD → INSERT usando insert()
     */
    private void guardarRepartidor() {
        if (txtNombre.getText().isBlank() ||
                txtTlf.getText().isBlank() ||
                txtVehiculo.getText().isBlank()) {

            mostrarAlerta("Campos obligatorios",
                    "Debes rellenar nombre, tlf y vehiculo.");
            return;
        }

        try {
            int id = 0;
            if (!txtId.getText().isBlank()) {
                try {
                    id = Integer.parseInt(txtId.getText().trim());
                } catch (NumberFormatException e) {
                    mostrarAlerta("ID Inválido", "El ID debe ser un número.");
                    return;
                }
            }

            // Comprobar si ya existe
            if (id > 0 && repartidorDAO.findById(id) != null) {
                mostrarAlerta("Error", "El ID " + id + " ya existe. Usa el botón 'Actualizar' para modificarlo.");
                return;
            }

            Repartidor r = new Repartidor();
            if (id > 0) r.setId(id);
            r.setNombre(txtNombre.getText().trim());
            r.setTlf(txtTlf.getText().trim());
            r.setVehiculo(txtVehiculo.getText().trim());

            repartidorDAO.insert(r);
            mostrarInfo("Éxito", "Repartidor insertado correctamente.");

            limpiarFormulario();
            recargarDatos();

        } catch (SQLException e) {
            mostrarError("Error al guardar", e);
        }
    }

    /**
     * Actualizar repartidor seleccionado.
     */
    private void actualizarRepartidor() {
        // Validamos que haya un ID seleccionado (porque para actualizar necesitamos PK)
        if (txtId.getText().isBlank()) {
            mostrarAlerta("Selección requerida", "Selecciona un repartidor de la lista para actualizar.");
            return;
        }

        if (txtNombre.getText().isBlank()) {
            mostrarAlerta("Datos incompletos", "El nombre es obligatorio.");
            return;
        }

        try {
            int id = Integer.parseInt(txtId.getText().trim());

            Repartidor r = new Repartidor();
            r.setId(id);
            r.setNombre(txtNombre.getText().trim());
            r.setTlf(txtTlf.getText().trim());
            r.setVehiculo(txtVehiculo.getText().trim());

            // Llamada al DAO
            repartidorDAO.update(r);

            mostrarInfo("Éxito", "Repartidor actualizado correctamente.");
            limpiarFormulario();
            recargarDatos();

        } catch (NumberFormatException e) {
            mostrarError("Error ID", new Exception("El ID no es válido."));
        } catch (SQLException e) {
            mostrarError("Error SQL", e);
        }
    }

    /**
     * Borrar repartidor seleccionado.
     */
    private void borrarRepartidorSeleccionado() {
        Repartidor sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarAlerta("Selección", "Por favor, selecciona un repartidor de la tabla.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Borrar Repartidor");
        confirm.setHeaderText("¿Estás seguro?");
        confirm.setContentText("Vas a borrar a: " + sel.getNombre());

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {

                repartidorDAO.deleteById(sel.getId());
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