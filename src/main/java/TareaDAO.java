import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TareaDAO {

    public static List<Tarea> obtenerPorUsuario(int idUsuario) throws SQLException {
        List<Tarea> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, descripcion, fecha, prioridad, hora_inicio, hora_fin FROM tareas WHERE id_usuario = ?";
        try (Connection con = Conexion.getConexion()) {
            if (con == null) throw new SQLException("No hay conexión a la base de datos.");
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idUsuario);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Tarea.Prioridad prioridad = Tarea.Prioridad.valueOf(rs.getString("prioridad"));
                        java.util.Date fecha = rs.getDate("fecha");
                        Tarea t = new Tarea(rs.getInt("id"),
                                rs.getString("nombre"),
                                rs.getString("descripcion"),
                                fecha,
                                prioridad,
                                rs.getString("hora_inicio"),
                                rs.getString("hora_fin"));
                        lista.add(t);
                    }
                }
            }
        }
        return lista;
    }

    public static boolean insertar(int idUsuario, Tarea tarea) throws SQLException {
        String sql = "INSERT INTO tareas (id_usuario, nombre, descripcion, fecha, prioridad, hora_inicio, hora_fin) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexion.getConexion()) {
            if (con == null) throw new SQLException("No hay conexión a la base de datos.");
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, idUsuario);
                ps.setString(2, tarea.getNombre());
                ps.setString(3, tarea.getDescripcion());
                ps.setDate(4, new java.sql.Date(tarea.getFecha().getTime()));
                ps.setString(5, tarea.getPrioridad().name());
                ps.setString(6, tarea.getHoraInicio());
                ps.setString(7, tarea.getHoraFin());

                int res = ps.executeUpdate();
                if (res == 1) {
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            tarea.setId(keys.getInt(1));
                        }
                    }
                    return true;
                }
                return false;
            }
        }
    }

    public static boolean actualizar(int id, int idUsuario, Tarea tarea) throws SQLException {
        String sql = "UPDATE tareas SET nombre=?, descripcion=?, fecha=?, prioridad=?, hora_inicio=?, hora_fin=?, estado=? WHERE id=? AND id_usuario=?";
        try (Connection con = Conexion.getConexion()) {
            if (con == null) throw new SQLException("No hay conexión a la base de datos.");
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, tarea.getNombre());
                ps.setString(2, tarea.getDescripcion());
                ps.setDate(3, new java.sql.Date(tarea.getFecha().getTime()));
                ps.setString(4, tarea.getPrioridad().name());
                ps.setString(5, tarea.getHoraInicio());
                ps.setString(6, tarea.getHoraFin());
                ps.setInt(7, id);
                ps.setInt(8, idUsuario);

                return ps.executeUpdate() == 1;
            }
        }
    }

    public static boolean eliminar(int id, int idUsuario) throws SQLException {
        String sql = "DELETE FROM tareas WHERE id = ? AND id_usuario = ?";
        try (Connection con = Conexion.getConexion()) {
            if (con == null) throw new SQLException("No hay conexión a la base de datos.");
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, id);
                ps.setInt(2, idUsuario);
                return ps.executeUpdate() == 1;
            }
        }
    }
}
