package gm.tienda_libros.vista;

import gm.tienda_libros.modelo.Libro;
import gm.tienda_libros.servicio.LibroServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

@Component
public class LibroForm extends JFrame {

    private final LibroServicio libroServicio;
    private JPanel panel;
    private JTable tablaLibros;
    private JLabel Libro;
    private JTextField libroTexto;
    private JLabel Autor;
    private JTextField autorTexto;
    private JLabel Precio;
    private JTextField precioTexto;
    private JLabel Existencias;
    private JTextField existenciasTexto;
    private JButton agregarButton;
    private JButton modificar;
    private JButton eliminarButton;
    private DefaultTableModel tablaModeloLibros;
    private JTextField idTexto;

    @Autowired
    public LibroForm(LibroServicio libroServicio) {
        this.libroServicio = libroServicio;
        iniciarForma();
        agregarButton.addActionListener(e -> agrefarLibro());
        tablaLibros.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                cargarLibroSeleccionado();
            }
        });
        modificar.addActionListener(e -> modificarLibro());


        eliminarButton.addActionListener(e -> eliminarLibro());

    }

    private void iniciarForma() {
        setContentPane(panel);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);

        // Centramos la ventana correctamente
        Toolkit toolkit = Toolkit.getDefaultToolkit();
        Dimension screenSize = toolkit.getScreenSize();
        int x = (screenSize.width - getWidth()) / 2;
        int y = (screenSize.height - getHeight()) / 2;
        setLocation(x, y);

        setVisible(true);
    }

    private void agrefarLibro(){
        if(libroTexto.getText().equals("")){
            mostrarMensaje("Proporciona el nombre del libro");
        }
        var nombreLibro = libroTexto.getText();
        var autor = autorTexto.getText();
        var precio = Double.parseDouble(precioTexto.getText());
        var existencias = Integer.parseInt(existenciasTexto.getText());

        var libro = new Libro();
        libro.setNombreLibro(nombreLibro);
        libro.setAutor(autor);
        libro.setPrecio(precio);
        libro.setExistencia(existencias);
        this.libroServicio.guardarLibro(libro);
        mostrarMensaje("Se agrego el libro : " + nombreLibro);
        limpiarFormulario();
        listarLibros();

    }

    private void cargarLibroSeleccionado(){
        var renglon = tablaLibros.getSelectedRow();
        if (renglon !=-1){
            String idLibro = tablaLibros.getModel().getValueAt(renglon,0).toString();
            idTexto.setText(idLibro);
            String nombreLibro = tablaLibros.getModel().getValueAt(renglon,1).toString();
            libroTexto.setText(nombreLibro);
            String autor = tablaLibros.getModel().getValueAt(renglon,2).toString();
            autorTexto.setText(autor);
            String precio = tablaLibros.getModel().getValueAt(renglon,3).toString();
            precioTexto.setText(precio);
            String existencias =tablaLibros.getModel().getValueAt(renglon,4).toString();
            existenciasTexto.setText(existencias);

        }
    }

    private  void modificarLibro(){
        if(this.idTexto.getText().equals("")){
            mostrarMensaje("Debe selecionar un registro");
        }
        else{
            if (libroTexto.getText().equals("")){
                mostrarMensaje("proporcionar el nombre del libro");
                libroTexto.requestFocusInWindow();
                return;
            }
            int idLibro = Integer.parseInt(idTexto.getText());
            var nombreLibro= libroTexto.getText();
            var autor = autorTexto.getText();
            var precio = Double.parseDouble(precioTexto.getText());
            var existencias = Integer.parseInt(existenciasTexto.getText());

            var libro = new Libro(idLibro,nombreLibro,autor,precio,existencias);
            libroServicio.guardarLibro(libro);
            mostrarMensaje("se modifico el libro ...");
            limpiarFormulario();
            listarLibros();
        }
    }

    private void eliminarLibro(){
        var renglon  = tablaLibros.getSelectedRow();
        if(renglon != -1){
            String idLibro = tablaLibros.getModel().getValueAt(renglon,0).toString();
            var libro = new Libro();
            libro.setIdLibro(Integer.parseInt(idLibro));
            libroServicio.eliminarLibro(libro);
            mostrarMensaje("libro " + idLibro + " eliminado.");
            limpiarFormulario();
            listarLibros();
        }
        else {
            mostrarMensaje("No se ha selecionado ningun libro a eliminar.");
        }
    }

    private void limpiarFormulario(){
        libroTexto.setText("");
        autorTexto.setText("");
        precioTexto.setText("");
        existenciasTexto.setText("");
    }
    private void mostrarMensaje(String mensaje){
        JOptionPane.showMessageDialog(this, mensaje);
        libroTexto.requestFocusInWindow();
        return;
    }


    private void createUIComponents() {
        // TODO: place custom component creation code here
        idTexto = new JTextField("");
        idTexto.setVisible(false);

        this.tablaModeloLibros = new DefaultTableModel(0,5){
            @Override
            public boolean isCellEditable(int row, int column){
                return false;
            }

        };


        String[] cabeceros = {
                  "Id", "Libro ", "Autor" ,"Precio", "Existencias"};
        tablaModeloLibros.setColumnIdentifiers(cabeceros);
        this.tablaLibros = new JTable(tablaModeloLibros);
        tablaLibros.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listarLibros();
    }
    private  void listarLibros(){
        tablaModeloLibros.setRowCount(0);
        var libros = libroServicio.listarLibros();
        libros.forEach((libro)->{
            Object[] renglonLibro = {
                   libro.getIdLibro(),
                   libro.getNombreLibro(),
                   libro.getAutor(),
                   libro.getPrecio(),
                   libro.getExistencia()
            };
            this.tablaModeloLibros.addRow(renglonLibro);
        });
    }
}
