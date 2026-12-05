package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import db.GestorBD;
import domain.Aeropuerto;

public class RegistroControlador extends JFrame {
    private static final long serialVersionUID = 1L;
    
    // Contraseña maestra del responsable de controladores (puedes moverla a GestorBD o un archivo de configuración)
    private static final String PASSWORD_MAESTRA = "ADMIN_ATC_2026";
    
    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JPasswordField txtConfirmarPassword;
    private JPasswordField txtPasswordMaestra;
    private JButton btnRegistrar;
    private JButton btnVolver;

    public RegistroControlador(Aeropuerto aeropuerto) {
        setTitle("Registro - Nuevo Controlador Aéreo");
        setSize(400, 270);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        setVisible(true);
        
        ImageIcon imagen = new ImageIcon(getClass().getResource("/recursos/logo.png"));
        setIconImage(imagen.getImage());

        Color colorFondo = new Color(235, 241, 248);
        Color colorTexto = new Color(20, 45, 80);
        getContentPane().setBackground(colorFondo);

        JPanel panelCampos = new JPanel(new GridLayout(4, 2, 10, 10));
        panelCampos.setBackground(colorFondo);
        panelCampos.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1. Nuevo Usuario / ID
        JLabel lblUsuario = new JLabel("Nuevo Usuario / ID");
        lblUsuario.setHorizontalAlignment(SwingConstants.CENTER);
        lblUsuario.setForeground(colorTexto);
        panelCampos.add(lblUsuario);

        txtUsuario = new JTextField();
        configurarCampoTexto(txtUsuario, colorTexto);
        panelCampos.add(txtUsuario);

        // 2. Nueva Contraseña
        JLabel lblPassword = new JLabel("Contraseña");
        lblPassword.setHorizontalAlignment(SwingConstants.CENTER);
        lblPassword.setForeground(colorTexto);
        panelCampos.add(lblPassword);

        txtPassword = new JPasswordField();
        configurarCampoTexto(txtPassword, colorTexto);
        panelCampos.add(txtPassword);

        // 3. Confirmar Contraseña
        JLabel lblConfirmar = new JLabel("Confirmar Contraseña");
        lblConfirmar.setHorizontalAlignment(SwingConstants.CENTER);
        lblConfirmar.setForeground(colorTexto);
        panelCampos.add(lblConfirmar);

        txtConfirmarPassword = new JPasswordField();
        configurarCampoTexto(txtConfirmarPassword, colorTexto);
        panelCampos.add(txtConfirmarPassword);

        // 4. Contraseña Maestra del Responsable
        JLabel lblMaestra = new JLabel("Clave Maestra");
        lblMaestra.setHorizontalAlignment(SwingConstants.CENTER);
        lblMaestra.setForeground(new Color(140, 30, 30)); // Ligero énfasis visual para seguridad
        panelCampos.add(lblMaestra);

        txtPasswordMaestra = new JPasswordField();
        configurarCampoTexto(txtPasswordMaestra, colorTexto);
        panelCampos.add(txtPasswordMaestra);

        add(panelCampos, BorderLayout.CENTER);

        // Panel de Botones
        JPanel panelBotones = new JPanel();
        panelBotones.setBackground(colorFondo);

        btnVolver = new JButton("Volver");
        btnVolver.setHorizontalAlignment(SwingConstants.CENTER);
        btnVolver.setBackground(new Color(100, 120, 145));
        btnVolver.setForeground(Color.WHITE);
        panelBotones.add(btnVolver);

        btnRegistrar = new JButton("Registrar Controlador");
        btnRegistrar.setHorizontalAlignment(SwingConstants.CENTER);
        btnRegistrar.setBackground(new Color(20, 75, 140));
        btnRegistrar.setForeground(Color.WHITE);
        panelBotones.add(btnRegistrar);

        add(panelBotones, BorderLayout.SOUTH);

        // Eventos de botones
        btnRegistrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                registrarNuevoControlador(aeropuerto);
            }
        });

        btnVolver.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new LoginControlador(aeropuerto).setVisible(true);
                dispose();
            }
        });

        // Navegación fluida con tecla ENTER
        txtUsuario.addActionListener(e -> txtPassword.requestFocusInWindow());
        txtPassword.addActionListener(e -> txtConfirmarPassword.requestFocusInWindow());
        txtConfirmarPassword.addActionListener(e -> txtPasswordMaestra.requestFocusInWindow());
        txtPasswordMaestra.addActionListener(e -> btnRegistrar.doClick());
    }

    // Método auxiliar para mantener exactamente la estética de los campos del Login
    private void configurarCampoTexto(JTextField campo, Color colorTexto) {
        campo.setBackground(Color.WHITE);
        campo.setForeground(colorTexto);
        campo.setHorizontalAlignment(JTextField.CENTER);
        campo.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    }

    private void registrarNuevoControlador(Aeropuerto aeropuerto) {
        String usuario = txtUsuario.getText().trim();
        String pass = new String(txtPassword.getPassword());
        String confirmarPass = new String(txtConfirmarPassword.getPassword());
        String maestra = new String(txtPasswordMaestra.getPassword());

        // 1. Validar campos vacíos
        if (usuario.isEmpty() || pass.isEmpty() || confirmarPass.isEmpty() || maestra.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor, rellene todos los campos.", "Campos incompletos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 2. Validar contraseña maestra del responsable
        if (!maestra.equals(PASSWORD_MAESTRA)) {
            JOptionPane.showMessageDialog(this, "Contraseña maestra incorrecta. Autorización denegada.", "Error de Autorización", JOptionPane.ERROR_MESSAGE);
            txtPasswordMaestra.setText("");
            txtPasswordMaestra.requestFocusInWindow();
            return;
        }

        // 3. Validar que ambas contraseñas coincidan
        if (!pass.equals(confirmarPass)) {
            JOptionPane.showMessageDialog(this, "Las contraseñas no coinciden.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
            txtPassword.setText("");
            txtConfirmarPassword.setText("");
            txtPassword.requestFocusInWindow();
            return;
        }

        // 4. Registrar en la Base de Datos
        if (GestorBD.registrarControlador(usuario, pass)) {
            JOptionPane.showMessageDialog(this, "Controlador '" + usuario + "' registrado correctamente.", "Registro Exitoso", JOptionPane.INFORMATION_MESSAGE);
            new LoginControlador(aeropuerto).setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "No se pudo registrar el usuario (es posible que el ID ya exista).", "Error de Registro", JOptionPane.ERROR_MESSAGE);
        }
    }
}