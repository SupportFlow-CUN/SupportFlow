package techdesk;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

final class UiStyles {
    private UiStyles() {}

    static final Color TEAL=new Color(23,109,104), DARK=new Color(25,60,61), BG=new Color(245,247,249), MUTED=new Color(94,111,121), BORDER=new Color(225,231,234), INK=new Color(29,41,54);
    static JLabel label(String text,int size,boolean bold){JLabel l=new JLabel(text);l.putClientProperty("html.disable",true);l.setFont(new Font(Font.SANS_SERIF,bold?Font.BOLD:Font.PLAIN,size));l.setForeground(INK);return l;}
    static JButton button(String text,boolean primary){JButton b=new JButton(text);b.setFont(new Font(Font.SANS_SERIF,Font.BOLD,13));b.setBackground(primary?TEAL:Color.WHITE);b.setForeground(primary?Color.WHITE:DARK);b.setFocusPainted(false);b.setOpaque(true);b.setBorder(new CompoundBorder(new LineBorder(primary?TEAL:BORDER,1,true),new EmptyBorder(9,14,9,14)));return b;}
    static JPanel panel(LayoutManager layout,Color color){JPanel p=new JPanel(layout);p.setBackground(color);return p;}
    static JPanel vertical(Color color){JPanel p=panel(new BorderLayout(),color);p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));return p;}
    static JPanel flow(){return panel(new FlowLayout(FlowLayout.LEFT,9,0),BG);}
    static JLabel muted(String value){JLabel l=label(value,13,false);l.setForeground(MUTED);return l;}
    static void addField(JPanel p,String title,JComponent input){JLabel l=label(title,12,true);l.setAlignmentX(Component.LEFT_ALIGNMENT);input.setAlignmentX(Component.LEFT_ALIGNMENT);if(input instanceof JTextField||input instanceof JComboBox)input.setMaximumSize(new Dimension(Integer.MAX_VALUE,32));p.add(l);p.add(Box.createVerticalStrut(5));p.add(input);p.add(Box.createVerticalStrut(12));}
    static JTextArea area(String text,int rows){JTextArea a=new JTextArea(text,rows,40);a.setFont(new Font(Font.SANS_SERIF,Font.PLAIN,13));a.setLineWrap(true);a.setWrapStyleWord(true);return a;}
}
