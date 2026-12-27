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
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import db.GestorBD;
import domain.Configuracion;
import logger.Log;

public class DialogoRegistro extends JDialog
{
	private static final long serialVersionUID = 1L;

	private JFrame padre;
	private JTextField txtUsuario;
	private JPasswordField txtPassword;
	private JPasswordField txtPassword2;
	private JPasswordField txtMaestra;
	private JLabel lblError;
	private JButton btnCrear;
	private JButton btnCancelar;
	private boolean creado = false;

	// Muestra el diálogo y devuelve true si se creó el usuario
	public static boolean pedirRegistro(JFrame padre)
	{
		DialogoRegistro dialogo = new DialogoRegistro(padre);
		dialogo.setVisible(true);
		return dialogo.creado;
	}

	private DialogoRegistro(JFrame padre)
	{
		super(padre, "Crear controlador aéreo", true);
		this.padre = padre;

		JPanel panelFormulario = new JPanel(new GridLayout(4, 2, 10, 10));
		panelFormulario.setBorder(new EmptyBorder(20, 20, 10, 20));
		txtUsuario = new JTextField(15);
		txtPassword = new JPasswordField(15);
		txtPassword2 = new JPasswordField(15);
		txtMaestra = new JPasswordField(15);
		panelFormulario.add(new JLabel("Usuario:"));
		panelFormulario.add(txtUsuario);
		panelFormulario.add(new JLabel("Contraseña:"));
		panelFormulario.add(txtPassword);
		panelFormulario.add(new JLabel("Repetir contraseña:"));
		panelFormulario.add(txtPassword2);
		panelFormulario.add(new JLabel("Clave maestra:"));
		panelFormulario.add(txtMaestra);

		lblError = new JLabel(" ");
		lblError.setForeground(Color.RED);
		lblError.setHorizontalAlignment(JLabel.CENTER);

		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
		btnCancelar = new JButton("Cancelar");
		btnCrear = new JButton("Crear");
		panelBotones.add(btnCancelar);
		panelBotones.add(btnCrear);

		JPanel panelSur = new JPanel(new BorderLayout());
		panelSur.add(lblError, BorderLayout.NORTH);
		panelSur.add(panelBotones, BorderLayout.SOUTH);

		setLayout(new BorderLayout());
		add(panelFormulario, BorderLayout.CENTER);
		add(panelSur, BorderLayout.SOUTH);

		btnCrear.addActionListener(new ActionListener()
		{
			@Override
			public void actionPerformed(ActionEvent e)
			{
				intentarCrear();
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
				btnCrear.doClick();
			}
		});
		
		setResizable(false);
		pack();
		setLocationRelativeTo(padre);
	}

	private void intentarCrear()
	{
		String u = txtUsuario.getText().trim();
		String p1 = new String(txtPassword.getPassword());
		String p2 = new String(txtPassword2.getPassword());
		String maestra = new String(txtMaestra.getPassword());
		String claveReal = Configuracion.getClaveMaestra();

		if (u.isEmpty() || p1.isEmpty() || p2.isEmpty() || maestra.isEmpty())
		{
			lblError.setText("Rellena todos los campos");
		}
		else if (claveReal == null || claveReal.isEmpty())
		{
			// Sin configuración, nunca se permite el alta
			lblError.setText("Registro no disponible: falta config.properties");
		}
		else if (!maestra.equals(claveReal))
		{
			Log.LOG.warning("Clave maestra incorrecta al registrar: " + u);
			lblError.setText("Clave maestra incorrecta");
			txtMaestra.setText("");
		}
		else if (p1.length() < 4)
		{
			lblError.setText("La contraseña debe tener al menos 4 caracteres");
		}
		else if (!p1.equals(p2))
		{
			lblError.setText("Las contraseñas no coinciden");
		}
		else if (GestorBD.registrarControlador(u, p1))
		{
			creado = true;
			Log.LOG.info("Usuario creado: " + u);
			JOptionPane.showMessageDialog(padre,
					"Controlador '" + u + "' creado correctamente",
					"Registro", JOptionPane.INFORMATION_MESSAGE);
			dispose();	
		}
		else
		{
			lblError.setText("No se pudo crear (¿el usuario ya existe?)");
		}
	}
}