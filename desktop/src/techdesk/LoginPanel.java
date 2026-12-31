package techdesk;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import static techdesk.UiStyles.*;

final class LoginPanel extends JPanel {

    private final JTextField server =
        new JTextField("http://localhost:3000", 24);
    private final JTextField email = new JTextField(24);
    private final JPasswordField password = new JPasswordField(24);
    private final JButton login = button("Ingresar", true);

    LoginPanel(Runnable onSignIn){
        super(new GridBagLayout());setBackground(BG);
        JPanel box=vertical(Color.WHITE);box.setBorder(new CompoundBorder(new LineBorder(BORDER),new EmptyBorder(28,36,32,36)));box.setPreferredSize(new Dimension(440,440));
        JLabel brand=label("SF  SupportFlow",26,true);brand.setForeground(TEAL);brand.setAlignmentX(Component.LEFT_ALIGNMENT);box.add(brand);box.add(Box.createVerticalStrut(8));
        JLabel title=label("Mesa de servicio · Escritorio",17,true);title.setAlignmentX(Component.LEFT_ALIGNMENT);box.add(title);box.add(Box.createVerticalStrut(22));
        addField(box,"Dirección del servidor",server);addField(box,"Correo electrónico",email);addField(box,"Contraseña",password);
        login.setAlignmentX(Component.LEFT_ALIGNMENT);login.setMaximumSize(new Dimension(Integer.MAX_VALUE,38));box.add(login);box.add(Box.createVerticalStrut(9));
        JButton example=button("Usar cuenta de técnico de prueba",false);example.setAlignmentX(Component.LEFT_ALIGNMENT);example.addActionListener(x->{email.setText("tecnico@techdesk.test");password.setText("DemoTec123");});box.add(example);
        login.addActionListener(e->onSignIn.run());password.addActionListener(e->onSignIn.run());add(box);
    }

    String serverAddress() {
        return server.getText();
    }

    String emailAddress() {
        return email.getText();
    }

    String passwordText() {
        return new String(password.getPassword());
    }

    void clearPassword() {
        password.setText("");
    }

    void setLoginEnabled(boolean enabled) {
        login.setEnabled(enabled);
    }
}
