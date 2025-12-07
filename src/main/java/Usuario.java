import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Usuario {
    private int id;
    private String nombre;
    private String email;
    private String password;

    public Usuario(int id, String nombre, String email, String password) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.password = password;
    }


    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEmail() {
        return email;
    }


    public boolean checkPassword(String password) {
        return this.password.equals(password);
    }

    public static List<Usuario> cargarUsuarios(String filename) throws IOException {
        List<Usuario> usuarios = new ArrayList<>();

        // Cargar archivo desde resources usando el classpath
        InputStream inputStream = Usuario.class.getClassLoader().getResourceAsStream(filename);

        if (inputStream == null) {
            throw new FileNotFoundException("No se encontró " + filename + " en src/main/resources");
        }

        BufferedReader br = new BufferedReader(new InputStreamReader(inputStream));

        String line;
        while ((line = br.readLine()) != null) {
            String[] datos = line.split(",");
            if (datos.length == 4) {
                usuarios.add(new Usuario(Integer.parseInt(datos[0]), datos[1], datos[2], datos[3]));
            }
        }

        br.close();
        return usuarios;
    }

    public static void guardarUsuarios(List<Usuario> usuarios, String filename) throws IOException {
        BufferedWriter bw = new BufferedWriter(new FileWriter(filename));
        for (Usuario usuario : usuarios) {
            bw.write(usuario.getId() + "," + usuario.getNombre() + "," + usuario.getEmail() + "," + usuario.password + "\n");
        }
        bw.close();}

    //compramos las instancias de estas clase
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        //Si o es nulo o o no es de la misma clase que this nos devulve false
        if (o == null || getClass() != o.getClass()) return false;
        Usuario usuario = (Usuario) o;
        return email.equals(usuario.email);
    }

    //asegura que dos objetos Usuario que sean "iguales" según el método equals también tengan el mismo valor hash.
    @Override
    public int hashCode() {
        return Objects.hash(email);
    }




    public void setNombre(String nuevoNombre) {
        this.nombre=nombre;
    }
}



