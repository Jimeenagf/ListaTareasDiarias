
package ListaTareas;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class Metodos extends JFrame {

    private static final Path ARCHIVO =
            Paths.get("tareas.txt");

    private final JPanel panelTareas = new JPanel();
    private final JTextField campoTarea = new JTextField(16);
    private final JTextField campoFecha = new JTextField(10);
    private final JLabel etiquetaProgreso = new JLabel();

    private final JComboBox<String> selectorPrioridad =
            new JComboBox<>(new String[]{"Alta", "Media", "Baja"});

    private final List<Tarea> tareas = new ArrayList<>();

    private LocalDate fechaActual = LocalDate.now();

    // Clase interna para representar cada tarea
    private static class Tarea {

        String nombre;
        boolean completada;
        String prioridad;
        LocalDate fechaLimite;

        Tarea(String nombre, boolean completada,
              String prioridad, LocalDate fechaLimite) {

            this.nombre = nombre;
            this.completada = completada;
            this.prioridad = prioridad;
            this.fechaLimite = fechaLimite;
        }
    }

    // Constructor: crea la ventana
    public Metodos() {

        setTitle("COSAS QUE HACER EN EL DÍA");
        setSize(750, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cargarTareas();

        JPanel principal = new JPanel(new BorderLayout(15, 15));

        principal.setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25));

        principal.setBackground(new Color(245, 247, 250));

        // Título
        JLabel titulo = new JLabel(
                "COSAS QUE HACER EN EL DÍA",
                SwingConstants.CENTER);

        titulo.setFont(new Font("Arial", Font.BOLD, 25));
        titulo.setForeground(new Color(40, 55, 80));

        JLabel fecha = new JLabel(
                "Fecha: " + fechaActual,
                SwingConstants.CENTER);

        JPanel cabecera = new JPanel(new GridLayout(2, 1, 5, 5));

        cabecera.setOpaque(false);
        cabecera.add(titulo);
        cabecera.add(fecha);

        principal.add(cabecera, BorderLayout.NORTH);

        // Panel donde aparecen las tareas
        panelTareas.setLayout(
                new BoxLayout(panelTareas, BoxLayout.Y_AXIS));

        panelTareas.setBackground(Color.WHITE);

        JScrollPane desplazamiento = new JScrollPane(panelTareas);

        principal.add(desplazamiento, BorderLayout.CENTER);

        // Zona para añadir tareas
        JButton botonAnadir = new JButton("Añadir tarea");

        JButton botonEliminar =
                new JButton("Eliminar tareas terminadas");

        JButton botonEditar = new JButton("Editar tarea");

        campoFecha.setToolTipText("Formato: AAAA-MM-DD");

        JPanel entrada = new JPanel(new FlowLayout());

        entrada.setOpaque(false);
        entrada.add(campoTarea);
        entrada.add(selectorPrioridad);
        entrada.add(new JLabel("Fecha límite:"));
        entrada.add(campoFecha);
        entrada.add(botonAnadir);

        JPanel inferior = new JPanel(new BorderLayout(5, 5));

        inferior.setOpaque(false);

        inferior.add(entrada, BorderLayout.NORTH);
        inferior.add(etiquetaProgreso, BorderLayout.CENTER);

        // Panel para los botones inferiores
        JPanel panelBotones = new JPanel(new FlowLayout());

        panelBotones.setOpaque(false);

        panelBotones.add(botonEditar);
        panelBotones.add(botonEliminar);

        inferior.add(panelBotones, BorderLayout.SOUTH);

        principal.add(inferior, BorderLayout.SOUTH);

        setContentPane(principal);

        // Eventos de los botones
        botonAnadir.addActionListener(e -> anadirTarea());

        campoTarea.addActionListener(e -> anadirTarea());

        botonEliminar.addActionListener(e -> {
            tareas.removeIf(t -> t.completada);
            guardarTareas();
            actualizarInterfaz();
        });

        botonEditar.addActionListener(e -> editarTarea());

        actualizarInterfaz();
    }

    // Añadir una tarea
    private void anadirTarea() {

        String nombre = campoTarea.getText().trim();

        if (nombre.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Escribe una tarea antes de añadirla.");

            return;
        }

        // Leer y validar la fecha límite
        String textoFecha = campoFecha.getText().trim();
        LocalDate fechaLimite = null;

        if (!textoFecha.isEmpty()) {

            try {

                fechaLimite = LocalDate.parse(textoFecha);

            } catch (Exception e) {

                JOptionPane.showMessageDialog(
                        this,
                        "La fecha no es válida. Utiliza el formato AAAA-MM-DD.");

                return;
            }
        }

        String prioridad =
                (String) selectorPrioridad.getSelectedItem();

        tareas.add(new Tarea(
                nombre, false, prioridad, fechaLimite));

        campoTarea.setText("");
        campoFecha.setText("");
        selectorPrioridad.setSelectedItem("Media");

        guardarTareas();

        actualizarInterfaz();
    }

    // Editar una tarea existente
    private void editarTarea() {

        if (tareas.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "No hay tareas para editar.");

            return;
        }

        String[] opciones = new String[tareas.size()];

        for (int i = 0; i < tareas.size(); i++) {

            Tarea tarea = tareas.get(i);

            opciones[i] = (i + 1) + ". [" +
                    tarea.prioridad + "] " + tarea.nombre;
        }

        JComboBox<String> selector = new JComboBox<>(opciones);

        int resultado = JOptionPane.showConfirmDialog(
                this,
                selector,
                "Seleccionar tarea para editar",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (resultado != JOptionPane.OK_OPTION) {
            return;
        }

        int indice = selector.getSelectedIndex();

        Tarea tareaSeleccionada = tareas.get(indice);

        String nuevoNombre = JOptionPane.showInputDialog(
                this,
                "Introduce el nuevo nombre de la tarea:",
                tareaSeleccionada.nombre);

        if (nuevoNombre == null) {
            return;
        }

        nuevoNombre = nuevoNombre.trim();

        if (nuevoNombre.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "El nombre de la tarea no puede estar vacío.");

            return;
        }

        tareaSeleccionada.nombre = nuevoNombre;

        guardarTareas();

        actualizarInterfaz();
    }

    // Mostrar las tareas en pantalla
    private void actualizarInterfaz() {

        panelTareas.removeAll();

        for (Tarea tarea : tareas) {

            String texto = "[" + tarea.prioridad + "] "
                    + tarea.nombre;

            if (tarea.fechaLimite != null) {
                texto += " | Fecha límite: " + tarea.fechaLimite;
            }

            JCheckBox casilla = new JCheckBox(texto);

            casilla.setSelected(tarea.completada);

            casilla.setFont(
                    new Font("Arial", Font.PLAIN, 16));

            casilla.setAlignmentX(Component.LEFT_ALIGNMENT);

            casilla.setBackground(Color.WHITE);

            casilla.setBorder(
                    BorderFactory.createEmptyBorder(
                            10, 12, 10, 12));

            casilla.addActionListener(e -> {

                tarea.completada = casilla.isSelected();

                guardarTareas();

                actualizarInterfaz();
            });

            panelTareas.add(casilla);
        }

        // Calcular el progreso
        int completadas = 0;

        for (Tarea tarea : tareas) {

            if (tarea.completada) {
                completadas++;
            }
        }

        etiquetaProgreso.setText(
                "Progreso: " + completadas + " de "
                + tareas.size() + " tareas completadas");

        panelTareas.revalidate();

        panelTareas.repaint();
    }

    // Cargar las tareas guardadas
    private void cargarTareas() {

        if (!Files.exists(ARCHIVO)) {
            return;
        }

        try {

            List<String> lineas = Files.readAllLines(
                    ARCHIVO,
                    StandardCharsets.UTF_8);

            if (lineas.isEmpty()) {
                return;
            }

            fechaActual = LocalDate.parse(
                    lineas.get(0).substring("FECHA=".length()));

            for (int i = 1; i < lineas.size(); i++) {

                String[] partes =
                        lineas.get(i).split("\\t", 4);

                if (partes.length < 2) {
                    continue;
                }

                boolean completada =
                        Boolean.parseBoolean(partes[0]);

                String prioridad = "Media";
                LocalDate fechaLimite = null;
                String nombreCodificado;

                if (partes.length == 2) {

                    // Formato antiguo: sin prioridad ni fecha
                    nombreCodificado = partes[1];

                } else if (partes.length == 3) {

                    // Formato anterior: con prioridad
                    prioridad = partes[1];
                    nombreCodificado = partes[2];

                } else {

                    // Formato nuevo: prioridad y fecha
                    prioridad = partes[1];

                    if (!partes[2].isEmpty()) {
                        fechaLimite = LocalDate.parse(partes[2]);
                    }

                    nombreCodificado = partes[3];
                }

                String nombre = new String(
                        Base64.getDecoder().decode(nombreCodificado),
                        StandardCharsets.UTF_8);

                tareas.add(new Tarea(
                        nombre, completada, prioridad, fechaLimite));
            }

            LocalDate hoy = LocalDate.now();

            if (fechaActual.isBefore(hoy)) {

                // Mantener únicamente las tareas pendientes
                tareas.removeIf(t -> t.completada);

                fechaActual = hoy;

                guardarTareas();
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error al cargar las tareas: "
                    + e.getMessage());
        }
    }

    // Guardar las tareas en el archivo
    private void guardarTareas() {

        List<String> lineas = new ArrayList<>();

        lineas.add("FECHA=" + fechaActual);

        for (Tarea tarea : tareas) {

            String nombreCodificado =
                    Base64.getEncoder().encodeToString(
                            tarea.nombre.getBytes(
                                    StandardCharsets.UTF_8));

            String fechaTexto = "";

            if (tarea.fechaLimite != null) {
                fechaTexto = tarea.fechaLimite.toString();
            }

            lineas.add(
                    tarea.completada + "\t"
                    + tarea.prioridad + "\t"
                    + fechaTexto + "\t"
                    + nombreCodificado);
        }

        try {

            Files.write(
                    ARCHIVO,
                    lineas,
                    StandardCharsets.UTF_8);

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error al guardar las tareas: "
                    + e.getMessage());
        }
    }
}
