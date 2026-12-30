package techdesk;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import static techdesk.UiStyles.*;
import static techdesk.TicketData.*;

final class TicketDetailDialog {

    private TicketDetailDialog() {}

    private record Option(Long id,String label){public String toString(){return label;}}
    static Map<String,Object> show(
        JFrame frame,
        long id,
        Map<String,Object> data,
        List<Map<String,Object>> technicians,
        Map<String,Object> user
    ){
        Map<String,Object> t=Json.obj(data.get("ticket"));List<Map<String,Object>> log=Json.objects(data.get("history"));String role=text(user,"role"),current=text(t,"status");long uid=number(user.get("id"));
        Long tech=t.get("technician_id")==null?null:number(t.get("technician_id"));
        boolean editable=!role.equals("requester")&&!current.equals("Cerrada")&&(role.equals("admin")||tech==null||tech==uid);
        JPanel p=vertical(Color.WHITE);p.setBorder(new EmptyBorder(5,5,5,5));p.setPreferredSize(new Dimension(480,editable?510:390));
        JLabel title=label(text(t,"title"),16,true);title.setAlignmentX(Component.LEFT_ALIGNMENT);p.add(title);p.add(Box.createVerticalStrut(4));
        JLabel meta=muted(text(t,"requester_name")+" | "+text(t,"category")+" | "+text(t,"location"));meta.setAlignmentX(Component.LEFT_ALIGNMENT);p.add(meta);p.add(Box.createVerticalStrut(8));
        JTextArea description=area(text(t,"description"),3);description.setEditable(false);JScrollPane ds=new JScrollPane(description);ds.setAlignmentX(Component.LEFT_ALIGNMENT);p.add(ds);p.add(Box.createVerticalStrut(10));
        JComboBox<String> status=new JComboBox<>(switch(current){case "Abierta"->new String[]{"Abierta","En proceso","Cerrada"};case "En proceso"->new String[]{"En proceso","Abierta","Resuelta"};case "Resuelta"->new String[]{"Resuelta","En proceso","Cerrada"};default->new String[]{"Cerrada"};});
        JComboBox<String> priority=new JComboBox<>(PRIORITIES);priority.setSelectedItem(text(t,"priority"));List<Option> opts=new ArrayList<>();opts.add(new Option(null,"Sin asignar"));for(var technician:technicians){long tid=number(technician.get("id"));if(role.equals("admin")||tid==uid)opts.add(new Option(tid,text(technician,"name")));}
        JComboBox<Option> assignee=new JComboBox<>(opts.toArray(new Option[0]));for(int i=0;i<opts.size();i++)if(Objects.equals(opts.get(i).id(),tech))assignee.setSelectedIndex(i);
        JTextArea note=area("",2);
        if(editable){JPanel fields=panel(new GridLayout(1,3,8,0),Color.WHITE);for(var item:List.of(status,priority,assignee)){JPanel cell=vertical(Color.WHITE);String fieldName=item==status?"Estado":item==priority?"Prioridad":"Técnico";addField(cell,fieldName,item);fields.add(cell);}fields.setAlignmentX(Component.LEFT_ALIGNMENT);p.add(fields);addField(p,"Nota de seguimiento",new JScrollPane(note));}
        else {JLabel read=muted("Estado: "+current+" | Prioridad: "+text(t,"priority")+" | Técnico: "+(t.get("technician_name")==null?"Sin asignar":text(t,"technician_name")));read.setAlignmentX(Component.LEFT_ALIGNMENT);p.add(read);p.add(Box.createVerticalStrut(8));}
        JLabel history=label("Historial de actividad",13,true);history.setAlignmentX(Component.LEFT_ALIGNMENT);p.add(history);StringBuilder logText=new StringBuilder();for(var h:log)logText.append(text(h,"event")).append("\n").append(text(h,"actor_name")).append(" · ").append(text(h,"created_at")).append("\n\n");JTextArea logArea=area(logText.toString(),5);logArea.setEditable(false);logArea.setCaretPosition(0);JScrollPane historyScroll=new JScrollPane(logArea);historyScroll.setAlignmentX(Component.LEFT_ALIGNMENT);p.add(historyScroll);
        Object[] buttons=editable?new String[]{"Guardar cambios","Cerrar"}:new String[]{"Cerrar"};int answer=JOptionPane.showOptionDialog(frame,p,"Solicitud TD-"+String.format("%04d",id),JOptionPane.DEFAULT_OPTION,JOptionPane.PLAIN_MESSAGE,null,buttons,buttons[0]);
        if(editable&&answer==0){Map<String,Object> payload=new LinkedHashMap<>();payload.put("status",status.getSelectedItem());payload.put("priority",priority.getSelectedItem());payload.put("technician_id",((Option)assignee.getSelectedItem()).id());payload.put("note",note.getText());return payload;}
        return null;
    }
}
