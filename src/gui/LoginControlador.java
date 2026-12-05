package gui;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

import javax.swing.*;

import db.GestorBD;
import domain.Aeropuerto;
public class LoginControlador extends JFrame {
    private static final long serialVersionUID = 1L;
    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JButton btnLogin;
//login para verificar que el usuario tiene credenciales de controlador aéreo
    public LoginControlador(Aeropuerto aeropuerto) {
        setTitle("Login - Controlador Aéreo");
        setSize(350, 180);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        ImageIcon imagen = new ImageIcon(getClass().getResource("/recursos/logo.png"));
		setIconImage(imagen.getImage());

		Color colorFondo = new Color(235, 241, 248);
        getContentPane().setBackground(colorFondo);
		
        JPanel panelCampos = new JPanel(new GridLayout(2, 2, 10, 10));
        panelCampos.setBackground(colorFondo);
        
        JLabel lblUsuario = new JLabel("Usuario / ID");
        lblUsuario.setHorizontalAlignment(SwingConstants.CENTER);
        panelCampos.add(lblUsuario);

        txtUsuario = new JTextField();
        txtUsuario.setHorizontalAlignment(SwingConstants.CENTER);
        panelCampos.add(txtUsuario);

        JLabel lblPassword = new JLabel("Contraseña");
        lblPassword.setHorizontalAlignment(SwingConstants.CENTER);
        panelCampos.add(lblPassword);

        txtPassword = new JPasswordField();
        txtPassword.setHorizontalAlignment(JTextField.CENTER);
        panelCampos.add(txtPassword);
        
        //Mejora visual
        lblUsuario.setForeground(new Color(20, 45, 80));
        lblPassword.setForeground(new Color(20, 45, 80));
        
        txtUsuario.setBackground(Color.WHITE);
        txtUsuario.setForeground(new Color(20, 45, 80));
        txtPassword.setBackground(Color.WHITE);
        txtPassword.setForeground(new Color(20, 45, 80));
        
        txtUsuario.setHorizontalAlignment(JTextField.CENTER);
        txtPassword.setHorizontalAlignment(JTextField.CENTER);

        txtUsuario.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        txtPassword.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        
        panelCampos.setBorder(
        	    BorderFactory.createEmptyBorder(10, 10, 10, 10)
        	);
        
        add(panelCampos, BorderLayout.CENTER);

        JPanel panelBotones = new JPanel();
        panelBotones.setBackground(colorFondo);

        btnLogin = new JButton("Acceder");
        btnLogin.setHorizontalAlignment(SwingConstants.CENTER);
        btnLogin.setBackground(new Color(20, 75, 140));
        btnLogin.setForeground(Color.WHITE);
        panelBotones.add(btnLogin);
        
        JButton btnRegUsu = new JButton("Nuevo Usuario");
        btnRegUsu.setHorizontalAlignment(SwingConstants.CENTER);
        btnRegUsu.setBackground(new Color(20, 75, 140));
        btnRegUsu.setForeground(Color.WHITE);
        panelBotones.add(btnRegUsu);
        
        add(panelBotones, BorderLayout.SOUTH);
        

        
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
            	comprobarCredenciales(aeropuerto);
            }
        });
        
        btnRegUsu.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
            	new RegistroControlador(aeropuerto);
            }
        });
        
        
        //Ajustar funcionalidad ENTER para necesidades del panel
        
        txtUsuario.addActionListener(e -> {
            txtPassword.requestFocusInWindow();
        });

        txtPassword.addActionListener(e -> {
            btnLogin.doClick();
        });

    }
    private void comprobarCredenciales (Aeropuerto aeropuerto) {

        String usuario = txtUsuario.getText().trim();
        String pass = new String(txtPassword.getPassword());
        if (GestorBD.comprobarLogin(usuario, pass)) {
        	new VentanaControlador(aeropuerto);
            dispose();
        } else {
            JOptionPane.showMessageDialog(LoginControlador.this, "Usuario o contraseña incorrectos", "Error de Login", JOptionPane.ERROR_MESSAGE);
        }
    
    }
    
    

}