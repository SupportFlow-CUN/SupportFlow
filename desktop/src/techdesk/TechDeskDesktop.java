package techdesk;

import static techdesk.UiStyles.*;
import static techdesk.TicketData.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public final class TechDeskDesktop {
    private final JFrame frame=new JFrame("SupportFlow – Escritorio");
    private final CardLayout cards=new CardLayout();
    private final JPanel root=new JPanel(cards);
    private final LoginPanel loginPanel=new LoginPanel(this::signIn);
    private final TicketListPanel listPanel=new TicketListPanel(this::signOut,this::load,this::createTicket,this::openDetail);
    private ApiClient api;
    private Map<String,Object> user;
    private boolean busy;
    public static void main(String[] args){SwingUtilities.invokeLater(()->{try{UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());}catch(Exception ignored){}new TechDeskDesktop().show();});}
    private void show(){
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);frame.setMinimumSize(new Dimension(740,540));frame.setSize(1080,680);frame.setLocationRelativeTo(null);
        root.add(loginPanel,"login");root.add(listPanel,"main");frame.setContentPane(root);cards.show(root,"login");frame.setVisible(true);
    }
    private void signOut(){
        run(()->{api.logout();return null;},x->{
            user=null;
            listPanel.setTickets(List.of());
            cards.show(root,"login");
            loginPanel.clearPassword();
        });
    }

    private <T> void run(Callable<T> work,Consumer<T> success){
        if(busy)return;busy=true;loginPanel.setLoginEnabled(false);listPanel.setActionsEnabled(false);listPanel.setNotice("Conectando con el servidor…");frame.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new SwingWorker<T,Void>(){protected T doInBackground() throws Exception{return work.call();}protected void done(){busy=false;loginPanel.setLoginEnabled(true);listPanel.setActionsEnabled(true);frame.setCursor(Cursor.getDefaultCursor());listPanel.setNotice(" ");try{success.accept(get());}catch(Exception e){Throwable cause=e.getCause()!=null?e.getCause():e;String msg=Objects.toString(cause.getMessage(),"No se pudo conectar. Verifica que el servidor esté activo.");JOptionPane.showMessageDialog(frame,msg,"SupportFlow",JOptionPane.WARNING_MESSAGE);}}}.execute();
    }
    private void signIn(){
        String address=loginPanel.serverAddress(),mail=loginPanel.emailAddress(),secret=loginPanel.passwordText();
        run(()->{ApiClient candidate=new ApiClient(address);Map<String,Object> profile=candidate.login(mail,secret);return new Session(candidate,profile);},s->{api=s.api();user=s.profile();String role=switch(text(user,"role")){case "admin"->"Administrador";case "technician"->"Técnico";default->"Solicitante";};listPanel.setAccount(text(user,"name")+" · "+role);loginPanel.clearPassword();cards.show(root,"main");load();});
    }
    private record Session(ApiClient api,Map<String,Object> profile){}
    private void load(){run(()->api.tickets(),list->{listPanel.setTickets(list);listPanel.setNotice("Solicitudes sincronizadas con el servidor.");});}
    private void createTicket(){
        if(user==null)return;

        Map<String,Object> payload = TicketCreateDialog.show(frame);

        if(payload != null){
            run(()->api.create(payload),t->{
                listPanel.setNotice("Solicitud registrada.");
                load();
            });
        }
    }

    private record Detail(Map<String,Object> data,List<Map<String,Object>> techs){}
    private void openDetail(){
        Long id=listPanel.selectedTicketId();
        if(id==null){
            JOptionPane.showMessageDialog(frame,"Selecciona primero una solicitud.");
            return;
        }
        run(()->new Detail(api.detail(id),text(user,"role").equals("requester")?List.of():api.technicians()),d->detailDialog(id,d));
    }
    private void detailDialog(long id,Detail d){
        Map<String,Object> payload = TicketDetailDialog.show(
            frame, id, d.data(), d.techs(), user
        );

        if (payload != null) {
            run(()->api.update(id,payload),r->{load();});
        }
    }

}
