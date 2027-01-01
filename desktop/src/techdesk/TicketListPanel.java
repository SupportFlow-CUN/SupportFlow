package techdesk;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import static techdesk.UiStyles.*;
import static techdesk.TicketData.*;

final class TicketListPanel extends JPanel {

    private final JButton logout=button("Cerrar sesión",false), refresh=button("Actualizar",false), details=button("Ver detalle",true), create=button("+ Nueva solicitud",false);
    private final JLabel account=label("",14,true), notice=label(" ",13,false), count=label("0 solicitudes",21,true);
    private final JTextField search=new JTextField(18);
    private final JComboBox<String> filter=new JComboBox<>(new String[]{"Todos los estados","Abierta","En proceso","Resuelta","Cerrada"});
    private final DefaultTableModel model=new DefaultTableModel(new String[]{"Código","Asunto","Ubicación","Prioridad","Estado","Técnico"},0){public boolean isCellEditable(int r,int c){return false;}};
    private final JTable table=new JTable(model);
    private final List<Map<String,Object>> visible=new ArrayList<>();
    private List<Map<String,Object>> tickets=List.of();
    TicketListPanel(Runnable onLogout, Runnable onRefresh, Runnable onCreate, Runnable onDetail){
        super(new BorderLayout(0,0));setBackground(BG);
        JPanel top=panel(new BorderLayout(10,0),DARK);top.setBorder(new EmptyBorder(18,24,18,24));
        JLabel brand=label("SF  SupportFlow  |  Escritorio",21,true);brand.setForeground(Color.WHITE);account.setForeground(Color.WHITE);top.add(brand,BorderLayout.WEST);
        JPanel right=panel(new FlowLayout(FlowLayout.RIGHT,12,0),DARK);right.add(account);right.add(logout);top.add(right,BorderLayout.EAST);add(top,BorderLayout.NORTH);
        JPanel body=panel(new BorderLayout(0,15),BG);body.setBorder(new EmptyBorder(24,24,16,24));
        JPanel heading=panel(new BorderLayout(),BG);JPanel titles=vertical(BG);titles.add(count);titles.add(muted("Gestión y seguimiento de solicitudes"));heading.add(titles,BorderLayout.WEST);
        JPanel actions=panel(new FlowLayout(FlowLayout.RIGHT,9,0),BG);actions.add(create);actions.add(refresh);heading.add(actions,BorderLayout.EAST);
        JPanel north=vertical(BG);north.add(heading);north.add(Box.createVerticalStrut(17));JPanel controls=flow();controls.add(muted("Buscar"));controls.add(search);controls.add(filter);north.add(controls);body.add(north,BorderLayout.NORTH);
        table.setFont(new Font(Font.SANS_SERIF,Font.PLAIN,13));table.setRowHeight(34);table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);table.setGridColor(BORDER);table.setShowVerticalLines(false);table.setFillsViewportHeight(true);table.setSelectionBackground(new Color(224,241,236));table.setSelectionForeground(INK);
        table.getTableHeader().setFont(new Font(Font.SANS_SERIF,Font.BOLD,12));table.getTableHeader().setBackground(new Color(232,239,241));
        table.setDefaultRenderer(Object.class,new DefaultTableCellRenderer(){public Component getTableCellRendererComponent(JTable t,Object v,boolean s,boolean f,int row,int col){super.getTableCellRendererComponent(t,v,s,f,row,col);putClientProperty("html.disable",true);setBorder(new EmptyBorder(3,9,3,9));if(!s)setBackground(row%2==0?Color.WHITE:new Color(249,251,252));setForeground(INK);if(col==4&&!s){setForeground("Resuelta".equals(v)||"Cerrada".equals(v)?TEAL:MUTED);}return this;}});
        int[] widths={78,280,140,100,110,170};for(int i=0;i<widths.length;i++)table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        JScrollPane scroll=new JScrollPane(table);scroll.setBorder(new LineBorder(BORDER));body.add(scroll,BorderLayout.CENTER);
        JPanel bottom=panel(new BorderLayout(),BG);notice.setForeground(MUTED);bottom.add(notice,BorderLayout.CENTER);bottom.add(details,BorderLayout.EAST);body.add(bottom,BorderLayout.SOUTH);add(body,BorderLayout.CENTER);
        search.getDocument().addDocumentListener(new DocumentListener(){public void changedUpdate(DocumentEvent e){render();}public void insertUpdate(DocumentEvent e){render();}public void removeUpdate(DocumentEvent e){render();}});
        filter.addActionListener(e->render());refresh.addActionListener(e->onRefresh.run());create.addActionListener(e->onCreate.run());details.addActionListener(e->onDetail.run());
        table.addMouseListener(new MouseAdapter(){public void mouseClicked(MouseEvent e){if(e.getClickCount()==2&&table.getSelectedRow()>=0)onDetail.run();}});
        logout.addActionListener(e->onLogout.run());
    }
    private void render(){
        String q=search.getText().toLowerCase(Locale.ROOT).strip(),state=Objects.toString(filter.getSelectedItem(),"Todos los estados");model.setRowCount(0);visible.clear();
        for(var t:tickets){String hay=(text(t,"title")+" "+text(t,"location")+" "+text(t,"category")+" "+number(t.get("id"))).toLowerCase(Locale.ROOT);
            if(!hay.contains(q)||(!"Todos los estados".equals(state)&&!state.equals(text(t,"status"))))continue;
            visible.add(t);model.addRow(new Object[]{"TD-"+String.format("%04d",number(t.get("id"))),text(t,"title"),text(t,"location"),text(t,"priority"),text(t,"status"),t.get("technician_name")==null?"Sin asignar":text(t,"technician_name")});
        }count.setText(visible.size()+" solicitudes");
    }

    void setTickets(List<Map<String,Object>> items) {
        tickets = items;
        render();
    }

    void setAccount(String value) {
        account.setText(value);
    }

    void setNotice(String value) {
        notice.setText(value);
    }

    void setActionsEnabled(boolean enabled) {
        for (JButton b : List.of(refresh, details, create, logout)) {
            b.setEnabled(enabled);
        }
    }

    Long selectedTicketId() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= visible.size()) {
            return null;
        }
        return number(visible.get(row).get("id"));
    }
}
