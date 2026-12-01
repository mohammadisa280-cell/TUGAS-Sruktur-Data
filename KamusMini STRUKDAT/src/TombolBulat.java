import javax.swing.JButton;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class TombolBulat extends JButton {

    public static final int PRIMER = 0;     // tombol utama (warna aksen)
    public static final int SEKUNDER = 1;   // tombol biasa
    public static final int NAV_AKTIF = 2;  // tab navigasi aktif
    public static final int NAV = 3;        // tab navigasi tidak aktif

    private int jenis;
    private Color warna = Color.GRAY;
    private boolean hover = false;

    public TombolBulat(String teks, int jenis) {
        super(teks);
        this.jenis = jenis;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(new Font("SansSerif", Font.BOLD, 13));
        setMargin(new Insets(8, 16, 8, 16));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
        });
    }

    public void setJenis(int jenis) {
        this.jenis = jenis;
    }

    public void terapkan(Tema t) {
        switch (jenis) {
            case PRIMER:
            case NAV_AKTIF:
                warna = t.aksen;
                setForeground(t.aksenTeks);
                break;
            case SEKUNDER:
                warna = t.sekunder;
                setForeground(t.teks);
                break;
            default: // NAV
                warna = t.latar;
                setForeground(t.teksPudar);
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        Color isi = warna;
        if (hover && isEnabled()) {
            isi = (jenis == NAV) ? warna.darker() : (getForeground().equals(Color.WHITE) ? warna.darker() : warna.brighter());
        }
        g2.setColor(isi);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);

        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(getText())) / 2;
        int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
        g2.setColor(getForeground());
        g2.drawString(getText(), x, y);
        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        Insets m = getMargin();
        return new Dimension(fm.stringWidth(getText()) + m.left + m.right, fm.getHeight() + m.top + m.bottom);
    }
}
