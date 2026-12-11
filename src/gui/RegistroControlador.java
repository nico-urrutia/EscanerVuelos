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

public class RegistroControlador extends JFrame
{
    private static final long serialVersionUID = 1L;
    
    // Contraseña maestra del responsable de controladores
    private static final String PASSWORD_MAESTRA = "ADMIN_2026";
    
    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JPasswordField txtConfirmarPassword;
    private JPasswordField txtPasswordMaestra;
    private JButton btnRegistrar;
    private JButton btnVolver;

    public RegistroControlador(Aeropuerto aeropuerto)
    {
        setTitle("Registro - Nuevo Controlador Aéreo");
        setSize(420, 290);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        ImageIcon imagen = new ImageIcon("resources/logo.png");
        setIconImage(imagen.getImage());

        // Paleta de colores "Torre de Control / Radar" SELECCIONADOS CON IA
        // Azul marino muy oscuro
        Color colorFondo = new Color(18, 25, 38);
        // Blanco hielo legible
        Color colorTexto = new Color(226, 232, 240);
        // Azul pizarra para campos
        Color colorFondoCampo = new Color(30, 41, 59);
        // Borde sutil para campos
        Color colorBordeCampo = new Color(51, 65, 85);
        // Rojo coral suave para Clave Maestra
        Color colorAlerta = new Color(248, 113, 113);
        // Cian radar vibrante
        Color colorBtnPrimario = new Color(14, 165, 233);
        // Gris azulado neutro
        Color colorBtnSecundario = new Color(51, 65, 85);

        getContentPane().setBackground(colorFondo);

        JPanel panelCampos = new JPanel(new GridLayout(4, 2, 12, 12));
        panelCampos.setBackground(colorFondo);
        panelCampos.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));

        // 1. Nuevo Usuario / ID
        JLabel lblUsuario = new JLabel("Nuevo Usuario / ID");
        lblUsuario.setHorizontalAlignment(SwingConstants.CENTER);
        lblUsuario.setForeground(colorTexto);
        lblUsuario.setFont(new Font("SansSerif", Font.BOLD, 12));
        panelCampos.add(lblUsuario);

        txtUsuario = new JTextField();
        configurarCampoTexto(txtUsuario, colorFondoCampo, colorBordeCampo, colorBtnPrimario);
        panelCampos.add(txtUsuario);

        // 2. Nueva Contraseña
        JLabel lblPassword = new JLabel("Contraseña");
        lblPassword.setHorizontalAlignment(SwingConstants.CENTER);
        lblPassword.setForeground(colorTexto);
        lblPassword.setFont(new Font("SansSerif", Font.BOLD, 12));
        panelCampos.add(lblPassword);

        txtPassword = new JPasswordField();
        configurarCampoTexto(txtPassword, colorFondoCampo, colorBordeCampo, colorBtnPrimario);
        panelCampos.add(txtPassword);

        // 3. Confirmar Contraseña
        JLabel lblConfirmar = new JLabel("Confirmar Contraseña");
        lblConfirmar.setHorizontalAlignment(SwingConstants.CENTER);
        lblConfirmar.setForeground(colorTexto);
        lblConfirmar.setFont(new Font("SansSerif", Font.BOLD, 12));
        panelCampos.add(lblConfirmar);

        txtConfirmarPassword = new JPasswordField();
        configurarCampoTexto(txtConfirmarPassword, colorFondoCampo, colorBordeCampo, colorBtnPrimario);
        panelCampos.add(txtConfirmarPassword);

        // 4. Contraseña Maestra del Responsable
        JLabel lblMaestra = new JLabel("Clave Maestra");
        lblMaestra.setHorizontalAlignment(SwingConstants.CENTER);
        lblMaestra.setForeground(colorAlerta);
        lblMaestra.setFont(new Font("SansSerif", Font.BOLD, 12));
        panelCampos.add(lblMaestra);

        txtPasswordMaestra = new JPasswordField();
        configurarCampoTexto(txtPasswordMaestra, colorFondoCampo, colorBordeCampo, colorBtnPrimario);
        panelCampos.add(txtPasswordMaestra);

        add(panelCampos, BorderLayout.CENTER);

        // Panel de Botones
        JPanel panelBotones = new JPanel();
        panelBotones.setBackground(colorFondo);
        panelBotones.setBorder(BorderFactory.createEmptyBorder(0, 10, 15, 10));

        btnVolver = new JButton("Volver");
        btnVolver.setHorizontalAlignment(SwingConstants.CENTER);
        btnVolver.setBackground(colorBtnSecundario);
        btnVolver.setForeground(colorTexto);
        btnVolver.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnVolver.setFocusPainted(false);
        btnVolver.setBorderPainted(false);
        btnVolver.setOpaque(true);
        btnVolver.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnVolver.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        panelBotones.add(btnVolver);

        btnRegistrar = new JButton("Registrar Controlador");
        btnRegistrar.setHorizontalAlignment(SwingConstants.CENTER);
        btnRegistrar.setBackground(colorBtnPrimario);
        btnRegistrar.setForeground(Color.WHITE);
        btnRegistrar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnRegistrar.setFocusPainted(false);
        btnRegistrar.setBorderPainted(false);
        btnRegistrar.setOpaque(true);
        btnRegistrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRegistrar.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        panelBotones.add(btnRegistrar);

        add(panelBotones, BorderLayout.SOUTH);

        // Eventos de botones
        btnRegistrar.addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                registrarNuevoControlador(aeropuerto);
            }
        });

        btnVolver.addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                new LoginControlador(aeropuerto).setVisible(true);
                dispose();
            }
        });

        // Navegación fluida con tecla ENTER
        txtUsuario.addActionListener(e -> txtPassword.requestFocusInWindow());
        txtPassword.addActionListener(e -> txtConfirmarPassword.requestFocusInWindow());
        txtConfirmarPassword.addActionListener(e -> txtPasswordMaestra.requestFocusInWindow());
        txtPasswordMaestra.addActionListener(e -> btnRegistrar.doClick());

        setVisible(true);
    }

    // Método auxiliar para mantener la estética oscura de los campos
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

    private void registrarNuevoControlador(Aeropuerto aeropuerto)
    {
        String usuario = txtUsuario.getText().trim();
        String pass = new String(txtPassword.getPassword());
        String confirmarPass = new String(txtConfirmarPassword.getPassword());
        String maestra = new String(txtPasswordMaestra.getPassword());

        // 1. Validar campos vacíos
        if (usuario.isEmpty()
                || pass.isEmpty()
                || confirmarPass.isEmpty()
                || maestra.isEmpty())
        {
            JOptionPane.showMessageDialog(this, "Por favor, rellene todos los campos.", "Campos incompletos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 2. Validar contraseña maestra del responsable
        if (!maestra.equals(PASSWORD_MAESTRA))
        {
            JOptionPane.showMessageDialog(this, "Contraseña maestra incorrecta. Autorización denegada.", "Error de Autorización", JOptionPane.ERROR_MESSAGE);
            txtPasswordMaestra.setText("");
            txtPasswordMaestra.requestFocusInWindow();
            return;
        }

        // 3. Validar que ambas contraseñas coincidan
        if (!pass.equals(confirmarPass))
        {
            JOptionPane.showMessageDialog(this, "Las contraseñas no coinciden.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
            txtPassword.setText("");
            txtConfirmarPassword.setText("");
            txtPassword.requestFocusInWindow();
            return;
        }

        // 4. Registrar en la Base de Datos
        if (GestorBD.registrarControlador(usuario, pass))
        {
            JOptionPane.showMessageDialog(this, "Controlador '"
                    + usuario
                    + "' registrado correctamente.", "Registro Exitoso", JOptionPane.INFORMATION_MESSAGE);
            new LoginControlador(aeropuerto).setVisible(true);
            dispose();
        }
        else
        {
            JOptionPane.showMessageDialog(this, "No se pudo registrar el usuario (es posible que el ID ya exista).", "Error de Registro", JOptionPane.ERROR_MESSAGE);
        }
    }
}