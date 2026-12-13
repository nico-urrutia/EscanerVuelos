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

public class DialogoRegistro extends JDialog
{

	private static final long serialVersionUID = 1L;

	private JTextField txtUsuario;
	private JPasswordField txtPassword;
	private JPasswordField txtPassword2;
	private JLabel lblError;
	private JButton btnAceptar;
	private JButton btnCancelar;

	private boolean aceptado = false;
	private String usuario = "";
	private String password = "";

	public DialogoRegistro(JFrame padre)
	{
		super(padre, "Crear usuario", true);

		JPanel panelFormulario = new JPanel();
		panelFormulario.setLayout(new GridLayout(3, 2, 10, 10));
		panelFormulario.setBorder(new EmptyBorder(20, 20, 10, 20));

		JLabel lblUsuario = new JLabel("Usuario:");
		txtUsuario = new JTextField(15);
		JLabel lblPassword = new JLabel("Contraseña:");
		txtPassword = new JPasswordField(15);
		JLabel lblPassword2 = new JLabel("Repetir contraseña:");
		txtPassword2 = new JPasswordField(15);

		panelFormulario.add(lblUsuario);
		panelFormulario.add(txtUsuario);
		panelFormulario.add(lblPassword);
		panelFormulario.add(txtPassword);
		panelFormulario.add(lblPassword2);
		panelFormulario.add(txtPassword2);

		lblError = new JLabel(" ");
		lblError.setForeground(Color.RED);
		lblError.setHorizontalAlignment(JLabel.CENTER);

		JPanel panelBotones = new JPanel();
		panelBotones.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 10));

		btnAceptar = new JButton("Crear");
		btnCancelar = new JButton("Cancelar");
		panelBotones.add(btnCancelar);
		panelBotones.add(btnAceptar);

		JPanel panelSur = new JPanel();
		panelSur.setLayout(new BorderLayout());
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
				String p1 = new String(txtPassword.getPassword());
				String p2 = new String(txtPassword2.getPassword());

				if (u.isEmpty())
				{
					lblError.setText("Escribe el usuario");
				}
				else if (p1.isEmpty())
				{
					lblError.setText("Escribe la contraseña");
				}
				else if (p1.length() < 4)
				{
					lblError.setText("La contraseña debe tener al menos 4 caracteres");
				}
				else if (!p1.equals(p2))
				{
					lblError.setText("Las contraseñas no coinciden");
				}
				else
				{
					usuario = u;
					password = p1;
					aceptado = true;
					dispose();
				}
			}
		});

		btnCancelar.addActionListener(new ActionListener()
		{
			@Override
			public void actionPerformed(ActionEvent e)
			{
				aceptado = false;
				dispose();
			}
		});

		getRootPane().setDefaultButton(btnAceptar);

		setResizable(false);
		pack();
		setLocationRelativeTo(padre);
	}

	public boolean isAceptado()
	{
		return aceptado;
	}

	public String getUsuario()
	{
		return usuario;
	}

	public String getPassword()
	{
		return password;
	}
}