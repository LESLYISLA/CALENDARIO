import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EventoDAO {

    public static List<Evento> obtenerPorUsuario(int idUsuario) throws SQLException {
        List<Evento> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, descripcion, fecha, hora_inicio, hora_fin FROM eventos WHERE id_usuario = ?";
        try (Connection con = Conexion.getConexion()) {
            if (con == null) throw new SQLException("No hay conexión a la base de datos.");
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idUsuario);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        java.util.Date fecha = rs.getDate("fecha");
                        Evento ev = new Evento(rs.getInt("id"),
                                rs.getString("nombre"),
                                rs.getString("descripcion"),
                                fecha,
                                rs.getString("hora_inicio"),
                                rs.getString("hora_fin"));
                        lista.add(ev);
                    }
                }
            }
        }
        return lista;
    }

    public static boolean insertar(int idUsuario, Evento evento) throws SQLException {
        String sql = "INSERT INTO eventos (id_usuario, nombre, descripcion, fecha, hora_inicio, hora_fin) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexion.getConexion()) {
            if (con == null) throw new SQLException("No hay conexión a la base de datos.");
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, idUsuario);
                ps.setString(2, evento.getNombre());
                ps.setString(3, evento.getDescripcion());
                ps.setDate(4, new java.sql.Date(evento.getFecha().getTime()));
                ps.setString(5, evento.getHoraInicio());
                ps.setString(6, evento.getHoraFin());
                int res = ps.executeUpdate();
                if (res == 1) {
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            evento.setId(keys.getInt(1));
                        }
                    }
                    return true;
                }
                return false;
            }
        }
    }

    public static boolean actualizar(int id, int idUsuario, Evento evento) throws SQLException {
        String sql = "UPDATE eventos SET nombre=?, descripcion=?, fecha=?, hora_inicio=?, hora_fin=? WHERE id=? AND id_usuario=?";
        try (Connection con = Conexion.getConexion()) {
            if (con == null) throw new SQLException("No hay conexión a la base de datos.");
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, evento.getNombre());
                ps.setString(2, evento.getDescripcion());
                ps.setDate(3, new java.sql.Date(evento.getFecha().getTime()));
                ps.setString(4, evento.getHoraInicio());
                ps.setString(5, evento.getHoraFin());
                ps.setInt(6, id);
                ps.setInt(7, idUsuario);
                return ps.executeUpdate() == 1;
            }
        }
    }

    public static boolean eliminar(int id, int idUsuario) throws SQLException {
        String sql = "DELETE FROM eventos WHERE id = ? AND id_usuario = ?";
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
