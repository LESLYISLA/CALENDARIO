import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Tarea {
    private int id;
    private String nombre;
    private String descripcion;
    private Date fecha;
    private Prioridad prioridad;
    private String horaInicio;
    private String horaFin;


    public Tarea(int id, String nombre, String descripcion, Date fecha, Prioridad prioridad,
                 String horaInicio, String horaFin) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.fecha = fecha;
        this.prioridad = prioridad;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
    }


    public Tarea(String nombre, String descripcion, Date fecha, Prioridad prioridad,
                 String horaInicio, String horaFin) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.fecha = fecha;
        this.prioridad = prioridad;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public Prioridad getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(Prioridad prioridad) {
        this.prioridad = prioridad;
    }

    public String getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(String horaInicio) {
        this.horaInicio = horaInicio;
    }

    public String getHoraFin() {
        return horaFin;
    }

    public void setHoraFin(String horaFin) {
        this.horaFin = horaFin;
    }



    @Override
    public String toString() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        return id + " | " + nombre + " | " + descripcion + " | " +
                dateFormat.format(fecha) + " | " + prioridad + " | " +
                horaInicio + " | " + horaFin + " | " + id;
    }

    public static List<Tarea> cargarTareas(String archivo) throws IOException {
        List<Tarea> tareas = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    tareas.add(Tarea.fromString(line));
                } catch (ParseException e) {
                    System.err.println("Error parsing task: " + line);
                }
            }
        }
        return tareas;
    }

    public static Tarea fromString(String line) throws ParseException {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        String[] parts = line.split(" \\| ");

        if (parts.length != 8) {  // ahora son 8 partes
            throw new ParseException("Formato inválido: " + line, 0);
        }

        int id = Integer.parseInt(parts[0].trim());
        String nombre = parts[1].trim();
        String descripcion = parts[2].trim();
        Date fecha = dateFormat.parse(parts[3].trim());
        Prioridad prioridad = Prioridad.valueOf(parts[4].trim());
        String horaInicio = parts[5].trim();
        String horaFin = parts[6].trim();


        Tarea tarea = new Tarea(id, nombre, descripcion, fecha, prioridad, horaInicio, horaFin);
        return tarea;
    }


    public static void guardarTareas(List<Tarea> tareas, String archivo) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(archivo))) {
            for (Tarea tarea : tareas) {
                writer.write(tarea.toString());
                writer.newLine();
            }
        }
    }

        public enum Prioridad {
            ALTA, MEDIA, BAJA
        }
}
