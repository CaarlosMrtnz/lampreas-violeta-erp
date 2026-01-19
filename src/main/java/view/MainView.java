package view;

import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

public class MainView {

    private final BorderPane root = new BorderPane();
    private final TabPane tabPane = new TabPane();

    public MainView() {
        // Configuramos el TabPane para que no se puedan cerrar las pestañas
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        crearPestanas();

        root.setCenter(tabPane);
    }

    public Parent getRoot() {
        return root;
    }

    private void crearPestanas() {
        // --- PESTAÑA 1: CLIENTES + DETALLE ---
        ClientesView vistaClientes = new ClientesView();
        Tab tabClientes = new Tab("Clientes", vistaClientes.getRoot());

        // --- PESTAÑA 2: COMERCIAL ---
        ComercialView vistaComercial = new ComercialView();
        Tab tabComercial = new Tab("Comerciales", vistaComercial.getRoot());

        // --- PESTAÑA 3: REPARTIDOR ---
        RepartidorView vistaRepartidor = new RepartidorView();
        Tab tabRepartidor = new Tab("Repartidores", vistaRepartidor.getRoot());

        // --- PESTAÑA 4: PEDIDO + DETALLE PEDIDO ---
        PedidoView vistaPedido = new PedidoView();
        Tab tabPedidos = new Tab("Pedidos", vistaPedido.getRoot());

        // --- PESTAÑA 5: PRODUCTO ---
        ProductoView vistaProducto = new ProductoView();
        Tab tabProductos = new Tab("Productos", vistaProducto.getRoot());

        // Añadimos todas al panel
        tabPane.getTabs().addAll(
                tabClientes,
                tabComercial,
                tabRepartidor,
                tabPedidos,
                tabProductos
        );
    }

    // Método auxiliar para crear pantallas vacías mientras programas las otras
    private Parent crearPlaceholder(String texto) {
        StackPane pane = new StackPane();
        pane.getChildren().add(new Label(texto));
        return pane;
    }
}
