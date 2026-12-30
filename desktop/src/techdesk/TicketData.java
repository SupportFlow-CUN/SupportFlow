package techdesk;

import java.util.Map;
import java.util.Objects;

final class TicketData {
    private TicketData() {}

    static final String[] PRIORITIES={"Baja","Media","Alta","Crítica"}, CATEGORIES={"Hardware","Software","Redes","Cuentas y accesos","Otros"};
    static String text(Map<String,Object> m,String key){return Objects.toString(m.get(key),"");}
    static long number(Object value){return ((Number)value).longValue();}
}
