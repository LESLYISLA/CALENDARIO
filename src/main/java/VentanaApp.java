import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;


public class VentanaApp extends JFrame {

    private static String arc;
    private static final String ARCHIVO_USUARIOS = "src/main/resources/archivo.txt";
    private static final String ARCHIVO_TAREAS = "src/main/resources/tareas.txt";
    private static final String ARCHIVO_EVENTOS = "src/main/resources/eventos.txt";
    private List<Tarea> listaTareas;
    private List<Evento> listaEventos;
    private JPanel mainPanel;
    private JList<Tarea> listaTareasJList;
    private JList<Evento> listaEventosJList;
    private List<Usuario> usuarios;
    private Usuario usuarioActual;
    private JLabel lblMes;
    private Calendar calendario;
    private JLabel mensajeCarga;
    private Timer notificacionTimer;


    public VentanaApp(List<Usuario> usuarios, Usuario usuarioActual) {
        this.usuarios = usuarios;
        this.usuarioActual = usuarioActual;
        listaTareas = new ArrayList<>();
        listaEventos = new ArrayList<>();
        mensajeCarga = new JLabel("Cargando datos...");
        add(mensajeCarga, BorderLayout.SOUTH);

        try {
            // Cargar desde BD
            listaTareas = TareaDAO.obtenerPorUsuario(usuarioActual.getId());
            listaEventos = EventoDAO.obtenerPorUsuario(usuarioActual.getId());
            mensajeCarga.setText("Datos cargados correctamente.");
        } catch (SQLException e) {
            e.printStackTrace();
            mensajeCarga.setText("Error al cargar datos desde la base de datos.");
            listaTareas = new ArrayList<>();
            listaEventos = new ArrayList<>();
        }

        setTitle("Calendario");
        setSize(600, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Cambiar el color de fondo de la ventana principal
        getContentPane().setBackground(new Color(240, 248, 255)); // AliceBlue

        // Barra de navegación
        JPanel navPanel = new JPanel();
        navPanel.setLayout(new GridLayout(1, 5));
        navPanel.setBackground(Color.GRAY); // SteelBlue

        JButton btnCalendario = new JButton("Calendario");
        JButton btnTareas = new JButton("Tareas");
        JButton btnEventos = new JButton("Eventos");
        JButton btnPerfil = new JButton("Perfil");
        JButton btnCerrarSesion = new JButton("Cerrar Sesión");

        // Establecer colores para los botones de la barra de navegación
        btnCalendario.setBackground(Color.GRAY);
        btnTareas.setBackground(Color.GRAY);
        btnEventos.setBackground(Color.GRAY);
        btnPerfil.setBackground(Color.GRAY);
        btnCerrarSesion.setBackground(Color.GRAY);


        navPanel.add(btnCalendario);
        navPanel.add(btnTareas);
        navPanel.add(btnEventos);
        navPanel.add(btnPerfil);
        navPanel.add(btnCerrarSesion);
        add(navPanel, BorderLayout.NORTH);

        // Panel principal que se actualizará
        mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBackground(new Color(255, 255, 255)); // White
        add(mainPanel, BorderLayout.CENTER);

        // Acciones de botones
        btnCalendario.addActionListener(e -> mostrarCalendario());
        btnTareas.addActionListener(e -> mostrarTareas());
        btnEventos.addActionListener(e -> mostrarEventos());
        btnPerfil.addActionListener(e -> mostrarPerfil());
        btnCerrarSesion.addActionListener(e -> cerrarSesion());

        // Mostrar calendario por defecto
        mostrarCalendario();
        setVisible(true);
    }



    private void mostrarCalendario() {
        mainPanel.removeAll();
        mainPanel.setLayout(new BorderLayout());

        lblMes = new JLabel("", SwingConstants.CENTER);
        calendario = Calendar.getInstance();
        actualizarCalendario();

        mainPanel.revalidate();
        mainPanel.repaint();
    }
    private String obtenerArchivoTareas() {
        return "src/main/resources/tareas_" + usuarioActual.getNombre() + ".txt";
    }

    private String obtenerArchivoEventos() {
        return "src/main/resources/eventos_" + usuarioActual.getNombre() + ".txt";
    }




    private void actualizarCalendario() {

        mainPanel.removeAll();
        mainPanel.setLayout(new BorderLayout());

        lblMes = new JLabel("", SwingConstants.CENTER);
        lblMes.setForeground(Color.WHITE); // Texto blanco para el mes

        JPanel mesPanel = new JPanel(new GridLayout(6, 7)); // 6 filas y 7 columnas
        mesPanel.setBackground(Color.DARK_GRAY); // Fondo gris oscuro

        // Días de la semana
        String[] dias = {"D", "L", "M", "M", "J", "V", "S"}; // Días de la semana en el orden correcto
        for (String dia : dias) {
            JLabel diaLabel = new JLabel(dia, SwingConstants.CENTER);
            diaLabel.setForeground(Color.WHITE); // Texto blanco
            mesPanel.add(diaLabel);
        }

        // Configurar el calendario con la fecha actual
        int year = calendario.get(Calendar.YEAR);
        int month = calendario.get(Calendar.MONTH);
        calendario.set(Calendar.DAY_OF_MONTH, 1);
        int primerDia = calendario.get(Calendar.DAY_OF_WEEK);  // El primer día del mes (1=Domingo, 2=Lunes, ...)
        int ultimoDia = calendario.getActualMaximum(Calendar.DAY_OF_MONTH);  // El último día del mes

        // Ajuste para que el primer día coincida con el inicio correcto de la semana
        int offset = primerDia - 1;  // Modificación aquí para ajustar el inicio de la semana

        // Añadir celdas vacías hasta el primer día del mes
        for (int i = 0; i < offset; i++) {
            mesPanel.add(new JLabel(""));
        }

        for (int i = 1; i <= ultimoDia; i++) {
            JButton btnDia = new JButton(String.valueOf(i));
            int dia = i;
            btnDia.addActionListener(e -> mostrarDetalles(dia));

            // Color de fondo y de texto por defecto
            btnDia.setBackground(Color.DARK_GRAY); // Fondo gris oscuro
            btnDia.setForeground(Color.WHITE);     // Texto blanco
            btnDia.setBorderPainted(false);

            Calendar cal = Calendar.getInstance();
            cal.set(year, month, dia);
            Date fecha = cal.getTime();

            // Variables para determinar estado del día
            boolean tieneEvento = false;
            boolean todasCompletadas = true;
            boolean tieneTarea = false;

            // Revisar todas las tareas del día
            for (Tarea tarea : listaTareas) {
                if (esMismaFecha(tarea.getFecha(), fecha)) {
                    tieneTarea = true;
                }
            }

            // Revisar eventos del día
            for (Evento evento : listaEventos) {
                if (esMismaFecha(evento.getFecha(), fecha)) {
                    tieneEvento = true;
                }
            }

            // Asignar color según prioridad visual
            if (tieneEvento) {
                btnDia.setForeground(Color.YELLOW);         // Eventos → amarillo
            } else if (tieneTarea) {
                btnDia.setForeground(todasCompletadas ? Color.GREEN : Color.RED); // Tareas completadas → verde, pendientes → rojo
            }

            mesPanel.add(btnDia);
        }

        lblMes.setText(calendario.getDisplayName(Calendar.MONTH, Calendar.LONG, getLocale()) + " " + calendario.get(Calendar.YEAR));
        lblMes.setOpaque(true);
        lblMes.setBackground(Color.DARK_GRAY); // Fondo gris oscuro
        lblMes.setForeground(Color.WHITE); // Texto blanco

        mainPanel.add(lblMes, BorderLayout.NORTH);
        mainPanel.add(mesPanel, BorderLayout.CENTER);

        // Botones de navegación del mes
        JButton btnAnterior = new JButton("<");
        JButton btnSiguiente = new JButton(">");

        btnAnterior.setBackground(Color.GRAY); // Fondo gris claro para la barra de navegación
        btnSiguiente.setBackground(Color.GRAY); // Fondo gris claro para la barra de navegación

        btnAnterior.setForeground(Color.WHITE); // Texto blanco
        btnSiguiente.setForeground(Color.WHITE); // Texto blanco

        btnAnterior.addActionListener(e -> {
            calendario.add(Calendar.MONTH, -1);
            actualizarCalendario();
        });
        btnSiguiente.addActionListener(e -> {
            calendario.add(Calendar.MONTH, 1);
            actualizarCalendario();
        });

        JPanel navMesPanel = new JPanel(new BorderLayout());
        navMesPanel.setBackground(Color.GRAY); // Fondo gris claro
        navMesPanel.add(btnAnterior, BorderLayout.WEST);
        navMesPanel.add(btnSiguiente, BorderLayout.EAST);
        mainPanel.add(navMesPanel, BorderLayout.SOUTH);

        mainPanel.revalidate();
        mainPanel.repaint();
    }



    private void mostrarDetalles(int dia) {
        mainPanel.removeAll();
        JTextArea detallesArea = new JTextArea(10, 30);
        detallesArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(detallesArea);

        calendario.set(Calendar.DAY_OF_MONTH, dia);
        detallesArea.append("Detalles del " + dia + "/" + (calendario.get(Calendar.MONTH) + 1) + "/" + calendario.get(Calendar.YEAR) + "\n");
        detallesArea.append("\nTareas:\n");
        for (Tarea tarea : listaTareas) {
            if (esMismaFecha(tarea.getFecha(), calendario.getTime())) {
                detallesArea.append("- " + tarea.getNombre() + ": " + tarea.getDescripcion() + "\n");
                detallesArea.append("  Hora inicio: " + (tarea.getHoraInicio() != null ? tarea.getHoraInicio() : "Sin especificar") + "\n");
                detallesArea.append("  Hora fin: " + (tarea.getHoraFin() != null ? tarea.getHoraFin() : "Sin especificar") + "\n");
            }
        }

        detallesArea.append("\nEventos:\n");
        for (Evento evento : listaEventos) {
            if (esMismaFecha(evento.getFecha(), calendario.getTime())) {
                detallesArea.append("- " + evento.getNombre() + ": " + evento.getDescripcion() + "\n");
                detallesArea.append("  Hora inicio: " + (evento.getHoraInicio() != null ? evento.getHoraInicio() : "Sin especificar") + "\n");
                detallesArea.append("  Hora fin: " + (evento.getHoraFin() != null ? evento.getHoraFin() : "Sin especificar") + "\n");
            }
        }

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.revalidate();
        mainPanel.repaint();
    }

    //compramos objetos Date para determinar si preseta la misma fecha
    private boolean esMismaFecha(Date fecha1, Date fecha2) {
        Calendar cal1 = Calendar.getInstance();
        cal1.setTime(fecha1);
        Calendar cal2 = Calendar.getInstance();
        cal2.setTime(fecha2);
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.MONTH) == cal2.get(Calendar.MONTH) &&
                cal1.get(Calendar.DAY_OF_MONTH) == cal2.get(Calendar.DAY_OF_MONTH);
    }

    private void mostrarTareas() {
        mainPanel.removeAll();
        mainPanel.setBackground(new Color(169, 169, 169)); // White
        // Panel para mostrar la lista de tareas
        JPanel panelTareas = new JPanel(new BorderLayout());


        // Lista de tareas (JList)
        listaTareasJList = new JList<>(new DefaultListModel<>());
        listaTareasJList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // Permitir selección única
        JScrollPane scrollPane = new JScrollPane(listaTareasJList);
        panelTareas.add(scrollPane, BorderLayout.CENTER);

        // Panel para botones de agregar, editar y eliminar
        JPanel panelBotones = new JPanel(new FlowLayout());
        panelBotones.setBackground(new Color(255, 250, 250)); // Snow

        // Botón de agregar tarea
        JButton btnAgregar = new JButton("Agregar Tarea");
        btnAgregar.setBackground(new Color(100, 149, 237)); // CornflowerBlue
        btnAgregar.setForeground(Color.WHITE);
        btnAgregar.addActionListener(e -> agregarTarea());
        panelBotones.add(btnAgregar);
        btnAgregar.setBackground(Color.GRAY);



        // Botón de editar tarea
        JButton btnEditar = new JButton("Editar Tarea");
        btnEditar.setBackground(new Color(100, 149, 237));
        btnEditar.setForeground(Color.WHITE);
        btnEditar.addActionListener(e -> editarTarea());
        panelBotones.add(btnEditar);
        btnEditar.setBackground(Color.GRAY);

        // Botón de eliminar tarea
        JButton btnEliminar = new JButton("Eliminar Tarea");
        btnEliminar.setBackground(new Color(100, 149, 237));
        btnEliminar.setForeground(Color.WHITE);
        btnEliminar.addActionListener(e -> eliminarTarea());
        panelBotones.add(btnEliminar);
        btnEliminar.setBackground(Color.GRAY);

        panelTareas.add(panelBotones, BorderLayout.SOUTH);

        JButton btnMarcar = new JButton("Marcar completada/pendiente");

        panelBotones.add(btnMarcar);



        DefaultListModel<Tarea> model = (DefaultListModel<Tarea>) listaTareasJList.getModel();
        model.clear();
        for (Tarea tarea : listaTareas) {
            model.addElement(tarea);
        }

        mainPanel.add(panelTareas);
        mainPanel.revalidate();
        mainPanel.repaint();
    }


    private void agregarTarea() {
        JTextField nombreField = new JTextField();
        JTextField descripcionField = new JTextField();
        JTextField fechaField = new JTextField();
        JTextField horaInicioField = new JTextField();
        JTextField horaFinField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(6, 2));
        panel.add(new JLabel("Nombre:"));
        panel.add(nombreField);
        panel.add(new JLabel("Descripción:"));
        panel.add(descripcionField);
        panel.add(new JLabel("Fecha (dd/MM/yyyy):"));
        panel.add(fechaField);
        panel.add(new JLabel("Hora inicio (HH:mm):"));
        panel.add(horaInicioField);
        panel.add(new JLabel("Hora fin (HH:mm):"));
        panel.add(horaFinField);

        JComboBox<Tarea.Prioridad> prioridadCombo = new JComboBox<>(Tarea.Prioridad.values());

        int result = JOptionPane.showConfirmDialog(
                this,
                new Object[]{panel, prioridadCombo},
                "Agregar Tarea",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result == JOptionPane.OK_OPTION) {
            try {
                String nombre = nombreField.getText();
                String descripcion = descripcionField.getText();
                Date fecha = new SimpleDateFormat("dd/MM/yyyy").parse(fechaField.getText());
                Tarea.Prioridad prioridad = (Tarea.Prioridad) prioridadCombo.getSelectedItem();
                String horaInicio = horaInicioField.getText();
                String horaFin = horaFinField.getText();

                Tarea nuevaTarea = new Tarea(nombre, descripcion, fecha, prioridad, horaInicio, horaFin);


                TareaDAO.insertar(usuarioActual.getId(), nuevaTarea);


                listaTareas = TareaDAO.obtenerPorUsuario(usuarioActual.getId());

                actualizarListaTareas();
                actualizarCalendario();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Formato incorrecto.");
                e.printStackTrace();
            }
        }
    }





    private void editarTarea() {
        Tarea tareaSeleccionada = listaTareasJList.getSelectedValue();
        if (tareaSeleccionada != null) {
            JTextField nombreField = new JTextField(tareaSeleccionada.getNombre());
            JTextField descripcionField = new JTextField(tareaSeleccionada.getDescripcion());
            JTextField fechaField = new JTextField(new SimpleDateFormat("dd/MM/yyyy").format(tareaSeleccionada.getFecha()));
            JComboBox<Tarea.Prioridad> prioridadBox = new JComboBox<>(Tarea.Prioridad.values());
            prioridadBox.setSelectedItem(tareaSeleccionada.getPrioridad());
            JTextField horaInicioField = new JTextField(tareaSeleccionada.getHoraInicio());
            JTextField horaFinField = new JTextField(tareaSeleccionada.getHoraFin());

            JPanel panel = new JPanel(new GridLayout(7, 2));
            panel.add(new JLabel("Nombre:")); panel.add(nombreField);
            panel.add(new JLabel("Descripción:")); panel.add(descripcionField);
            panel.add(new JLabel("Fecha (dd/MM/yyyy):")); panel.add(fechaField);
            panel.add(new JLabel("Prioridad:")); panel.add(prioridadBox);
            panel.add(new JLabel("Hora inicio (HH:mm):")); panel.add(horaInicioField);
            panel.add(new JLabel("Hora fin (HH:mm):")); panel.add(horaFinField);

            int result = JOptionPane.showConfirmDialog(this, panel, "Editar Tarea", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result == JOptionPane.OK_OPTION) {
                try {

                    tareaSeleccionada.setNombre(nombreField.getText());
                    tareaSeleccionada.setDescripcion(descripcionField.getText());
                    tareaSeleccionada.setFecha(new SimpleDateFormat("dd/MM/yyyy").parse(fechaField.getText()));
                    tareaSeleccionada.setPrioridad((Tarea.Prioridad) prioridadBox.getSelectedItem());
                    tareaSeleccionada.setHoraInicio(horaInicioField.getText());
                    tareaSeleccionada.setHoraFin(horaFinField.getText());


                    TareaDAO.actualizar(tareaSeleccionada.getId(), usuarioActual.getId(), tareaSeleccionada);


                    listaTareas = TareaDAO.obtenerPorUsuario(usuarioActual.getId());
                    actualizarListaTareas();
                    actualizarCalendario();

                } catch (ParseException e) {
                    JOptionPane.showMessageDialog(this, "Formato de fecha incorrecto.");
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Error al actualizar la tarea en la base de datos.");
                    ex.printStackTrace();
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione una tarea para editar.");
        }
    }



    private void eliminarTarea() {
        Tarea tareaSeleccionada = listaTareasJList.getSelectedValue();
        if (tareaSeleccionada != null) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "¿Está seguro de que desea eliminar esta tarea?",
                    "Confirmar eliminación",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {

                    boolean eliminado = TareaDAO.eliminar(tareaSeleccionada.getId(), usuarioActual.getId());
                    if (eliminado) {

                        listaTareas.remove(tareaSeleccionada);
                        actualizarListaTareas();
                        actualizarCalendario();
                    } else {
                        JOptionPane.showMessageDialog(this, "No se pudo eliminar la tarea de la base de datos.");
                    }
                } catch (SQLException e) {
                    JOptionPane.showMessageDialog(this, "Error al eliminar la tarea de la base de datos.");
                    e.printStackTrace();
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione una tarea para eliminar.");
        }
    }


    private void actualizarListaTareas() {
        DefaultListModel<Tarea> model = (DefaultListModel<Tarea>) listaTareasJList.getModel();
        model.removeAllElements();
        for (Tarea tarea : listaTareas) {
            model.addElement(tarea);
        }
    }

    private void mostrarEventos() {
        mainPanel.removeAll();

        // Panel para mostrar la lista de eventos
        JPanel panelEventos = new JPanel(new BorderLayout());
        panelEventos.setBackground(new Color(255, 255, 255)); // White

        // Lista de eventos (JList)
        listaEventosJList = new JList<>(new DefaultListModel<>());
        listaEventosJList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // Permitir selección única
        JScrollPane scrollPane = new JScrollPane(listaEventosJList);
        panelEventos.add(scrollPane, BorderLayout.CENTER);

        // Panel para botones de agregar, editar y eliminar
        JPanel panelBotones = new JPanel(new FlowLayout());
        panelBotones.setBackground(new Color(255, 250, 250)); // Snow

        // Botón de agregar evento
        JButton btnAgregar = new JButton("Agregar Evento");
        btnAgregar.setBackground(new Color(100, 149, 237)); // CornflowerBlue
        btnAgregar.setForeground(Color.WHITE);
        btnAgregar.addActionListener(e -> agregarEvento());
        panelBotones.add(btnAgregar);
        btnAgregar.setBackground(Color.GRAY);

        // Botón de editar evento
        JButton btnEditar = new JButton("Editar Evento");
        btnEditar.setBackground(new Color(100, 149, 237));
        btnEditar.setForeground(Color.WHITE);
        btnEditar.addActionListener(e -> editarEvento());
        panelBotones.add(btnEditar);
        btnEditar.setBackground(Color.GRAY);

        // Botón de eliminar evento
        JButton btnEliminar = new JButton("Eliminar Evento");
        btnEliminar.setBackground(new Color(100, 149, 237));
        btnEliminar.setForeground(Color.WHITE);
        btnEliminar.addActionListener(e -> eliminarEvento());
        panelBotones.add(btnEliminar);
        btnEliminar.setBackground(Color.GRAY);

        panelEventos.add(panelBotones, BorderLayout.SOUTH);

        // Actualizar lista de eventos en el JList
        DefaultListModel<Evento> model = (DefaultListModel<Evento>) listaEventosJList.getModel();
        model.clear();
        for (Evento evento : listaEventos) {
            model.addElement(evento);
        }

        mainPanel.add(panelEventos);
        mainPanel.revalidate();
        mainPanel.repaint();
    }
    private void agregarEvento() {
        JTextField nombreField = new JTextField();
        JTextField descripcionField = new JTextField();
        JTextField fechaField = new JTextField();
        JTextField horaInicioField = new JTextField();
        JTextField horaFinField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(6, 2));
        panel.add(new JLabel("Nombre:")); panel.add(nombreField);
        panel.add(new JLabel("Descripción:")); panel.add(descripcionField);
        panel.add(new JLabel("Fecha (dd/MM/yyyy):")); panel.add(fechaField);
        panel.add(new JLabel("Hora inicio (HH:mm):")); panel.add(horaInicioField);
        panel.add(new JLabel("Hora fin (HH:mm):")); panel.add(horaFinField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Agregar Evento", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String nombre = nombreField.getText();
                String descripcion = descripcionField.getText();
                Date fecha = new SimpleDateFormat("dd/MM/yyyy").parse(fechaField.getText());
                String horaInicio = horaInicioField.getText();
                String horaFin = horaFinField.getText();

                Evento nuevoEvento = new Evento(nombre, descripcion, fecha, horaInicio, horaFin);

                // ➤ INSERTAR EN BASE DE DATOS
                EventoDAO.insertar(usuarioActual.getId(), nuevoEvento);

                // ➤ Recargar lista desde BD
                listaEventos = EventoDAO.obtenerPorUsuario(usuarioActual.getId());

                actualizarListaEventos();
                actualizarCalendario();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Formato incorrecto.");
                e.printStackTrace();
            }
        }
    }

    private void editarEvento() {
        Evento eventoSeleccionado = listaEventosJList.getSelectedValue();
        if (eventoSeleccionado != null) {
            JTextField nombreField = new JTextField(eventoSeleccionado.getNombre());
            JTextField descripcionField = new JTextField(eventoSeleccionado.getDescripcion());
            JTextField fechaField = new JTextField(new SimpleDateFormat("dd/MM/yyyy").format(eventoSeleccionado.getFecha()));
            JTextField horaInicioField = new JTextField(eventoSeleccionado.getHoraInicio());
            JTextField horaFinField = new JTextField(eventoSeleccionado.getHoraFin());

            JPanel panel = new JPanel(new GridLayout(6, 2));
            panel.add(new JLabel("Nombre:")); panel.add(nombreField);
            panel.add(new JLabel("Descripción:")); panel.add(descripcionField);
            panel.add(new JLabel("Fecha (dd/MM/yyyy):")); panel.add(fechaField);
            panel.add(new JLabel("Hora inicio (HH:mm):")); panel.add(horaInicioField);
            panel.add(new JLabel("Hora fin (HH:mm):")); panel.add(horaFinField);

            int result = JOptionPane.showConfirmDialog(this, panel, "Editar Evento", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result == JOptionPane.OK_OPTION) {
                try {

                    eventoSeleccionado.setNombre(nombreField.getText());
                    eventoSeleccionado.setDescripcion(descripcionField.getText());
                    eventoSeleccionado.setFecha(new SimpleDateFormat("dd/MM/yyyy").parse(fechaField.getText()));
                    eventoSeleccionado.setHoraInicio(horaInicioField.getText());
                    eventoSeleccionado.setHoraFin(horaFinField.getText());


                    EventoDAO.actualizar(eventoSeleccionado.getId(), usuarioActual.getId(), eventoSeleccionado);


                    listaEventos = EventoDAO.obtenerPorUsuario(usuarioActual.getId());
                    actualizarListaEventos();
                    actualizarCalendario();

                } catch (ParseException e) {
                    JOptionPane.showMessageDialog(this, "Formato de fecha incorrecto.");
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Error al actualizar el evento en la base de datos.");
                    ex.printStackTrace();
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione un evento para editar.");
        }
    }



    private void eliminarEvento() {
        Evento eventoSeleccionado = listaEventosJList.getSelectedValue();
        if (eventoSeleccionado != null) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "¿Seguro que desea eliminar este evento?", "Confirmar eliminación",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {

                    EventoDAO.eliminar(eventoSeleccionado.getId(), usuarioActual.getId());


                    listaEventos.remove(eventoSeleccionado);


                    actualizarListaEventos();
                    actualizarCalendario();

                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Error al eliminar el evento en la base de datos.");
                    ex.printStackTrace();
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione un evento para eliminar.");
        }
    }


    private void actualizarListaEventos() {
        DefaultListModel<Evento> model = (DefaultListModel<Evento>) listaEventosJList.getModel();
        model.removeAllElements();
        for (Evento evento : listaEventos) {
            model.addElement(evento);
        }

    }

    private void mostrarPerfil() {
        StringBuilder mensaje = new StringBuilder();
        mensaje.append("Nombre: ").append(usuarioActual.getNombre()).append("\n");
        mensaje.append("Email: ").append(usuarioActual.getEmail()).append("\n\n");

        Object[] opciones = {"Editar nombre", "Cerrar"};
        int opcionSeleccionada = JOptionPane.showOptionDialog(this, mensaje.toString(), "Perfil del usuario",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, opciones, opciones[0]);

        if (opcionSeleccionada == 0) {
            String nuevoNombre = JOptionPane.showInputDialog(this, "Ingrese el nuevo nombre:");
            if (nuevoNombre != null && !nuevoNombre.isEmpty()) {
                try {
                    // Actualizar en la base de datos
                    boolean exito = UsuarioDAO.actualizarNombre(usuarioActual.getId(), nuevoNombre);
                    if (exito) {
                        usuarioActual.setNombre(nuevoNombre); // Actualizar en memoria
                        JOptionPane.showMessageDialog(this, "Nombre actualizado correctamente a: " + nuevoNombre);

                        // Si también quieres guardar en archivo local
                        Usuario.guardarUsuarios(usuarios, ARCHIVO_USUARIOS);

                        mostrarPerfil(); // Refrescar la ventana con el nuevo nombre
                    } else {
                        JOptionPane.showMessageDialog(this, "No se pudo actualizar el nombre en la base de datos.");
                    }
                } catch (SQLException | IOException e) {
                    JOptionPane.showMessageDialog(this, "Error al actualizar el nombre.");
                    e.printStackTrace();
                }
            } else {
                JOptionPane.showMessageDialog(this, "El nombre no puede estar vacío.");
            }
        }
    }


    private void cerrarSesion() {
        guardarDatos();  // Agregar llamada a guardarDatos
        JOptionPane.showMessageDialog(this, "Sesión cerrada");
        this.dispose();
        SwingUtilities.invokeLater(() -> {
            new VentanaLogin().mostrarVentanaLogin();
        });
    }

    private void guardarDatos() {
        try {
            Tarea.guardarTareas(listaTareas, obtenerArchivoTareas());
            Evento.guardarEventos(listaEventos, obtenerArchivoEventos());
            Usuario.guardarUsuarios(usuarios, ARCHIVO_USUARIOS);

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error al guardar los datos.");
        }
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                List<Usuario> usuarios = Usuario.cargarUsuarios("archivo.txt");
                // Asegúrate de que haya al menos un usuario para evitar errores
                if (!usuarios.isEmpty()) {
                    new VentanaApp(usuarios, usuarios.get(0));  // Ejemplo: usar el primer usuario para iniciar sesión
                } else {
                    System.out.println("No hay usuarios en el archivo.");
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }
}