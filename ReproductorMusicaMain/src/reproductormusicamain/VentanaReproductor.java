package reproductormusicamain;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;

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

        lista = new ArrayList<>();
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


        panelBotones.add(btnPlay);
        panelBotones.add(btnPause);
        panelBotones.add(btnStop);
        panelBotones.add(btnAdd);
        panelBotones.add(btnSelect);
        panelBotones.add(btnRemove);
        panelInferior.add(panelBotones, BorderLayout.CENTER);

        add(panelInferior, BorderLayout.SOUTH);
    }

}
