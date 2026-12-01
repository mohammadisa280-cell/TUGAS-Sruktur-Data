
public class KataTidakDitemukanException extends Exception {
    public KataTidakDitemukanException(String kata) {
        super("Kata tidak ada di kamus: \"" + kata + "\"");
    }
}
