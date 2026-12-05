package reproductormusicamain;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;

public class VentanaReproductor extends JFrame {

    
    private ArrayList<Cancion> lista;
    private GestorPlaylist gestor;
    private Reproductor reproductor;
    private int indiceSonando;      
    private boolean reproduciendo;  

   
    private DefaultListModel<Cancion> modelo;
    private JList<Cancion> listaVisual;
    private JLabel lblImagen;
    private JLabel lblNombre;
    private JLabel lblArtista;
    private JLabel lblGenero;
    private JLabel lblDuracion;

    public VentanaReproductor() {
        gestor = new GestorPlaylist();
        reproductor = new Reproductor();
        indiceSonando = -1;
        reproduciendo = false;

        setTitle("Reproductor de Musica");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        crearLista();
        crearPanelInfo();
        crearPanelInferior();

        cargarPlaylist();
    }

    // VentanaInterfaz

    private void crearLista() {
        modelo = new DefaultListModel<>();
        listaVisual = new JList<>(modelo);
        listaVisual.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaVisual.setFont(new Font("Arial", Font.PLAIN, 15));


        JScrollPane scroll = new JScrollPane(listaVisual);
        scroll.setBorder(BorderFactory.createTitledBorder("Lista de reproduccion"));
        add(scroll, BorderLayout.CENTER);
    }

    private void crearPanelInfo() {
        JPanel panelInfo = new JPanel(new BorderLayout(5, 5));
        panelInfo.setBorder(BorderFactory.createTitledBorder("Cancion seleccionada"));
        panelInfo.setPreferredSize(new Dimension(300, 0));

        lblImagen = new JLabel("Sin imagen", SwingConstants.CENTER);
        lblImagen.setPreferredSize(new Dimension(250, 250));
        lblImagen.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        panelInfo.add(lblImagen, BorderLayout.CENTER);

        JPanel panelDatos = new JPanel(new GridLayout(4, 1));
        lblNombre = new JLabel("Nombre: ");
        lblArtista = new JLabel("Artista: ");
        lblGenero = new JLabel("Genero: ");
        lblDuracion = new JLabel("Duracion: ");
        panelDatos.add(lblNombre);
        panelDatos.add(lblArtista);
        panelDatos.add(lblGenero);
        panelDatos.add(lblDuracion);
        panelInfo.add(panelDatos, BorderLayout.SOUTH);

        add(panelInfo, BorderLayout.EAST);
    }

    private void crearPanelInferior() {
        JPanel panelInferior = new JPanel(new BorderLayout(5, 5));

        JPanel panelBotones = new JPanel(new FlowLayout());
        JButton btnPlay = new JButton("Play");
        JButton btnPause = new JButton("Pause");
        JButton btnStop = new JButton("Stop");
        JButton btnAdd = new JButton("Add");
        JButton btnSelect = new JButton("Select");
        JButton btnRemove = new JButton("Remove");

        btnAdd.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                accionAdd();
            }
        });

        panelBotones.add(btnPlay);
        panelBotones.add(btnPause);
        panelBotones.add(btnStop);
        panelBotones.add(btnAdd);
        panelBotones.add(btnSelect);
        panelBotones.add(btnRemove);
        panelInferior.add(panelBotones, BorderLayout.CENTER);

        add(panelInferior, BorderLayout.SOUTH);
    }

    private void cargarPlaylist() {
        try {
            lista = gestor.cargarM();
        } catch (IOException ex) {
            lista = new ArrayList<>();
            JOptionPane.showMessageDialog(this, "No se pudo leer playlist.dat: " + ex.getMessage());
        }
        for (int i = 0; i < lista.size(); i++) {
            modelo.addElement(lista.get(i));
        }
    }

    private void guardarPlaylist() {
        try {
            gestor.guardar(lista);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo guardar playlist.dat: " + ex.getMessage());
        }
    }

    private void accionAdd() {
       
        JFileChooser selectorAudio = new JFileChooser();
        selectorAudio.setDialogTitle("Seleccione una cancion (.wav)");
        selectorAudio.setFileFilter(new FileNameExtensionFilter("Audio WAV", "wav"));
        int resultadoAudio = selectorAudio.showOpenDialog(this);
        if (resultadoAudio == JFileChooser.CANCEL_OPTION || resultadoAudio == JFileChooser.ERROR_OPTION) {
            return;
        }
        File archivoAudio = selectorAudio.getSelectedFile();

       
        long duracion;
        try {
            duracion = reproductor.calcularDuracion(archivoAudio.getAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "El archivo no es un WAV valido.");
            return;
        }

        
        String nombreArchivo = archivoAudio.getName().replace(".wav", "");
        JTextField txtNombre = new JTextField(nombreArchivo);
        JTextField txtArtista = new JTextField();
        JComboBox<GeneroCancion> cbGenero = new JComboBox<>(GeneroCancion.values());

        JPanel formulario = new JPanel(new GridLayout(3, 2, 5, 5));
        formulario.add(new JLabel("Nombre:"));
        formulario.add(txtNombre);
        formulario.add(new JLabel("Artista:"));
        formulario.add(txtArtista);
        formulario.add(new JLabel("Genero:"));
        formulario.add(cbGenero);

        int opcion = JOptionPane.showConfirmDialog(this, formulario, "Datos de la cancion",
                JOptionPane.OK_CANCEL_OPTION);
        if (opcion == JOptionPane.CANCEL_OPTION || opcion == JOptionPane.CLOSED_OPTION) {
            return;
        }

        String nombre = txtNombre.getText().trim();
        String artista = txtArtista.getText().trim();
        if (nombre.isEmpty() || artista.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre y el artista son obligatorios.");
            return;
        }
        GeneroCancion genero = (GeneroCancion) cbGenero.getSelectedItem();

       // Imagen
        JFileChooser selectorImagen = new JFileChooser();
        selectorImagen.setDialogTitle("Seleccione la imagen del album");
        selectorImagen.setFileFilter(new FileNameExtensionFilter("Imagenes", "jpg", "jpeg", "png"));
        int resultadoImagen = selectorImagen.showOpenDialog(this);
        if (resultadoImagen == JFileChooser.CANCEL_OPTION || resultadoImagen == JFileChooser.ERROR_OPTION) {
            JOptionPane.showMessageDialog(this, "Debe elegir una imagen para la cancion.");
            return;
        }
        String rutaImagen = selectorImagen.getSelectedFile().getAbsolutePath();

        
        Cancion nueva = new Cancion(nombre, artista, duracion, genero,
                archivoAudio.getAbsolutePath(), rutaImagen);
        lista.add(nueva);
        modelo.addElement(nueva);
        guardarPlaylist();
    }

}
