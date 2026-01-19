package view;

import dao.ClienteDAO;
import model.Cliente;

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
import java.util.stream.Collectors;

import model.DetalleCliente;
import model.Repartidor;
import services.ClienteDetalle;
import dao.DetalleClienteDAO;

import java.util.HashMap;
import java.util.Map;

/**
 * Vista JavaFX para gestionar clientes.
 *
 * Versión preparada para trabajar más adelante con DetalleCliente,
 * pero de momento:
 *  - SOLO usa ClienteDAO (insert, findById, findAll).
 *  - La tabla muestra únicamente datos de Cliente (id, nombre, email).
 *  - Los campos de detalle (dirección, teléfono, notas) se muestran en el
 *    formulario, pero aún NO se guardan en BD.
 *
 * Cuando exista DetalleClienteDAO, podrás:
 *  - Cargar el detalle al seleccionar un cliente.
 *  - Guardar/actualizar detalle junto con el cliente.
 *  - Borrar detalle cuando borres un cliente.
 */
public class ClientesView {

    private final BorderPane root = new BorderPane();
    private final ClienteDAO clienteDAO = new ClienteDAO();

    private final ClienteDetalle clienteService = new ClienteDetalle();
    private final DetalleClienteDAO detalleClienteDAO = new DetalleClienteDAO();

    // Caché en memoria: idCliente -> detalle
    private final Map<Integer, DetalleCliente> cacheDetalles = new HashMap<>();

    // Tabla y datos
    private final TableView<Cliente> tabla = new TableView<>();
    private final ObservableList<Cliente> datos = FXCollections.observableArrayList();

    // Campos de formulario (Cliente)
    private final TextField txtId = new TextField();
    private final TextField txtNombre = new TextField();
    private final TextField txtEmail = new TextField();

    // Campos de formulario (DetalleCliente) – por ahora solo visuales
    private final TextField txtDireccion = new TextField();
    private final TextField txtTelefono  = new TextField();
    private final TextField txtNotas     = new TextField();

    // Botones CRUD
    private final Button btnNuevo    = new Button("Nuevo");
    private final Button btnGuardar  = new Button("Guardar");
    private final Button btnBorrar   = new Button("Borrar");
    private final Button btnActualizar = new Button("Actualizar"); // Para Update
    private final Button btnRecargar = new Button("Recargar");

    // Búsqueda
    private final TextField txtBuscar          = new TextField();
    private final Button    btnBuscar          = new Button("Buscar");
    private final Button    btnLimpiarBusqueda = new Button("Limpiar");

    public ClientesView() {
        configurarTabla();
        configurarFormulario();
        configurarEventos();
        recargarDatos(); // al iniciar la vista cargamos los clientes
    }

    public Parent getRoot() {
        return root;
    }

    /* =========================================================
       CONFIGURACIÓN INTERFAZ
       ========================================================= */

    private void configurarTabla() {
        TableColumn<Cliente, Number> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(c ->
                new javafx.beans.property.SimpleIntegerProperty(c.getValue().getId()));

        TableColumn<Cliente, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getNombre()));

        TableColumn<Cliente, String> colEmail = new TableColumn<>("Email");
        colEmail.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getEmail()));

        // ===== Columnas “placeholder” para DetalleCliente =====
        TableColumn<Cliente, String> colDireccion = new TableColumn<>("Dirección");
        colDireccion.setCellValueFactory(c -> {
            DetalleCliente d = cacheDetalles.get(c.getValue().getId());
            String valor = (d != null) ? d.getDireccion() : "";
            return new javafx.beans.property.SimpleStringProperty(valor);
        });

        TableColumn<Cliente, String> colTelefono = new TableColumn<>("Teléfono");
        colTelefono.setCellValueFactory(c -> {
            DetalleCliente d = cacheDetalles.get(c.getValue().getId());
            String valor = (d != null) ? d.getTelefono() : "";
            return new javafx.beans.property.SimpleStringProperty(valor);
        });

        TableColumn<Cliente, String> colNotas = new TableColumn<>("Notas");
        colNotas.setCellValueFactory(c -> {
            DetalleCliente d = cacheDetalles.get(c.getValue().getId());
            String valor = (d != null) ? d.getNotas() : "";
            return new javafx.beans.property.SimpleStringProperty(valor);
        });

        tabla.getColumns().addAll(colId, colNombre, colEmail,
                colDireccion, colTelefono, colNotas);
        tabla.setItems(datos);

        root.setCenter(tabla);
    }

    private void configurarFormulario() {
        GridPane form = new GridPane();
        form.setPadding(new Insets(10));
        form.setHgap(10);
        form.setVgap(10);

        // ----- Cliente -----
        txtId.setPromptText("ID (entero)");
        txtNombre.setPromptText("Nombre");
        txtEmail.setPromptText("Email");

        form.add(new Label("ID:"), 0, 0);
        form.add(txtId, 1, 0);
        form.add(new Label("Nombre:"), 0, 1);
        form.add(txtNombre, 1, 1);
        form.add(new Label("Email:"), 0, 2);
        form.add(txtEmail, 1, 2);

        // ----- DetalleCliente (solo UI, sin BD de momento) -----
        txtDireccion.setPromptText("Dirección");
        txtTelefono.setPromptText("Teléfono");
        txtNotas.setPromptText("Notas");

        form.add(new Label("Dirección:"), 0, 3);
        form.add(txtDireccion, 1, 3);
        form.add(new Label("Teléfono:"), 0, 4);
        form.add(txtTelefono, 1, 4);
        form.add(new Label("Notas:"), 0, 5);
        form.add(txtNotas, 1, 5);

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
        // Cuando seleccionamos una fila en la tabla, pasamos los datos al formulario
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                // 1. Cargar datos del Cliente (Esto ya lo tenías bien)
                txtId.setText(String.valueOf(newSel.getId()));
                txtNombre.setText(newSel.getNombre());
                txtEmail.setText(newSel.getEmail());
                txtId.setDisable(true);

                // 2. Cargar datos del Detalle (¡AQUÍ ESTABA EL FALLO!)
                // Buscamos en el mapa que ya cargaste en recargarDatos()
                DetalleCliente d = cacheDetalles.get(newSel.getId());

                if (d != null) {
                    // Si existe detalle, rellenamos los campos
                    txtDireccion.setText(d.getDireccion() != null ? d.getDireccion() : "");
                    txtTelefono.setText(d.getTelefono() != null ? d.getTelefono() : "");
                    txtNotas.setText(d.getNotas() != null ? d.getNotas() : "");
                } else {
                    // Si no tiene detalle, limpiamos los campos para escribir unos nuevos
                    txtDireccion.clear();
                    txtTelefono.clear();
                    txtNotas.clear();
                }
            }
        });

        btnNuevo.setOnAction(e -> limpiarFormulario());

        btnGuardar.setOnAction(e -> guardarCliente());

        btnActualizar.setOnAction(e -> actualizarCliente());

        btnBorrar.setOnAction(e -> borrarClienteSeleccionado());

        btnRecargar.setOnAction(e -> {
            txtBuscar.clear();
            recargarDatos();
        });

        btnBuscar.setOnAction(e -> buscarClientesEnBBDD());

        btnLimpiarBusqueda.setOnAction(e -> {
            txtBuscar.clear();
            recargarDatos();
        });
    }

    /* =========================================================
       LÓGICA DE NEGOCIO (usando ClienteDAO actual)
       ========================================================= */

    /**
     * Carga todos los clientes desde la BD usando ClienteDAO.findAll()
     */
    private void recargarDatos() {
        try {
            // 1) Cargar todos los clientes
            List<Cliente> clientes = clienteDAO.findAll();

            // 2) Cargar todos los detalles
            List<DetalleCliente> detalles = detalleClienteDAO.findAll();

            // 3) Rellenar la caché id -> detalle
            cacheDetalles.clear();
            for (DetalleCliente d : detalles) {
                cacheDetalles.put(d.getId(), d);
            }

            // 4) Refrescar la tabla  👈 AHORA SÍ
            datos.setAll(clientes);

        } catch (SQLException e) {
            mostrarError("Error al recargar datos", e);
        }
    }


    /**
     * Búsqueda de momento hecha EN MEMORIA.
     *
     * Se carga toda la lista (findAll) y se filtra con streams.
     * Más adelante se puede cambiar para que use ClienteDAO.search()
     * cuando lo implementéis.
     */
    private void buscarClientesEnMemoria() {
        String filtro = txtBuscar.getText().trim();
        if (filtro.isEmpty()) {
            recargarDatos();
            return;
        }

        try {
            List<Cliente> lista = clienteDAO.findAll();
            String f = filtro.toLowerCase();

            List<Cliente> filtrados = lista.stream()
                    .filter(c ->
                            String.valueOf(c.getId()).contains(f) ||
                                    c.getNombre().toLowerCase().contains(f) ||
                                    c.getEmail().toLowerCase().contains(f)
                    )
                    .collect(Collectors.toList());

            datos.setAll(filtrados);
        } catch (SQLException e) {
            mostrarError("Error al buscar clientes", e);
        }
    }


    private void buscarClientesEnBBDD() {
        String filtro = txtBuscar.getText().trim();

        if (filtro.isEmpty()) {
            recargarDatos();
            return;
        }

        try {
            // Llama a tu método search del DAO
            List<Cliente> lista = clienteDAO.search(filtro);
            datos.setAll(lista);
        } catch (SQLException e) {
            mostrarError("Error al buscar", e);
        }
    }

    private void limpiarFormulario() {
        txtId.clear();
        txtNombre.clear();
        txtEmail.clear();
        txtDireccion.clear();
        txtTelefono.clear();
        txtNotas.clear();
        txtId.setDisable(false);
        tabla.getSelectionModel().clearSelection();
    }

    /**
     * Actualizar cliente seleccionado Y sus detalles.
     */
    private void actualizarCliente() {
        // Validamos que haya un ID
        if (txtId.getText().isBlank()) {
            mostrarAlerta("Selección requerida", "Selecciona un cliente de la lista para actualizar.");
            return;
        }

        if (txtNombre.getText().isBlank() || txtEmail.getText().isBlank()) {
            mostrarAlerta("Campos obligatorios", "Debes rellenar nombre y email.");
            return;
        }

        try {
            int id = Integer.parseInt(txtId.getText().trim());

            // 1. Preparar objeto Cliente y actualizarlo
            Cliente c = new Cliente();
            c.setId(id);
            c.setNombre(txtNombre.getText().trim());
            c.setEmail(txtEmail.getText().trim());

            clienteDAO.update(c);

            // 2. Preparar objeto DetalleCliente (¡Esto es lo que faltaba!)
            DetalleCliente d = new DetalleCliente(
                    id,
                    txtDireccion.getText().trim(),
                    txtTelefono.getText().trim(),
                    txtNotas.getText().trim()
            );

            // 3. Actualizar o Insertar el detalle (por si antes no tenía)
            if (detalleClienteDAO.findById(id) != null) {
                detalleClienteDAO.update(d);
            } else {
                detalleClienteDAO.insert(d);
            }

            mostrarInfo("Éxito", "Cliente y detalles actualizados correctamente.");
            limpiarFormulario();

            // 4. Recargar para ver los cambios en la tabla
            recargarDatos();

        } catch (NumberFormatException e) {
            mostrarError("Error ID", new Exception("El ID no es válido."));
        } catch (SQLException e) {
            mostrarError("Error SQL", e);
        }
    }

    /**
     * Guardar cliente:
     *  - Si no existe en la BD → INSERT usando insert()
     */
    private void guardarCliente() {
        // 1. Validaciones básicas
        if (txtId.getText().isBlank() ||
                txtNombre.getText().isBlank() ||
                txtEmail.getText().isBlank()) {
            mostrarAlerta("Campos obligatorios", "Debes rellenar ID, nombre y email.");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(txtId.getText().trim());
        } catch (NumberFormatException ex) {
            mostrarAlerta("ID inválido", "El ID debe ser un número entero.");
            return;
        }

        // 2. Preparamos los objetos con los datos del formulario
        Cliente c = new Cliente(id, txtNombre.getText().trim(), txtEmail.getText().trim());

        DetalleCliente d = new DetalleCliente(
                id,
                txtDireccion.getText().trim(),
                txtTelefono.getText().trim(),
                txtNotas.getText().trim()
        );

        try {
            // 3. Comprobamos si existe para decidir INSERT o UPDATE
            Cliente existente = clienteDAO.findById(id);

            if (existente == null) {
                // 👉 NO existe: INSERTAMOS todo (Cliente + Detalle)
                clienteService.guardarClienteCompleto(c, d);
                mostrarInfo("Insertado", "Cliente y detalle creados correctamente.");

            } else {
                // 👉 SÍ existe: ACTUALIZAMOS (Lógica UPSERT)

                // A) Actualizamos datos básicos del cliente
                clienteDAO.update(c);

                // B) Gestionamos el detalle (puede que exista o puede que sea nuevo para un cliente viejo)
                if (detalleClienteDAO.findById(id) != null) {
                    detalleClienteDAO.update(d); // Si existe el detalle, lo actualizamos
                } else {
                    detalleClienteDAO.insert(d); // Si no tenía detalle, se lo creamos ahora
                }

                mostrarInfo("Actualizado", "Cliente modificado correctamente.");
            }

            recargarDatos();
            limpiarFormulario();

        } catch (SQLException e) {
            mostrarError("Error al guardar/actualizar", e);
        }
    }

    /**
     * Borrar cliente seleccionado.
     */
    private void borrarClienteSeleccionado() {
        Cliente sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarAlerta("Selección", "Selecciona un cliente para borrar.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Borrar Cliente");
        confirm.setHeaderText("¿Estás seguro?");
        confirm.setContentText("Vas a borrar a: " + sel.getNombre());

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                clienteDAO.delete(sel.getId());
                mostrarInfo("Éxito", "Cliente eliminado.");
                recargarDatos();
                limpiarFormulario();
            } catch (SQLException e) {
                mostrarError("Error al borrar", e);
            }
        }
    }

    /* =========================================================
       DIÁLOGOS AUXILIARES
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
        alert.setTitle("Información");
        alert.setHeaderText(titulo);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
