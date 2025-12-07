import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    public static Usuario login(String email, String passwordPlain) throws SQLException {
        String sql = "SELECT id, nombre, email, password FROM usuarios WHERE email = ? AND password = ?";
        try (Connection con = Conexion.getConexion()) {
            if (con == null) throw new SQLException("No hay conexión a la base de datos.");
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, email);
                ps.setString(2, HashUtil.sha256(passwordPlain));
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new Usuario(rs.getInt("id"), rs.getString("nombre"), rs.getString("email"), rs.getString("password"));
                    }
                }
            }
        }
        return null;
    }

    public static boolean registrar(String nombre, String email, String passwordPlain) throws SQLException {
        String sql = "INSERT INTO usuarios(nombre, email, password) VALUES (?, ?, ?)";
        try (Connection con = Conexion.getConexion()) {
            if (con == null) throw new SQLException("No hay conexión a la base de datos.");
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, nombre);
                ps.setString(2, email);
                ps.setString(3, HashUtil.sha256(passwordPlain));
                int affected = ps.executeUpdate();
                return affected == 1;
            }
        }
    }

    public static boolean emailExiste(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE email = ?";
        try (Connection con = Conexion.getConexion()) {
            if (con == null) throw new SQLException("No hay conexión a la base de datos.");
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, email);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(1) > 0;
                    }
                }
            }
        }
        return false;
    }

    public static Usuario obtenerPorId(int id) throws SQLException {
        String sql = "SELECT id, nombre, email, password FROM usuarios WHERE id = ?";
        try (Connection con = Conexion.getConexion()) {
            if (con == null) throw new SQLException("No hay conexión a la base de datos.");
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new Usuario(rs.getInt("id"), rs.getString("nombre"), rs.getString("email"), rs.getString("password"));
                    }
                }
            }
        }
        return null;
    }

    public static List<Usuario> obtenerTodos() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, email, password FROM usuarios";
        try (Connection con = Conexion.getConexion()) {
            if (con == null) throw new SQLException("No hay conexión a la base de datos.");
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Usuario(rs.getInt("id"), rs.getString("nombre"), rs.getString("email"), rs.getString("password")));
                }
            }
        }
        return lista;
    }

    public static boolean actualizarNombre(int id, String nuevoNombre) throws SQLException {
        String sql = "UPDATE usuarios SET nombre = ? WHERE id = ?";
        try (Connection con = Conexion.getConexion()) {
            if (con == null) throw new SQLException("No hay conexión a la base de datos.");
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, nuevoNombre);
                ps.setInt(2, id);
                return ps.executeUpdate() == 1;
            }
        }
    }
}
