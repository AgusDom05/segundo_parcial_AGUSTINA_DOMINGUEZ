package segundoparcial;

import java.io.*;
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import modelo.Producto;

public class ViewController implements Initializable {

    @FXML
    private TableView<Producto> tablaProductos;
    @FXML
    private TableColumn<Producto, String> colNombre;
    @FXML
    private TableColumn<Producto, Double> colPrecio;
    @FXML
    private TableColumn<Producto, Integer> colStock;
    @FXML
    private TextField txtCantidad;
    @FXML
    private Button btnAgregar;
    @FXML
    private Label lblMensaje;
    @FXML
    private ListView<String> listaCarrito;
    @FXML
    private Button btnConfirmar;

    private ObservableList<Producto> listaProductos;
    private ArrayList<ItemCarrito> carrito;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        listaProductos = FXCollections.observableArrayList();
        carrito = new ArrayList<>();

        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));

        deserializarProductos();

        tablaProductos.setItems(listaProductos);
    }

    private void deserializarProductos() {
        try (FileInputStream fis = new FileInputStream("productos.dat");
             ObjectInputStream ois = new ObjectInputStream(fis)) {

            listaProductos.addAll((ArrayList<Producto>) ois.readObject());

        } catch (FileNotFoundException e) {
            mostrarMensaje("Error: No se encontró el archivo productos.dat");
        } catch (IOException e) {
            mostrarMensaje("Error al leer el archivo: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            mostrarMensaje("Error: Clase Producto no encontrada");
        }
    }

    @FXML
    private void agregarAlCarrito() {
        lblMensaje.setText("");

        Producto productoSeleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (productoSeleccionado == null) {
            mostrarMensaje("Debe seleccionar un producto");
            return;
        }

        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText());
        } catch (NumberFormatException e) {
            mostrarMensaje("Debe ingresar una cantidad válida");
            return;
        }

        if (cantidad <= 0) {
            mostrarMensaje("La cantidad debe ser mayor a 0");
            return;
        }

        if (cantidad > productoSeleccionado.getStock()) {
            mostrarMensaje("Stock insuficiente. Disponible: " + productoSeleccionado.getStock());
            return;
        }

        ItemCarrito item = new ItemCarrito(productoSeleccionado, cantidad);
        carrito.add(item);

        actualizarCarrito();

        txtCantidad.clear();
        
        mostrarMensaje("Producto agregado al carrito");
    }

    private void actualizarCarrito() {
        ObservableList<String> itemsCarrito = FXCollections.observableArrayList();
        
        for (ItemCarrito item : carrito) {
            itemsCarrito.add(item.getProducto().getNombre() + " - Cantidad: " + item.getCantidad());
        }
        
        listaCarrito.setItems(itemsCarrito);
    }

    @FXML
    private void confirmarCompra() {
        lblMensaje.setText("");

        if (carrito.isEmpty()) {
            mostrarMensaje("El carrito está vacío");
            return;
        }

        double total = 0;
        for (ItemCarrito item : carrito) {
            total += item.getProducto().getPrecio() * item.getCantidad();
        }

        generarTicket(total);

        actualizarStock();

        serializarProductos();

        carrito.clear();
        actualizarCarrito();

        tablaProductos.refresh();

        mostrarMensaje("Compra realizada con éxito. Total: $" + String.format("%.2f", total));
    }

    private void generarTicket(double total) {
        try (FileWriter fw = new FileWriter("ticket.txt");
             BufferedWriter bw = new BufferedWriter(fw)) {

            bw.write("========== TICKET DE COMPRA ==========");
            bw.newLine();
            bw.newLine();

            for (ItemCarrito item : carrito) {
                Producto p = item.getProducto();
                int cant = item.getCantidad();
                double subtotal = p.getPrecio() * cant;

                bw.write(p.getNombre() + " x" + cant + " - $" + String.format("%.2f", p.getPrecio()) + " c/u = $" + String.format("%.2f", subtotal));
                bw.newLine();
            }

            bw.newLine();
            bw.write("TOTAL: $" + String.format("%.2f", total));
            bw.newLine();
            bw.write("======================================");

        } catch (IOException e) {
            mostrarMensaje("Error al generar el ticket: " + e.getMessage());
        }
    }

    private void actualizarStock() {
        for (ItemCarrito item : carrito) {
            Producto producto = item.getProducto();
            int nuevoStock = producto.getStock() - item.getCantidad();
            producto.setStock(nuevoStock);
        }
    }

    private void serializarProductos() {
        try (FileOutputStream fos = new FileOutputStream("productos.dat");
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {

            ArrayList<Producto> listaParaSerializar = new ArrayList<>(listaProductos);
            oos.writeObject(listaParaSerializar);

        } catch (IOException e) {
            mostrarMensaje("Error al guardar los productos: " + e.getMessage());
        }
    }

    private void mostrarMensaje(String mensaje) {
        lblMensaje.setText(mensaje);
    }
}
