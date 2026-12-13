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

public class DialogoLogin extends JDialog
{

	private static final long serialVersionUID = 1L;

	private JTextField txtUsuario;
	private JPasswordField txtPassword;
	private JLabel lblError;
	private JButton btnAceptar;
	private JButton btnCancelar;

	private boolean aceptado = false;
	private String usuario = "";
	private String password = "";

	public DialogoLogin(JFrame padre)
	{
		super(padre, "Iniciar sesión", true); 

		// Panel del formulario
		JPanel panelFormulario = new JPanel();
		panelFormulario.setLayout(new GridLayout(2, 2, 10, 10));
		panelFormulario.setBorder(new EmptyBorder(20, 20, 10, 20));

		JLabel lblUsuario = new JLabel("Usuario:");
		txtUsuario = new JTextField(15);
		JLabel lblPassword = new JLabel("Contraseña:");
		txtPassword = new JPasswordField(15);

		panelFormulario.add(lblUsuario);
		panelFormulario.add(txtUsuario);
		panelFormulario.add(lblPassword);
		panelFormulario.add(txtPassword);

		lblError = new JLabel(" ");
		lblError.setForeground(Color.RED);
		lblError.setHorizontalAlignment(JLabel.CENTER);

		// Panel de botones
		JPanel panelBotones = new JPanel();
		panelBotones.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 10));

		btnAceptar = new JButton("Aceptar");
		btnCancelar = new JButton("Cancelar");
		panelBotones.add(btnCancelar);
		panelBotones.add(btnAceptar);

		
		// Panel inferior: error + botones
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
				String p = new String(txtPassword.getPassword());

				if (u.isEmpty())
				{
					lblError.setText("Escribe el usuario");
				}
				else if (p.isEmpty())
				{
					lblError.setText("Escribe la contraseña");
				}
				else
				{
					usuario = u;
					password = p;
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
