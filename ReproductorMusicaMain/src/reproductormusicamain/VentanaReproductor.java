package reproductormusicamain;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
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
    private JProgressBar barraProgreso;
    private Timer timer;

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

        timer = new Timer(500, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                revisarReproduccion();
            }
        });
        timer.start();
    }

    // VentanaInterfaz

    private void crearLista() {
        modelo = new DefaultListModel<>();
        listaVisual = new JList<>(modelo);
        listaVisual.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaVisual.setFont(new Font("Arial", Font.PLAIN, 15));

        listaVisual.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int indice = listaVisual.getSelectedIndex();
                    if (indice == -1) {
                        return;
                    }
                    seleccionarCancion(indice);
                    accionPlay();
                }
            }
        });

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

        barraProgreso = new JProgressBar();
        barraProgreso.setStringPainted(true);
        barraProgreso.setString("0:00 / 0:00");
        panelInferior.add(barraProgreso, BorderLayout.NORTH);

        JPanel panelBotones = new JPanel(new FlowLayout());
        JButton btnPlay = new JButton("Play");
        JButton btnPause = new JButton("Pause");
        JButton btnStop = new JButton("Stop");
        JButton btnAdd = new JButton("Add");
        JButton btnSelect = new JButton("Select");
        JButton btnRemove = new JButton("Remove");

        btnPlay.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                accionPlay();
            }
        });
        btnPause.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                accionPause();
            }
        });
        btnStop.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                accionStop();
            }
        });
        btnAdd.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                accionAdd();
            }
        });
        btnSelect.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                accionSelect();
            }
        });
        btnRemove.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                accionRemove();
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

    private void accionPlay() {
        if (indiceSonando == -1) {
            int indice = listaVisual.getSelectedIndex();
            if (indice == -1) {
                JOptionPane.showMessageDialog(this, "Seleccione una cancion de la lista.");
                return;
            }
            seleccionarCancion(indice);
            if (indiceSonando == -1) {
                return;
            }
        }
        reproductor.play();
        reproduciendo = true;
    }

    private void accionPause() {
        reproductor.pause();
        reproduciendo = false;
    }

    private void accionStop() {
        reproductor.stop();
        reproduciendo = false;
        actualizarBarra();
    }

    private void accionSelect() {
        int indice = listaVisual.getSelectedIndex();
        if (indice == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una cancion de la lista.");
            return;
        }
        seleccionarCancion(indice);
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

    private void accionRemove() {
        int indice = listaVisual.getSelectedIndex();
        if (indice == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione la cancion que desea eliminar.");
            return;
        }

        if (indice == indiceSonando) {
            reproductor.cerrar();
            reproduciendo = false;
            indiceSonando = -1;
            limpiarInfo();
        } else if (indice < indiceSonando) {
            indiceSonando = indiceSonando - 1;
        }

        lista.remove(indice);
        modelo.remove(indice);
        guardarPlaylist();
    }

    private void seleccionarCancion(int indice) {
        Cancion c = lista.get(indice);
        try {
            reproductor.cargarcancion(c.getRutaAudio());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "No se pudo cargar el audio. Revise que el archivo exista:\n"
                    + c.getRutaAudio());
            return;
        }
        indiceSonando = indice;
        reproduciendo = false;
        listaVisual.setSelectedIndex(indice);
        mostrarInfo(c);
        actualizarBarra();
    }

    private void mostrarInfo(Cancion c) {
        lblNombre.setText("Nombre: " + c.getNombre());
        lblArtista.setText("Artista: " + c.getArtista());
        lblGenero.setText("Genero: " + c.getGenero());
        lblDuracion.setText("Duracion: " + formatearTiempo(c.getDuracion()));

        File archivoImagen = new File(c.getRutaImagen());
        if (archivoImagen.exists()) {
            ImageIcon icono = new ImageIcon(c.getRutaImagen());
            Image imagen = icono.getImage().getScaledInstance(250, 250, Image.SCALE_SMOOTH);
            lblImagen.setIcon(new ImageIcon(imagen));
            lblImagen.setText("");
        } else {
            lblImagen.setIcon(null);
            lblImagen.setText("Sin imagen");
        }
    }

    private void limpiarInfo() {
        lblNombre.setText("Nombre: ");
        lblArtista.setText("Artista: ");
        lblGenero.setText("Genero: ");
        lblDuracion.setText("Duracion: ");
        lblImagen.setIcon(null);
        lblImagen.setText("Sin imagen");
        barraProgreso.setValue(0);
        barraProgreso.setString("0:00 / 0:00");
    }

    private void actualizarBarra() {
        if (indiceSonando == -1) {
            return;
        }
        long total = lista.get(indiceSonando).getDuracion();
        long actual = reproductor.getSegundoActual();
        barraProgreso.setMaximum((int) total);
        barraProgreso.setValue((int) actual);
        barraProgreso.setString(formatearTiempo(actual) + " / " + formatearTiempo(total));
    }

    private void revisarReproduccion() {
        if (reproduciendo == false) {
            return;
        }
        actualizarBarra();

        if (reproductor.estaSonando() == false) {
            reproduciendo = false;
            int siguiente = indiceSonando + 1;
            if (siguiente < lista.size()) {
                seleccionarCancion(siguiente);
                accionPlay();
            } else {
                reproductor.stop();
                actualizarBarra();
            }
        }
    }

    private String formatearTiempo(long segundos) {
        long minutos = segundos / 60;
        long resto = segundos % 60;
        if (resto < 10) {
            return minutos + ":0" + resto;
        }
        return minutos + ":" + resto;
    }
}
