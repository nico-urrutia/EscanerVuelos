package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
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

public class LoginControlador extends JFrame
{
    private static final long serialVersionUID = 1L;
    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JButton btnLogin;

    // Login para verificar que el usuario tiene credenciales de controlador aéreo
    public LoginControlador(Aeropuerto aeropuerto)
    {
        setTitle("Login - Controlador Aéreo");
        setSize(380, 210);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        ImageIcon imagen = new ImageIcon("resources/logo.png");
        setIconImage(imagen.getImage());

        // Paleta de colores "Torre de Control / Radar"  SELECCIONADOS CON IA
        // Azul marino muy oscuro
        Color colorFondo = new Color(18, 25, 38);
        // Blanco hielo legible
        Color colorTexto = new Color(226, 232, 240);
        // Azul pizarra para campos
        Color colorFondoCampo = new Color(30, 41, 59);
        // Borde sutil para campos
        Color colorBordeCampo = new Color(51, 65, 85);
        // Cian radar vibrante
        Color colorBtnPrimario = new Color(14, 165, 233);
        // Gris azulado neutro
        Color colorBtnSecundario = new Color(51, 65, 85);

        getContentPane().setBackground(colorFondo);

        JPanel panelCampos = new JPanel(new GridLayout(2, 2, 12, 12));
        panelCampos.setBackground(colorFondo);
        panelCampos.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));

        // 1. Usuario / ID
        JLabel lblUsuario = new JLabel("Usuario / ID");
        lblUsuario.setHorizontalAlignment(SwingConstants.CENTER);
        lblUsuario.setForeground(colorTexto);
        lblUsuario.setFont(new Font("SansSerif", Font.BOLD, 12));
        panelCampos.add(lblUsuario);

        txtUsuario = new JTextField();
        configurarCampoTexto(txtUsuario, colorFondoCampo, colorBordeCampo, colorBtnPrimario);
        panelCampos.add(txtUsuario);

        // 2. Contraseña
        JLabel lblPassword = new JLabel("Contraseña");
        lblPassword.setHorizontalAlignment(SwingConstants.CENTER);
        lblPassword.setForeground(colorTexto);
        lblPassword.setFont(new Font("SansSerif", Font.BOLD, 12));
        panelCampos.add(lblPassword);

        txtPassword = new JPasswordField();
        configurarCampoTexto(txtPassword, colorFondoCampo, colorBordeCampo, colorBtnPrimario);
        panelCampos.add(txtPassword);

        add(panelCampos, BorderLayout.CENTER);

        // Panel de Botones
        JPanel panelBotones = new JPanel();
        panelBotones.setBackground(colorFondo);
        panelBotones.setBorder(BorderFactory.createEmptyBorder(0, 10, 15, 10));

        JButton btnRegUsu = new JButton("Nuevo Usuario");
        btnRegUsu.setHorizontalAlignment(SwingConstants.CENTER);
        btnRegUsu.setBackground(colorBtnSecundario);
        btnRegUsu.setForeground(colorTexto);
        btnRegUsu.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnRegUsu.setFocusPainted(false);
        btnRegUsu.setBorderPainted(false);
        btnRegUsu.setOpaque(true);
        btnRegUsu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRegUsu.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        panelBotones.add(btnRegUsu);

        btnLogin = new JButton("Acceder");
        btnLogin.setHorizontalAlignment(SwingConstants.CENTER);
        btnLogin.setBackground(colorBtnPrimario);
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setOpaque(true);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        panelBotones.add(btnLogin);

        add(panelBotones, BorderLayout.SOUTH);

        // Eventos
        btnLogin.addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                comprobarCredenciales(aeropuerto);
            }
        });

        btnRegUsu.addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                new RegistroControlador(aeropuerto);
                dispose();
            }
        });

        // Ajustar funcionalidad ENTER para necesidades del panel
        txtUsuario.addActionListener(e ->
        {
            txtPassword.requestFocusInWindow();
        });

        txtPassword.addActionListener(e ->
        {
            btnLogin.doClick();
        });
    }

    private void configurarCampoTexto(JTextField campo, Color colorFondo, Color colorBorde, Color colorCursor)
    {
        campo.setBackground(colorFondo);
        campo.setForeground(Color.WHITE);
        campo.setCaretColor(colorCursor);
        campo.setHorizontalAlignment(JTextField.CENTER);
        campo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(colorBorde, 1),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
    }

    private void comprobarCredenciales(Aeropuerto aeropuerto)
    {
        String usuario = txtUsuario.getText().trim();
        String pass = new String(txtPassword.getPassword());
        if (GestorBD.comprobarLogin(usuario, pass))
        {
            new VentanaControlador(aeropuerto);
            dispose();
        }
        else
        {
            JOptionPane.showMessageDialog(LoginControlador.this, "Usuario o contraseña incorrectos", "Error de Login", JOptionPane.ERROR_MESSAGE);
        }
    }
}