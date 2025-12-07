import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class VentanaLogin {
    private List<Usuario> usuarios;
    static final String ARCHIVO_USUARIOS = "src/main/resources/archivo.txt";

    public VentanaLogin() {

        usuarios = new ArrayList<>();
        try {
            usuarios = Usuario.cargarUsuarios(ARCHIVO_USUARIOS);
        } catch (IOException e) {
            System.out.println("No se pudo cargar el archivo de usuarios.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VentanaLogin app = new VentanaLogin();
            app.mostrarVentanaLogin();
        });
    }

    void mostrarVentanaLogin() {
        JFrame frameLogin = new JFrame("Login");
        frameLogin.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frameLogin.setSize(400, 300);
        frameLogin.setLayout(new GridBagLayout());
        frameLogin.getContentPane().setBackground(new Color(240, 248, 255)); // Alice Blue

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel lblEmail = new JLabel("Email:");
        lblEmail.setFont(new Font("Arial", Font.BOLD, 14));
        lblEmail.setForeground(new Color(47, 79, 79)); // Dark Slate Gray
        gbc.gridx = 0;
        gbc.gridy = 0;
        frameLogin.add(lblEmail, gbc);

        JTextField txtEmail = new JTextField(20);
        gbc.gridx = 1;
        gbc.gridy = 0;
        frameLogin.add(txtEmail, gbc);

        JLabel lblPassword = new JLabel("Password:");
        lblPassword.setFont(new Font("Arial", Font.BOLD, 14));
        lblPassword.setForeground(new Color(47, 79, 79)); // Dark Slate Gray
        gbc.gridx = 0;
        gbc.gridy = 1;
        frameLogin.add(lblPassword, gbc);

        JPasswordField txtPassword = new JPasswordField(20);
        gbc.gridx = 1;
        gbc.gridy = 1;
        frameLogin.add(txtPassword, gbc);

        JButton btnIniciarSesion = new JButton("Iniciar sesión");
        btnIniciarSesion.setFont(new Font("Arial", Font.BOLD, 14));
        btnIniciarSesion.setBackground(new Color(70, 130, 180)); // Steel Blue
        btnIniciarSesion.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        frameLogin.add(btnIniciarSesion, gbc);

        JButton btnRegistrar = new JButton("Registrar");
        btnRegistrar.setFont(new Font("Arial", Font.BOLD, 14));
        btnRegistrar.setBackground(new Color(50, 205, 50)); // Lime Green
        btnRegistrar.setForeground(Color.WHITE);
        gbc.gridy = 3;
        frameLogin.add(btnRegistrar, gbc);

        btnRegistrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frameLogin.dispose();
                mostrarVentanaRegistro();
            }
        });
        frameLogin.setVisible(true);

        btnIniciarSesion.addActionListener(e -> {
            String email = txtEmail.getText().trim();
            String password = new String(txtPassword.getPassword()).trim();
            try {
                Usuario usuario = UsuarioDAO.login(email, password);
                if (usuario != null) {
                    JOptionPane.showMessageDialog(frameLogin, "Inicio de sesión exitoso.");
                    frameLogin.dispose();
                    abrirVentanaBarraNavegacion(usuario);
                } else {
                    JOptionPane.showMessageDialog(frameLogin, "Email o contraseña incorrectos.");
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(frameLogin, "Error al conectar con la base de datos.");
            }
        });

        frameLogin.setVisible(true);
    }

    private void mostrarVentanaRegistro() {
        JFrame frameRegistro = new JFrame("Registro");
        frameRegistro.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frameRegistro.setSize(400, 300);
        frameRegistro.setLayout(new GridBagLayout());
        frameRegistro.getContentPane().setBackground(new Color(240, 248, 255)); // Alice Blue

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel lblNombre = new JLabel("Nombre:");
        lblNombre.setFont(new Font("Arial", Font.BOLD, 14));
        lblNombre.setForeground(new Color(47, 79, 79)); // Dark Slate Gray
        gbc.gridx = 0;
        gbc.gridy = 0;
        frameRegistro.add(lblNombre, gbc);

        JTextField txtNombre = new JTextField(20);
        gbc.gridx = 1;
        gbc.gridy = 0;
        frameRegistro.add(txtNombre, gbc);

        JLabel lblEmail = new JLabel("Email:");
        lblEmail.setFont(new Font("Arial", Font.BOLD, 14));
        lblEmail.setForeground(new Color(47, 79, 79)); // Dark Slate Gray
        gbc.gridx = 0;
        gbc.gridy = 1;
        frameRegistro.add(lblEmail, gbc);

        JTextField txtEmail = new JTextField(20);
        gbc.gridx = 1;
        gbc.gridy = 1;
        frameRegistro.add(txtEmail, gbc);

        JLabel lblPassword = new JLabel("Password:");
        lblPassword.setFont(new Font("Arial", Font.BOLD, 14));
        lblPassword.setForeground(new Color(47, 79, 79)); // Dark Slate Gray
        gbc.gridx = 0;
        gbc.gridy = 2;
        frameRegistro.add(lblPassword, gbc);

        JPasswordField txtPassword = new JPasswordField(20);
        gbc.gridx = 1;
        gbc.gridy = 2;
        frameRegistro.add(txtPassword, gbc);

        JButton btnRegistrado = new JButton("Registrado");
        btnRegistrado.setFont(new Font("Arial", Font.BOLD, 14));
        btnRegistrado.setBackground(new Color(70, 130, 180)); // Steel Blue
        btnRegistrado.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        frameRegistro.add(btnRegistrado, gbc);

        btnRegistrado.addActionListener(e -> {
            String nombre = txtNombre.getText().trim();
            String email = txtEmail.getText().trim();
            String password = new String(txtPassword.getPassword()).trim();

            if (nombre.isEmpty() || email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(frameRegistro, "Todos los campos deben ser llenados.");
                return;
            }
            if (!email.contains("@") || !email.contains(".")) {
                JOptionPane.showMessageDialog(frameRegistro, "Email no válido.");
                return;
            }
            try {
                if (UsuarioDAO.emailExiste(email)) {
                    JOptionPane.showMessageDialog(frameRegistro, "El email ya está registrado.");
                    return;
                }
                boolean ok = UsuarioDAO.registrar(nombre, email, password);
                if (ok) {
                    JOptionPane.showMessageDialog(frameRegistro, "Usuario registrado exitosamente.");
                    frameRegistro.dispose();
                    mostrarVentanaLogin();
                } else {
                    JOptionPane.showMessageDialog(frameRegistro, "Error al registrar usuario.");
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(frameRegistro, "Error al conectar con la base de datos.");
            }
        });

        frameRegistro.setVisible(true);
    }

    private void abrirVentanaBarraNavegacion(Usuario usuario) {
        SwingUtilities.invokeLater(() -> {
            new VentanaApp(usuarios, usuario);  // Pasar el usuario que inició sesión
        });
    }

    public List<Usuario> getUsuarios() {
        return usuarios;
    }

    public void setVisible(boolean b) {
    }
}
