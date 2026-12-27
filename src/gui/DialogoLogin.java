package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import db.GestorBD;
import domain.SesionUsuario;
import logger.Log;

public class DialogoLogin extends JDialog
{
	private static final long serialVersionUID = 1L;

	private JFrame padre;
	private JTextField txtUsuario;
	private JPasswordField txtPassword;
	private JLabel lblError;
	private JButton btnAceptar;
	private JButton btnCancelar;
	private JButton btnNuevo;
	private boolean aceptado = false;

	// Muestra el diálogo y devuelve true si el login fue correcto
	public static boolean pedirLogin(JFrame padre)
	{
		DialogoLogin dialogo = new DialogoLogin(padre);
		dialogo.setVisible(true); // modal: espera aquí hasta que se cierre
		return dialogo.aceptado;
	}

	private DialogoLogin(JFrame padre)
	{
		super(padre, "Iniciar sesión", true);
		this.padre = padre;

		JPanel panelFormulario = new JPanel(new GridLayout(2, 2, 10, 10));
		panelFormulario.setBorder(new EmptyBorder(20, 20, 10, 20));
		txtUsuario = new JTextField(15);
		txtPassword = new JPasswordField(15);
		panelFormulario.add(new JLabel("Usuario:"));
		panelFormulario.add(txtUsuario);
		panelFormulario.add(new JLabel("Contraseña:"));
		panelFormulario.add(txtPassword);

		lblError = new JLabel(" ");
		lblError.setForeground(Color.RED);
		lblError.setHorizontalAlignment(JLabel.CENTER);

		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
		btnNuevo = new JButton("Crear usuario");
		btnCancelar = new JButton("Cancelar");
		btnAceptar = new JButton("Acceder");
		panelBotones.add(btnNuevo);
		panelBotones.add(btnCancelar);
		panelBotones.add(btnAceptar);

		JPanel panelSur = new JPanel(new BorderLayout());
		panelSur.add(lblError, BorderLayout.NORTH);
		panelSur.add(panelBotones, BorderLayout.SOUTH);

		setLayout(new BorderLayout());
		add(panelFormulario, BorderLayout.CENTER);
		add(panelSur, BorderLayout.SOUTH);

		btnAceptar.addActionListener(new ActionListener()
		{
			@Override
			public void actionPerformed(ActionEvent e)
			{
				String u = txtUsuario.getText().trim();
				String p = new String(txtPassword.getPassword());

				if (u.isEmpty() || p.isEmpty())
				{
					lblError.setText("Rellena usuario y contraseña");
				}
				else if (GestorBD.comprobarLogin(u, p))
				{
					SesionUsuario.iniciar(u, SesionUsuario.Rol.CONTROLADOR);
					SesionUsuario.setUltimoAeropuerto(GestorBD.obtenerUltimoAeropuerto(u));
					System.out.println("Último aeropuerto: " + SesionUsuario.getUltimoAeropuerto());
					Log.LOG.info("Sesión iniciada: " + u);
					aceptado = true;
					dispose();
				}
				else
				{
					Log.LOG.warning("Login incorrecto: " + u);	
					lblError.setText("Usuario o contraseña incorrectos");
					txtPassword.setText("");
					txtPassword.requestFocusInWindow();
				}
			}
		});

		btnCancelar.addActionListener(new ActionListener()
		{
			@Override
			public void actionPerformed(ActionEvent e)
			{
				dispose();
			}
		});

		btnNuevo.addActionListener(new ActionListener()
		{
			@Override
			public void actionPerformed(ActionEvent e)
			{
				DialogoRegistro.pedirRegistro(DialogoLogin.this.padre);
			}
		});

		txtUsuario.addActionListener(new ActionListener()
		{
			@Override
			public void actionPerformed(ActionEvent e)
			{
				txtPassword.requestFocusInWindow();
			}
		});

		txtPassword.addActionListener(new ActionListener()
		{
			@Override
			public void actionPerformed(ActionEvent e)
			{
				btnAceptar.doClick();
			}
		});
		
		setResizable(false);
		pack();
		setLocationRelativeTo(padre);
	}
}