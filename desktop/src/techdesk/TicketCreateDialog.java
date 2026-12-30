package techdesk;

import javax.swing.*;
import java.awt.*;
import java.util.Map;
import static techdesk.UiStyles.*;
import static techdesk.TicketData.*;

final class TicketCreateDialog {

    private TicketCreateDialog() {}

    static Map<String,Object> show(JFrame frame){
        JPanel p=vertical(Color.WHITE);JTextField title=new JTextField(),location=new JTextField();JTextArea desc=area("",4);JComboBox<String> category=new JComboBox<>(CATEGORIES),priority=new JComboBox<>(PRIORITIES);priority.setSelectedItem("Media");addField(p,"Asunto",title);addField(p,"Descripción",new JScrollPane(desc));addField(p,"Categoría",category);addField(p,"Prioridad",priority);addField(p,"Ubicación",location);
        if(JOptionPane.showConfirmDialog(frame,p,"Nueva solicitud",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)==JOptionPane.OK_OPTION){
            var payload=Map.of("title",title.getText(),"description",desc.getText(),"category",category.getSelectedItem(),"priority",priority.getSelectedItem(),"location",location.getText());return payload;
        }
        return null;
    }
}
