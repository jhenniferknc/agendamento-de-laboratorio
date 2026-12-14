package ifpb.edu.br.main.view;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.Date;

public final class Formatos {
    public static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter DATA_CURTA = DateTimeFormatter.ofPattern("dd/MM");
    public static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
    public static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");

    private static final String[] DIAS = {"Segunda-feira", "Terça-feira", "Quarta-feira", "Quinta-feira",
            "Sexta-feira", "Sábado", "Domingo"};
    private static final String[] DIAS_CURTOS = {"Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom"};
    private static final String[] MESES = {"janeiro", "fevereiro", "março", "abril", "maio", "junho", "julho",
            "agosto", "setembro", "outubro", "novembro", "dezembro"};

    private Formatos() {
    }

    public static String diaDaSemana(LocalDate data) {
        return DIAS[data.getDayOfWeek().getValue() - 1];
    }

    public static String diaCurto(LocalDate data) {
        return DIAS_CURTOS[data.getDayOfWeek().getValue() - 1];
    }

    public static String dataCompleta(LocalDate data) {
        return diaDaSemana(data) + ", " + DATA.format(data);
    }

    public static String periodo(LocalDate inicio, LocalDate fim) {
        String mesFim = MESES[fim.getMonthValue() - 1];
        if (inicio.getYear() != fim.getYear()) {
            return inicio.getDayOfMonth() + " de " + MESES[inicio.getMonthValue() - 1] + " de " + inicio.getYear()
                    + " a " + fim.getDayOfMonth() + " de " + mesFim + " de " + fim.getYear();
        }
        if (inicio.getMonth() != fim.getMonth()) {
            return inicio.getDayOfMonth() + " de " + MESES[inicio.getMonthValue() - 1] + " a "
                    + fim.getDayOfMonth() + " de " + mesFim + " de " + fim.getYear();
        }
        return inicio.getDayOfMonth() + " a " + fim.getDayOfMonth() + " de " + mesFim + " de " + fim.getYear();
    }

    public static LocalDate segundaDaSemana(LocalDate data) {
        return data.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    public static LocalDate proximoDiaUtil(LocalDate data) {
        return switch (data.getDayOfWeek()) {
            case SATURDAY -> data.plusDays(2);
            case SUNDAY -> data.plusDays(1);
            default -> data;
        };
    }

    public static boolean fimDeSemana(LocalDate data) {
        return data.getDayOfWeek() == DayOfWeek.SATURDAY || data.getDayOfWeek() == DayOfWeek.SUNDAY;
    }

    public static Date paraDate(LocalDate data) {
        return Date.from(data.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    public static LocalDate paraLocalDate(Date data) {
        return data.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public static String html(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
                .replace("\n", "<br>");
    }
}
