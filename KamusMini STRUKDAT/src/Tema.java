import java.awt.Color;

public class Tema {

    public final Color latar, kartu, teks, teksPudar, aksen, aksenTeks, garis, input, sekunder;

    private Tema(Color latar, Color kartu, Color teks, Color teksPudar, Color aksen,
                 Color aksenTeks, Color garis, Color input, Color sekunder) {
        this.latar = latar;
        this.kartu = kartu;
        this.teks = teks;
        this.teksPudar = teksPudar;
        this.aksen = aksen;
        this.aksenTeks = aksenTeks;
        this.garis = garis;
        this.input = input;
        this.sekunder = sekunder;
    }

    public static final Tema TERANG = new Tema(
            new Color(0xF3F5FA), Color.WHITE, new Color(0x1F2937), new Color(0x6B7280),
            new Color(0x2563EB), Color.WHITE, new Color(0xD9DEE8), new Color(0xFAFBFE),
            new Color(0xE5E9F2));

    public static final Tema GELAP = new Tema(
            new Color(0x0F172A), new Color(0x1E293B), new Color(0xE5E7EB), new Color(0x94A3B8),
            new Color(0x3B82F6), Color.WHITE, new Color(0x334155), new Color(0x0F172A),
            new Color(0x334155));
}
