package codequest.model;

import java.util.ArrayList;
import java.util.List;

/** Un singolo esercizio. I campi usati dipendono dal tipo. */
public final class Exercise {
    public enum Type { SCELTA, VERO_FALSO, COMPLETA, ORDINA, ABBINA }

    public final Type type;
    public String prompt = "";
    public String explanation = "";
    /** Righe di codice mostrate nel riquadro (possono essere zero). */
    public final List<String> code = new ArrayList<>();
    /** SCELTA: risposta corretta. VERO_FALSO: "Vero" o "Falso". */
    public String correct;
    /** SCELTA: risposte sbagliate. ORDINA: tessere in più (distrattori). */
    public final List<String> wrong = new ArrayList<>();
    /** COMPLETA: risposte accettate (la prima è quella mostrata come soluzione). */
    public final List<String> accepted = new ArrayList<>();
    /** ORDINA: tessere nell'ordine corretto. */
    public final List<String> tokens = new ArrayList<>();
    /** ABBINA: coppie {sinistra, destra}. */
    public final List<String[]> pairs = new ArrayList<>();

    public Exercise(Type type) {
        this.type = type;
    }

    /** Controlla una risposta scritta a mano (esercizi COMPLETA). */
    public boolean matchesTyped(String answer, boolean ignoreCase) {
        String given = normalize(answer);
        for (String a : accepted) {
            String expected = normalize(a);
            if (ignoreCase ? expected.equalsIgnoreCase(given) : expected.equals(given)) {
                return true;
            }
        }
        return false;
    }

    private static String normalize(String s) {
        return s.trim().replaceAll("\\s+", " ");
    }

    /** Soluzione leggibile, mostrata dopo un errore. */
    public String solution() {
        switch (type) {
            case COMPLETA:
                return accepted.get(0);
            case ORDINA:
                return String.join(" ", tokens);
            case ABBINA:
                return "";
            default:
                return correct;
        }
    }

    /** Verifica che l'esercizio sia completo; usato al caricamento dei file. */
    String validate() {
        if (prompt.isEmpty()) return "manca la domanda (D:)";
        switch (type) {
            case SCELTA:
                if (correct == null) return "manca la risposta corretta (+)";
                if (wrong.isEmpty()) return "mancano le risposte sbagliate (-)";
                if (wrong.contains(correct)) return "risposta corretta ripetuta tra le sbagliate";
                return null;
            case VERO_FALSO:
                return "Vero".equals(correct) || "Falso".equals(correct) ? null : "usa R: Vero oppure R: Falso";
            case COMPLETA:
                if (accepted.isEmpty()) return "manca la risposta (R:)";
                return String.join("\n", code).contains("___") ? null : "manca ___ nelle righe C:";
            case ORDINA:
                return tokens.size() >= 2 ? null : "servono almeno due tessere (T:)";
            case ABBINA:
                return pairs.size() >= 2 ? null : "servono almeno due coppie (P:)";
            default:
                return "tipo sconosciuto";
        }
    }
}
