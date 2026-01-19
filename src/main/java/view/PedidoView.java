package view;

import dao.PedidoDAO;
import dao.DetallePedidoDAO;
import dao.ProductoDAO;
import model.Pedido;
import model.DetallePedido;
import model.Producto;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.time.LocalDate;

public class PedidoView {

    private final BorderPane root = new BorderPane();

    // DAOs
    private final PedidoDAO pedidoDAO = new PedidoDAO();
    private final DetallePedidoDAO detallePedidoDAO = new DetallePedidoDAO();
    private final ProductoDAO productoDAO = new ProductoDAO();

    // --- TABLA MAESTRA (PEDIDOS) ---
    private final TableView<Pedido> tablaPedidos = new TableView<>();
    private final ObservableList<Pedido> datosPedidos = FXCollections.observableArrayList();

    // --- TABLA DETALLE (LÍNEAS) ---
    private final TableView<DetallePedido> tablaDetalles = new TableView<>();
    private final ObservableList<DetallePedido> datosDetalles = FXCollections.observableArrayList();

    // --- LISTA DE PRODUCTOS (COMBO) ---
    private final ObservableList<Producto> listaProductos = FXCollections.observableArrayList();

    // CAMPOS FORMULARIO PEDIDO (CABECERA)
    private final TextField txtId = new TextField();
    private final TextField txtClienteId = new TextField();
    private final DatePicker dpFecha = new DatePicker();

    // BOTONES PEDIDO
    private final Button btnNuevoP      = new Button("Nuevo Pedido");
    private final Button btnGuardarP    = new Button("Guardar");
    private final Button btnActualizarP = new Button("Actualizar");
    private final Button btnBorrarP     = new Button("Borrar Pedido");

    // CAMPOS FORMULARIO DETALLE (LÍNEAS)
    private final ComboBox<Producto> cmbProducto = new ComboBox<>();
    private final TextField txtCant   = new TextField();
    private final TextField txtPrecio = new TextField();

    // BOTONES DETALLE
    private final Button btnAddLinea = new Button("Añadir");
    private final Button btnUpdLinea = new Button("Actualizar");
    private final Button btnDelLinea = new Button("Quitar");

    // BUSCADOR
    private final TextField txtBuscar = new TextField();
    private final Button btnBuscar = new Button("Buscar");
    private final Button btnLimpiar = new Button("Limpiar");

    public PedidoView() {
        configurarTablas();
        configurarLayout();
        configurarEventos();

        // Carga inicial
        recargarPedidos();
        cargarProductosEnCombo();

        // ESTADO INICIAL: Bloquear inputs individuales, no la caja entera
        limpiarFormularioPedido();
    }

    public Parent getRoot() {
        return root;
    }

    /* =========================================================
       1. DISEÑO
       ========================================================= */

    private void configurarTablas() {
        // --- TABLA PEDIDOS ---
        TableColumn<Pedido, Number> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(p -> new javafx.beans.property.SimpleIntegerProperty(p.getValue().getId()));

        TableColumn<Pedido, Number> colCli = new TableColumn<>("Cliente");
        colCli.setCellValueFactory(p -> new javafx.beans.property.SimpleIntegerProperty(p.getValue().getClienteId()));

        TableColumn<Pedido, String> colFec = new TableColumn<>("Fecha");
        colFec.setCellValueFactory(p -> new javafx.beans.property.SimpleStringProperty(p.getValue().getFecha().toString()));

        tablaPedidos.getColumns().addAll(colId, colCli, colFec);
        tablaPedidos.setItems(datosPedidos);
        tablaPedidos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // --- TABLA DETALLES ---
        TableColumn<DetallePedido, Number> colProd = new TableColumn<>("ID Prod");
        colProd.setCellValueFactory(d -> new javafx.beans.property.SimpleIntegerProperty(d.getValue().getProductoId()));

        TableColumn<DetallePedido, Number> colCant = new TableColumn<>("Cant.");
        colCant.setCellValueFactory(d -> new javafx.beans.property.SimpleIntegerProperty(d.getValue().getCantidad()));

        TableColumn<DetallePedido, Number> colPrecio = new TableColumn<>("Precio");
        colPrecio.setCellValueFactory(d -> new javafx.beans.property.SimpleDoubleProperty(d.getValue().getPrecioUnit()));

        TableColumn<DetallePedido, Number> colSub = new TableColumn<>("Subtotal");
        colSub.setCellValueFactory(d -> new javafx.beans.property.SimpleDoubleProperty(
                d.getValue().getCantidad() * d.getValue().getPrecioUnit()
        ));

        tablaDetalles.getColumns().addAll(colProd, colCant, colPrecio, colSub);
        tablaDetalles.setItems(datosDetalles);
        tablaDetalles.setPlaceholder(new Label("Selecciona un pedido arriba para gestionar líneas"));
        tablaDetalles.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void configurarLayout() {
        // --- ZONA ARRIBA (PEDIDO) ---
        GridPane formPedido = new GridPane();
        formPedido.setHgap(10); formPedido.setVgap(5); formPedido.setPadding(new Insets(10));

        txtId.setPromptText("Auto"); txtId.setMaxWidth(60);
        txtClienteId.setPromptText("ID Cliente");
        dpFecha.setValue(LocalDate.now());

        formPedido.add(new Label("ID Pedido:"), 0, 0); formPedido.add(txtId, 1, 0);
        formPedido.add(new Label("ID Cliente:"), 2, 0); formPedido.add(txtClienteId, 3, 0);
        formPedido.add(new Label("Fecha:"), 4, 0);    formPedido.add(dpFecha, 5, 0);

        HBox botonesPedido = new HBox(10, btnNuevoP, btnGuardarP, btnActualizarP, btnBorrarP);
        botonesPedido.setPadding(new Insets(0, 0, 10, 10));

        VBox zonaArriba = new VBox(new Label("1. GESTIÓN DE PEDIDOS"), tablaPedidos, formPedido, botonesPedido);
        VBox.setVgrow(tablaPedidos, Priority.ALWAYS);
        zonaArriba.setPadding(new Insets(10));

        // --- ZONA ABAJO (LÍNEAS) ---
        HBox formDetalle = new HBox(10);
        formDetalle.setPadding(new Insets(10));

        // Config Combo
        cmbProducto.setItems(listaProductos);
        cmbProducto.setPromptText("Producto...");
        cmbProducto.setPrefWidth(180);
        cmbProducto.setConverter(new StringConverter<Producto>() {
            @Override
            public String toString(Producto p) { return (p == null) ? null : p.getId() + " - " + p.getNombre(); }
            @Override
            public Producto fromString(String string) { return null; }
        });

        txtCant.setPromptText("Cant.");      txtCant.setPrefWidth(50);
        txtPrecio.setPromptText("Precio");   txtPrecio.setPrefWidth(70);

        formDetalle.getChildren().addAll(
                new Label("Prod:"), cmbProducto,
                new Label("Cant:"), txtCant,
                new Label("€:"), txtPrecio,
                btnAddLinea, btnUpdLinea, btnDelLinea
        );

        VBox zonaAbajo = new VBox(new Label("2. LÍNEAS DEL PEDIDO SELECCIONADO"), tablaDetalles, formDetalle);
        VBox.setVgrow(tablaDetalles, Priority.ALWAYS);
        zonaAbajo.setPadding(new Insets(10));

        SplitPane split = new SplitPane(zonaArriba, zonaAbajo);
        split.setOrientation(Orientation.VERTICAL);
        split.setDividerPositions(0.55);

        HBox buscador = new HBox(10, new Label("Buscar Pedido:"), txtBuscar, btnBuscar, btnLimpiar);
        buscador.setPadding(new Insets(10));

        root.setTop(buscador);
        root.setCenter(split);
    }

    /* =========================================================
       2. EVENTOS
       ========================================================= */

    private void configurarEventos() {
        // --- EVENTO: SELECCIONAR PEDIDO (ARRIBA) ---
        tablaPedidos.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            boolean hayPedido = (newSel != null);

            if (hayPedido) {
                // 1. Rellenar cabecera
                txtId.setText(String.valueOf(newSel.getId()));
                txtClienteId.setText(String.valueOf(newSel.getClienteId()));
                dpFecha.setValue(newSel.getFecha());
                txtId.setDisable(true);

                // 2. Cargar líneas de ese pedido
                cargarLineas(newSel.getId());

                // 3. Resetear zona de abajo para permitir añadir
                limpiarCamposLinea();

            } else {
                datosDetalles.clear();
                limpiarCamposLinea();
            }
        });

        // --- EVENTO: SELECCIONAR LÍNEA (ABAJO) ---
        tablaDetalles.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                // Modo EDICIÓN
                txtCant.setText(String.valueOf(newSel.getCantidad()));
                txtPrecio.setText(String.valueOf(newSel.getPrecioUnit()));

                seleccionarProductoEnCombo(newSel.getProductoId());
                cmbProducto.setDisable(true); // PK Bloqueada

                btnAddLinea.setDisable(true);
                btnUpdLinea.setDisable(false);
                btnDelLinea.setDisable(false);
            } else {
                // Modo AÑADIR (reset)
                limpiarCamposLinea();
            }
        });

        // --- AUTO-PRECIO ---
        cmbProducto.setOnAction(e -> {
            Producto p = cmbProducto.getValue();
            // Solo si estamos en modo añadir
            if (p != null && !btnAddLinea.isDisabled()) {
                txtPrecio.setText(String.valueOf(p.getPrecio()));
            }
        });

        // CRUD PEDIDO
        btnNuevoP.setOnAction(e -> limpiarFormularioPedido());
        btnGuardarP.setOnAction(e -> guardarPedido());
        btnActualizarP.setOnAction(e -> actualizarPedido());
        btnBorrarP.setOnAction(e -> borrarPedido());

        // CRUD LÍNEAS
        btnAddLinea.setOnAction(e -> agregarLinea());
        btnUpdLinea.setOnAction(e -> actualizarLinea());
        btnDelLinea.setOnAction(e -> borrarLinea());

        // BUSCADOR
        btnBuscar.setOnAction(e -> buscar());
        btnLimpiar.setOnAction(e -> { txtBuscar.clear(); recargarPedidos(); });
    }

    /* =========================================================
       3. LÓGICA DE DATOS
       ========================================================= */

    private void cargarProductosEnCombo() {
        try {
            listaProductos.setAll(productoDAO.findActivos());
        } catch (SQLException e) { mostrarError("Error al cargar productos", e); }
    }

    private void seleccionarProductoEnCombo(int idProd) {
        for (Producto p : listaProductos) {
            if (p.getId() == idProd) {
                cmbProducto.setValue(p);
                break;
            }
        }
    }

    private void recargarPedidos() {
        try {
            datosPedidos.setAll(pedidoDAO.findAll());
            datosDetalles.clear();
        } catch (SQLException e) { mostrarError("Error cargar", e); }
    }

    private void buscar() {
        try {
            datosPedidos.setAll(pedidoDAO.search(txtBuscar.getText().trim()));
        } catch (SQLException e) { mostrarError("Error buscar", e); }
    }

    private void cargarLineas(int pedidoId) {
        try {
            datosDetalles.setAll(detallePedidoDAO.findByPedidoId(pedidoId));
        } catch (SQLException e) { mostrarError("Error líneas", e); }
    }

    /* =========================================================
       4. CRUD
       ========================================================= */

    // --- PEDIDO ---
    private void limpiarFormularioPedido() {
        txtId.clear(); txtClienteId.clear(); dpFecha.setValue(LocalDate.now());
        txtId.setDisable(false);
        tablaPedidos.getSelectionModel().clearSelection();
        datosDetalles.clear();

        // Esto bloqueará la parte de abajo porque no hay pedido seleccionado
        limpiarCamposLinea();
    }

    private void guardarPedido() {
        try {
            int id = txtId.getText().isBlank() ? 0 : Integer.parseInt(txtId.getText());
            Pedido p = new Pedido(id, Integer.parseInt(txtClienteId.getText()), dpFecha.getValue());
            pedidoDAO.insert(p);
            recargarPedidos();
            limpiarFormularioPedido();
        } catch (Exception e) { mostrarError("Guardar", e); }
    }

    private void actualizarPedido() {
        if (txtId.getText().isBlank()) return;
        try {
            Pedido p = new Pedido(Integer.parseInt(txtId.getText()), Integer.parseInt(txtClienteId.getText()), dpFecha.getValue());
            pedidoDAO.update(p);
            recargarPedidos();
        } catch (Exception e) { mostrarError("Actualizar", e); }
    }

    private void borrarPedido() {
        Pedido sel = tablaPedidos.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "¿Borrar pedido " + sel.getId() + "?");
        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                detallePedidoDAO.deleteByPedidoId(sel.getId());
                pedidoDAO.deleteById(sel.getId());
                recargarPedidos();
                limpiarFormularioPedido();
            } catch (Exception e) { mostrarError("Borrar", e); }
        }
    }

    // --- LÍNEAS (MÉTODO CLAVE DE BLOQUEO/DESBLOQUEO) ---

    private void limpiarCamposLinea() {
        // 1. Limpiar campos
        txtCant.clear();
        txtPrecio.clear();
        cmbProducto.getSelectionModel().clearSelection();

        // 2. Comprobar si hay pedido seleccionado arriba
        boolean hayPedido = !tablaPedidos.getSelectionModel().isEmpty();

        // 3. Activar/Desactivar componentes INDIVIDUALMENTE
        cmbProducto.setDisable(!hayPedido);
        txtCant.setDisable(!hayPedido);
        txtPrecio.setDisable(!hayPedido);

        // 4. Botones
        btnAddLinea.setDisable(!hayPedido); // Se activa si hay pedido
        btnUpdLinea.setDisable(true);
        btnDelLinea.setDisable(true);

        // 5. Limpiar selección tabla detalles
        tablaDetalles.getSelectionModel().clearSelection();
    }

    private void agregarLinea() {
        Pedido pedidoSel = tablaPedidos.getSelectionModel().getSelectedItem();
        Producto prodSel = cmbProducto.getValue();
        if (pedidoSel == null || prodSel == null) return;

        try {
            int cant = Integer.parseInt(txtCant.getText());
            double precio = Double.parseDouble(txtPrecio.getText());

            DetallePedido dp = new DetallePedido(pedidoSel.getId(), prodSel.getId(), cant, precio);
            detallePedidoDAO.insert(dp);

            cargarLineas(pedidoSel.getId());
            // No llamamos a limpiarCamposLinea() entero para no perder el foco brusco,
            // pero reseteamos para meter el siguiente producto
            txtCant.clear();
            txtPrecio.clear();
            cmbProducto.requestFocus();

        } catch (Exception e) { mostrarError("Error añadir línea", e); }
    }

    private void actualizarLinea() {
        DetallePedido sel = tablaDetalles.getSelectionModel().getSelectedItem();
        if (sel == null) return;

        try {
            int cant = Integer.parseInt(txtCant.getText());
            double precio = Double.parseDouble(txtPrecio.getText());

            sel.setCantidad(cant);
            sel.setPrecioUnit(precio);
            detallePedidoDAO.update(sel);

            cargarLineas(sel.getPedidoId());
            limpiarCamposLinea();

        } catch (Exception e) { mostrarError("Error actualizar línea", e); }
    }

    private void borrarLinea() {
        DetallePedido sel = tablaDetalles.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        try {
            detallePedidoDAO.delete(sel.getPedidoId(), sel.getProductoId());
            cargarLineas(sel.getPedidoId());
            limpiarCamposLinea();
        } catch (SQLException e) { mostrarError("Error borrar línea", e); }
    }

    private void mostrarError(String t, Exception e) {
        new Alert(Alert.AlertType.ERROR, t + ": " + e.getMessage()).showAndWait();
    }
}