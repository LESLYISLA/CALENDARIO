import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Evento {

    private int id;
    private String nombre;
    private String descripcion;
    private Date fecha;
    private String horaInicio;
    private String horaFin;


    public Evento(int id, String nombre, String descripcion, Date fecha, String horaInicio, String horaFin) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
    }


    public Evento(String nombre, String descripcion, Date fecha, String horaInicio, String horaFin) {
        this(0, nombre, descripcion, fecha, horaInicio, horaFin);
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



    public static List<Evento> cargarEventos(String archivo) throws IOException {
        List<Evento> eventos = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    eventos.add(Evento.fromString(line));
                } catch (ParseException e) {
                    System.err.println("Error parsing event: " + line);
                }
            }
        }
        return eventos;
    }


    public static Evento fromString(String line) throws ParseException {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        String[] parts = line.split(" \\| ");

        if (parts.length != 6) {
            throw new ParseException("Invalid format", 0);
        }

        int id = Integer.parseInt(parts[0]);
        String nombre = parts[1];
        String descripcion = parts[2];
        Date fecha = dateFormat.parse(parts[3]);
        String horaInicio = parts[4];
        String horaFin = parts[5];

        return new Evento(id, nombre, descripcion, fecha, horaInicio, horaFin);
    }


    public static void guardarEventos(List<Evento> eventos, String archivo) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(archivo))) {
            for (Evento evento : eventos) {
                writer.write(evento.toString());
                writer.newLine();
            }
        }
    }

    @Override
    public String toString() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        return id + " | " + nombre + " | " + descripcion + " | " + dateFormat.format(fecha) +
                " | " + horaInicio + " | " + horaFin;
    }
}
