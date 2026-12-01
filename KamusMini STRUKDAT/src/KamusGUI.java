import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


public class KamusGUI extends JFrame {

    private static final String P_TERJEMAH = "terjemah";
    private static final String P_RIWAYAT = "riwayat";
    private static final String P_FAVORIT = "favorit";
    private static final String P_KAMUS = "kamus";

    private final Kamus kamus = new Kamus();
    private Tema tema = Tema.TERANG;
    private boolean enKeId = true;

    private final TombolBulat btnTema = new TombolBulat("Mode gelap", TombolBulat.SEKUNDER);
    private final TombolBulat navTerjemah = new TombolBulat("Terjemah", TombolBulat.NAV_AKTIF);
    private final TombolBulat navRiwayat = new TombolBulat("Riwayat", TombolBulat.NAV);
    private final TombolBulat navFavorit = new TombolBulat("Favorit", TombolBulat.NAV);
    private final TombolBulat navKamus = new TombolBulat("Kelola Kamus", TombolBulat.NAV);
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel halaman = new JPanel(cardLayout);

    private final JLabel lbAsal = new JLabel("Inggris", SwingConstants.CENTER);
    private final JLabel lbTujuan = new JLabel("Indonesia", SwingConstants.CENTER);
    private final TombolBulat btnTukar = new TombolBulat("\u21C4", TombolBulat.SEKUNDER);
    private final JLabel lbInput = new JLabel("Kata atau kalimat");
    private final JTextField tfInput = new JTextField();
    private final JPanel panelSaran = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
    private final JLabel lbOutput = new JLabel("Terjemahan");
    private final JLabel lbHasil = new JLabel(" ");
    private final JLabel lbCatatan = new JLabel(" ");
    private final TombolBulat btnTerjemahkan = new TombolBulat("Terjemahkan", TombolBulat.PRIMER);
    private final TombolBulat btnAcak = new TombolBulat("Kata Acak", TombolBulat.SEKUNDER);
    private final TombolBulat btnHapus = new TombolBulat("Hapus", TombolBulat.SEKUNDER);
    private final TombolBulat btnSalin = new TombolBulat("Salin", TombolBulat.SEKUNDER);
    private final TombolBulat btnFavorit = new TombolBulat("\u2606 Favorit", TombolBulat.SEKUNDER);

    private final DefaultListModel<String> modelRiwayat = new DefaultListModel<>();
    private final List<String[]> dataRiwayat = new ArrayList<>();
    private final JList<String> listRiwayat = new JList<>(modelRiwayat);
    private final DefaultListModel<String> modelFavorit = new DefaultListModel<>();
    private final List<String[]> dataFavorit = new ArrayList<>();
    private final JList<String> listFavorit = new JList<>(modelFavorit);

    private final JTextField tfCari = new JTextField();
    private final JLabel lbTotal = new JLabel();
    private final DefaultTableModel modelKamus = new DefaultTableModel(new Object[]{"Inggris", "Indonesia"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabelKamus = new JTable(modelKamus);
    private final JTextField tfKataBaru = new JTextField();
    private final JTextField tfArtiBaru = new JTextField();
    private final TombolBulat btnTambah = new TombolBulat("Tambah / Perbarui", TombolBulat.PRIMER);
    private final TombolBulat btnHapusKata = new TombolBulat("Hapus Terpilih", TombolBulat.SEKUNDER);

    private final JLabel lbStatus = new JLabel("Siap.");
    private final JLabel lbFooter = new JLabel("Copyright by UMM 2026", SwingConstants.RIGHT);

    private String asalTerakhir = "";
    private String hasilTerakhir = "";

    public KamusGUI() {
        super("Kamus Mini");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(860, 640);
        setMinimumSize(new Dimension(760, 580));
        setLocationRelativeTo(null);
        bangunUI();
        pasangEvent();
        isiTabel("");
        perbaruiArah();
        terapkanTema();
    }

    private void bangunUI() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBorder(new EmptyBorder(16, 22, 10, 22));

        JPanel header = new JPanel(new BorderLayout());
        JPanel judulBox = new JPanel();
        judulBox.setLayout(new BoxLayout(judulBox, BoxLayout.Y_AXIS));
        JLabel judul = new JLabel("Kamus Mini");
        judul.setFont(new Font("SansSerif", Font.BOLD, 26));
        JLabel sub = new JLabel("Kamus Inggris \u21C4 Indonesia berbasis HashMap");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sub.putClientProperty("pudar", true);
        judulBox.add(judul);
        judulBox.add(Box.createVerticalStrut(2));
        judulBox.add(sub);
        header.add(judulBox, BorderLayout.WEST);
        header.add(btnTema, BorderLayout.EAST);

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        nav.add(navTerjemah);
        nav.add(navRiwayat);
        nav.add(navFavorit);
        nav.add(navKamus);

        JPanel atas = new JPanel(new BorderLayout(0, 12));
        atas.add(header, BorderLayout.NORTH);
        atas.add(nav, BorderLayout.SOUTH);
        root.add(atas, BorderLayout.NORTH);

        halaman.add(bangunTerjemah(), P_TERJEMAH);
        halaman.add(bangunDaftar(listRiwayat, "Riwayat pencarian (klik dua kali untuk memakai lagi)", true), P_RIWAYAT);
        halaman.add(bangunDaftar(listFavorit, "Kata favorit (klik dua kali untuk memakai lagi)", false), P_FAVORIT);
        halaman.add(bangunKelolaKamus(), P_KAMUS);
        root.add(halaman, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout());
        lbStatus.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lbFooter.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lbStatus.putClientProperty("pudar", true);
        lbFooter.putClientProperty("pudar", true);
        bawah.add(lbStatus, BorderLayout.CENTER);
        bawah.add(lbFooter, BorderLayout.EAST);
        root.add(bawah, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel kartu(int pad) {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.putClientProperty("kartu", true);
        p.setBorder(new EmptyBorder(pad, pad + 2, pad, pad + 2));
        return p;
    }

    private JPanel bangunTerjemah() {
        JPanel p = new JPanel(new BorderLayout(0, 14));

        JPanel arah = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1;
        lbAsal.setFont(new Font("SansSerif", Font.BOLD, 16));
        lbTujuan.setFont(new Font("SansSerif", Font.BOLD, 16));
        lbAsal.setBorder(new EmptyBorder(8, 0, 8, 0));
        lbTujuan.setBorder(new EmptyBorder(8, 0, 8, 0));
        lbAsal.putClientProperty("chip", true);
        lbTujuan.putClientProperty("chip", true);
        lbAsal.setOpaque(true);
        lbTujuan.setOpaque(true);
        c.gridx = 0; arah.add(lbAsal, c);
        c.gridx = 1; c.weightx = 0; c.insets = new Insets(0, 10, 0, 10); arah.add(btnTukar, c);
        c.gridx = 2; c.weightx = 1; c.insets = new Insets(0, 0, 0, 0); arah.add(lbTujuan, c);
        p.add(arah, BorderLayout.NORTH);

        JPanel dua = new JPanel(new GridLayout(2, 1, 0, 14));

        JPanel kIn = kartu(14);
        lbInput.setFont(new Font("SansSerif", Font.BOLD, 13));
        lbInput.putClientProperty("pudar", true);
        tfInput.setFont(new Font("SansSerif", Font.PLAIN, 22));
        panelSaran.putClientProperty("kartu", true);
        panelSaran.setPreferredSize(new Dimension(10, 34));
        JPanel tengahIn = new JPanel(new BorderLayout(0, 10));
        tengahIn.putClientProperty("kartu", true);
        tengahIn.add(tfInput, BorderLayout.NORTH);
        tengahIn.add(panelSaran, BorderLayout.CENTER);
        kIn.add(lbInput, BorderLayout.NORTH);
        kIn.add(tengahIn, BorderLayout.CENTER);
        dua.add(kIn);

        JPanel kOut = kartu(14);
        lbOutput.setFont(new Font("SansSerif", Font.BOLD, 13));
        lbOutput.putClientProperty("pudar", true);
        lbHasil.setFont(new Font("SansSerif", Font.BOLD, 30));
        lbHasil.putClientProperty("aksen", true);
        lbCatatan.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lbCatatan.putClientProperty("pudar", true);
        JPanel tengahOut = new JPanel(new BorderLayout());
        tengahOut.putClientProperty("kartu", true);
        tengahOut.add(lbHasil, BorderLayout.CENTER);
        JPanel bawahOut = new JPanel(new BorderLayout());
        bawahOut.putClientProperty("kartu", true);
        JPanel tombolOut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        tombolOut.putClientProperty("kartu", true);
        kecil(btnFavorit); kecil(btnSalin);
        tombolOut.add(btnFavorit);
        tombolOut.add(btnSalin);
        bawahOut.add(lbCatatan, BorderLayout.WEST);
        bawahOut.add(tombolOut, BorderLayout.EAST);
        kOut.add(lbOutput, BorderLayout.NORTH);
        kOut.add(tengahOut, BorderLayout.CENTER);
        kOut.add(bawahOut, BorderLayout.SOUTH);
        dua.add(kOut);
        p.add(dua, BorderLayout.CENTER);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnTerjemahkan.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnTerjemahkan.setMargin(new Insets(10, 30, 10, 30));
        aksi.add(btnTerjemahkan);
        aksi.add(btnAcak);
        aksi.add(btnHapus);
        p.add(aksi, BorderLayout.SOUTH);
        return p;
    }

    private void kecil(TombolBulat t) {
        t.setFont(new Font("SansSerif", Font.BOLD, 12));
        t.setMargin(new Insets(5, 12, 5, 12));
    }

    private JPanel bangunDaftar(JList<String> list, String judul, boolean riwayat) {
        JPanel k = kartu(14);
        JLabel lb = new JLabel(judul);
        lb.setFont(new Font("SansSerif", Font.BOLD, 13));
        lb.putClientProperty("pudar", true);
        k.add(lb, BorderLayout.NORTH);

        list.setFont(new Font("SansSerif", Font.PLAIN, 16));
        list.setFixedCellHeight(34);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane sp = new JScrollPane(list);
        sp.setBorder(null);
        k.add(sp, BorderLayout.CENTER);

        TombolBulat pakai = new TombolBulat("Gunakan", TombolBulat.PRIMER);
        TombolBulat bersih = new TombolBulat(riwayat ? "Hapus Semua" : "Hapus Terpilih", TombolBulat.SEKUNDER);
        pakai.addActionListener(e -> pakaiDaftar(list, riwayat));
        bersih.addActionListener(e -> {
            if (riwayat) {
                modelRiwayat.clear(); dataRiwayat.clear();
            } else {
                int i = list.getSelectedIndex();
                if (i >= 0) { modelFavorit.remove(i); dataFavorit.remove(i); perbaruiBintang(); }
            }
        });
        list.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) pakaiDaftar(list, riwayat);
            }
        });
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.putClientProperty("kartu", true);
        tombol.add(bersih);
        tombol.add(pakai);
        k.add(tombol, BorderLayout.SOUTH);

        JPanel luar = new JPanel(new BorderLayout());
        luar.add(k, BorderLayout.CENTER);
        return luar;
    }

    private JPanel bangunKelolaKamus() {
        JPanel k = kartu(14);

        JPanel cari = new JPanel(new BorderLayout(10, 0));
        cari.putClientProperty("kartu", true);
        JLabel lbCari = new JLabel("Cari:");
        lbCari.setFont(new Font("SansSerif", Font.BOLD, 13));
        lbTotal.putClientProperty("pudar", true);
        cari.add(lbCari, BorderLayout.WEST);
        cari.add(tfCari, BorderLayout.CENTER);
        cari.add(lbTotal, BorderLayout.EAST);
        k.add(cari, BorderLayout.NORTH);

        tabelKamus.setRowHeight(28);
        tabelKamus.setFont(new Font("SansSerif", Font.PLAIN, 14));
        tabelKamus.setShowGrid(false);
        tabelKamus.setAutoCreateRowSorter(true);
        tabelKamus.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane sp = new JScrollPane(tabelKamus);
        sp.setBorder(null);
        k.add(sp, BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.putClientProperty("kartu", true);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 4, 0, 4);
        c.gridy = 0; c.fill = GridBagConstraints.HORIZONTAL;
        JLabel l1 = new JLabel("Kata Inggris");
        JLabel l2 = new JLabel("Arti");
        c.gridx = 0; c.weightx = 0; form.add(l1, c);
        c.gridx = 1; c.weightx = 1; form.add(tfKataBaru, c);
        c.gridx = 2; c.weightx = 0; form.add(l2, c);
        c.gridx = 3; c.weightx = 1; form.add(tfArtiBaru, c);
        c.gridx = 4; c.weightx = 0; form.add(btnTambah, c);
        c.gridx = 5; form.add(btnHapusKata, c);
        k.add(form, BorderLayout.SOUTH);

        JPanel luar = new JPanel(new BorderLayout());
        luar.add(k, BorderLayout.CENTER);
        return luar;
    }

    // ============================================================ EVENT
    private void pasangEvent() {
        navTerjemah.addActionListener(e -> tampilkan(P_TERJEMAH));
        navRiwayat.addActionListener(e -> tampilkan(P_RIWAYAT));
        navFavorit.addActionListener(e -> tampilkan(P_FAVORIT));
        navKamus.addActionListener(e -> tampilkan(P_KAMUS));

        btnTema.addActionListener(e -> {
            tema = (tema == Tema.TERANG) ? Tema.GELAP : Tema.TERANG;
            btnTema.setText(tema == Tema.GELAP ? "Mode terang" : "Mode gelap");
            terapkanTema();
        });
        btnTukar.addActionListener(e -> {
            enKeId = !enKeId;
            // jika sudah ada hasil, jadikan hasil sebagai input baru
            if (!hasilTerakhir.isEmpty() && !lbHasil.getText().trim().isEmpty()) {
                tfInput.setText(hasilTerakhir.contains(" / ") ? hasilTerakhir.split(" / ")[0] : hasilTerakhir);
            }
            lbHasil.setText(" ");
            lbCatatan.setText(" ");
            perbaruiArah();
            perbaruiSaran();
        });

        btnTerjemahkan.addActionListener(e -> terjemahkan());
        tfInput.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) terjemahkan();
            }
        });
        tfInput.getDocument().addDocumentListener(new DocListener(this::perbaruiSaran));

        btnAcak.addActionListener(e -> {
            tfInput.setText(kamus.kataAcak(enKeId));
            terjemahkan();
        });
        btnHapus.addActionListener(e -> {
            tfInput.setText("");
            lbHasil.setText(" ");
            lbCatatan.setText(" ");
            hasilTerakhir = "";
            asalTerakhir = "";
            perbaruiBintang();
            tfInput.requestFocusInWindow();
        });
        btnSalin.addActionListener(e -> {
            if (hasilTerakhir.isEmpty()) return;
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(hasilTerakhir), null);
            setStatus("Hasil disalin ke clipboard.");
        });
        btnFavorit.addActionListener(e -> toggleFavorit());

        // Kelola kamus
        tfCari.getDocument().addDocumentListener(new DocListener(() -> isiTabel(tfCari.getText())));
        tabelKamus.getSelectionModel().addListSelectionListener(e -> {
            int v = tabelKamus.getSelectedRow();
            if (v >= 0 && !e.getValueIsAdjusting()) {
                int m = tabelKamus.convertRowIndexToModel(v);
                tfKataBaru.setText(String.valueOf(modelKamus.getValueAt(m, 0)));
                tfArtiBaru.setText(String.valueOf(modelKamus.getValueAt(m, 1)));
            }
        });
        btnTambah.addActionListener(e -> tambahKata());
        btnHapusKata.addActionListener(e -> hapusKata());
    }

    private void tampilkan(String nama) {
        cardLayout.show(halaman, nama);
        navTerjemah.setJenis(nama.equals(P_TERJEMAH) ? TombolBulat.NAV_AKTIF : TombolBulat.NAV);
        navRiwayat.setJenis(nama.equals(P_RIWAYAT) ? TombolBulat.NAV_AKTIF : TombolBulat.NAV);
        navFavorit.setJenis(nama.equals(P_FAVORIT) ? TombolBulat.NAV_AKTIF : TombolBulat.NAV);
        navKamus.setJenis(nama.equals(P_KAMUS) ? TombolBulat.NAV_AKTIF : TombolBulat.NAV);
        warnai(getContentPane());
    }

    // ========================================================= TERJEMAH
    private void terjemahkan() {
        String teks = tfInput.getText().trim();
        if (teks.isEmpty()) {
            peringatan("Masukkan kata terlebih dahulu");
            return;
        }
        String sumber = enKeId ? "en" : "id";
        String tujuan = enKeId ? "id" : "en";
        try {
            String hasil = kamus.terjemahkan(teks, sumber, tujuan);   // memakai HashMap.get(k)
            asalTerakhir = teks;
            hasilTerakhir = hasil;
            lbHasil.setText(hasil);
            lbCatatan.setText((enKeId ? "Inggris \u2192 Indonesia" : "Indonesia \u2192 Inggris"));
            tambahRiwayat(teks, hasil);
            setStatus("Ditemukan.");
        } catch (KataTidakDitemukanException ex) {
            lbHasil.setText(" ");
            lbCatatan.setText(" ");
            hasilTerakhir = "";
            peringatan("Kata tidak ada di kamus");
            setStatus("Kata tidak ditemukan.");
        }
        perbaruiBintang();
        tfInput.requestFocusInWindow();
        tfInput.selectAll();
    }

    private void perbaruiArah() {
        lbAsal.setText(enKeId ? "Inggris" : "Indonesia");
        lbTujuan.setText(enKeId ? "Indonesia" : "Inggris");
        lbInput.setText(enKeId ? "Kata atau kalimat (Inggris)" : "Kata atau kalimat (Indonesia)");
    }

    private void perbaruiSaran() {
        panelSaran.removeAll();
        for (String s : kamus.saran(tfInput.getText(), enKeId, 6)) {
            TombolBulat chip = new TombolBulat(s, TombolBulat.SEKUNDER);
            chip.setFont(new Font("SansSerif", Font.PLAIN, 13));
            chip.setMargin(new Insets(4, 12, 4, 12));
            chip.terapkan(tema);
            chip.addActionListener(e -> {
                tfInput.setText(s);
                terjemahkan();
            });
            panelSaran.add(chip);
        }
        panelSaran.revalidate();
        panelSaran.repaint();
    }

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    private void setStatus(String s) {
        lbStatus.setText(s);
    }

    // ===================================================== RIWAYAT/FAVORIT
    private void tambahRiwayat(String asal, String hasil) {
        // hindari duplikat berurutan
        if (!dataRiwayat.isEmpty() && dataRiwayat.get(0)[0].equalsIgnoreCase(asal)
                && dataRiwayat.get(0)[2].equals(enKeId ? "en" : "id")) {
            return;
        }
        modelRiwayat.add(0, asal + "   \u2192   " + hasil);
        dataRiwayat.add(0, new String[]{asal, hasil, enKeId ? "en" : "id"});
        if (modelRiwayat.size() > 100) {
            modelRiwayat.remove(modelRiwayat.size() - 1);
            dataRiwayat.remove(dataRiwayat.size() - 1);
        }
    }

    private int indeksFavorit() {
        for (int i = 0; i < dataFavorit.size(); i++) {
            String[] d = dataFavorit.get(i);
            if (d[0].equalsIgnoreCase(asalTerakhir) && d[2].equals(enKeId ? "en" : "id")) return i;
        }
        return -1;
    }

    private void toggleFavorit() {
        if (hasilTerakhir.isEmpty()) return;
        int i = indeksFavorit();
        if (i >= 0) {
            modelFavorit.remove(i);
            dataFavorit.remove(i);
            setStatus("Dihapus dari favorit.");
        } else {
            modelFavorit.add(0, asalTerakhir + "   \u2192   " + hasilTerakhir);
            dataFavorit.add(0, new String[]{asalTerakhir, hasilTerakhir, enKeId ? "en" : "id"});
            setStatus("Ditambahkan ke favorit.");
        }
        perbaruiBintang();
    }

    private void perbaruiBintang() {
        boolean fav = !hasilTerakhir.isEmpty() && indeksFavorit() >= 0;
        btnFavorit.setText(fav ? "\u2605 Favorit" : "\u2606 Favorit");
    }

    private void pakaiDaftar(JList<String> list, boolean riwayat) {
        int i = list.getSelectedIndex();
        if (i < 0) return;
        String[] d = (riwayat ? dataRiwayat : dataFavorit).get(i);
        enKeId = d[2].equals("en");
        perbaruiArah();
        tfInput.setText(d[0]);
        tampilkan(P_TERJEMAH);
        terjemahkan();
    }

    // ================================================== KELOLA KAMUS
    private void isiTabel(String filter) {
        String f = filter == null ? "" : filter.trim().toLowerCase();
        modelKamus.setRowCount(0);
        for (Map.Entry<String, String> e : kamus.semuaEntri()) {
            if (f.isEmpty() || e.getKey().contains(f) || e.getValue().toLowerCase().contains(f)) {
                modelKamus.addRow(new Object[]{e.getKey(), e.getValue()});
            }
        }
        lbTotal.setText("Total kosakata: " + kamus.jumlahKata());
    }

    private void tambahKata() {
        try {
            String en = tfKataBaru.getText();
            String lama = kamus.tambahKata(en, tfArtiBaru.getText());
            setStatus(lama == null ? "Kata baru ditambahkan." : "Kata diperbarui (sebelumnya: " + lama + ").");
            tfKataBaru.setText("");
            tfArtiBaru.setText("");
            isiTabel(tfCari.getText());
            perbaruiSaran();
        } catch (IllegalArgumentException ex) {
            peringatan("Kata dan arti tidak boleh kosong");
        }
    }

    private void hapusKata() {
        int v = tabelKamus.getSelectedRow();
        if (v < 0) {
            peringatan("Pilih kata pada tabel terlebih dahulu");
            return;
        }
        String en = String.valueOf(modelKamus.getValueAt(tabelKamus.convertRowIndexToModel(v), 0));
        int ok = JOptionPane.showConfirmDialog(this, "Hapus kata \"" + en + "\" dari kamus?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            kamus.hapusKata(en);
            setStatus("Kata dihapus.");
            tfKataBaru.setText("");
            tfArtiBaru.setText("");
            isiTabel(tfCari.getText());
            perbaruiSaran();
        } catch (KataTidakDitemukanException ex) {
            peringatan("Kata tidak ada di kamus");
        }
    }

    // ================================================================ TEMA
    private void terapkanTema() {
        warnai(getContentPane());
        perbaruiSaran();
        repaint();
    }

    private void warnai(Component c) {
        if (c instanceof TombolBulat) {
            ((TombolBulat) c).terapkan(tema);
        } else if (c instanceof JTextField) {
            JTextField f = (JTextField) c;
            f.setBackground(tema.input);
            f.setForeground(tema.teks);
            f.setCaretColor(tema.teks);
            f.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(tema.garis, 1, true), new EmptyBorder(6, 10, 6, 10)));
        } else if (c instanceof JList) {
            JList<?> l = (JList<?>) c;
            l.setBackground(tema.kartu);
            l.setForeground(tema.teks);
            l.setSelectionBackground(tema.aksen);
            l.setSelectionForeground(Color.WHITE);
        } else if (c instanceof JTable) {
            JTable t = (JTable) c;
            t.setBackground(tema.kartu);
            t.setForeground(tema.teks);
            t.setSelectionBackground(tema.aksen);
            t.setSelectionForeground(Color.WHITE);
            t.getTableHeader().setBackground(tema.sekunder);
            t.getTableHeader().setForeground(tema.teks);
            t.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        } else if (c instanceof JScrollPane) {
            JScrollPane sp = (JScrollPane) c;
            sp.getViewport().setBackground(tema.kartu);
            sp.setBackground(tema.kartu);
        } else if (c instanceof JLabel) {
            JLabel lb = (JLabel) c;
            if (Boolean.TRUE.equals(lb.getClientProperty("chip"))) {
                lb.setBackground(tema.sekunder);
                lb.setForeground(tema.teks);
            } else if (Boolean.TRUE.equals(lb.getClientProperty("aksen"))) {
                lb.setForeground(tema.aksen);
            } else if (Boolean.TRUE.equals(lb.getClientProperty("pudar"))) {
                lb.setForeground(tema.teksPudar);
            } else {
                lb.setForeground(tema.teks);
            }
        } else if (c instanceof JPanel) {
            JPanel p = (JPanel) c;
            p.setBackground(Boolean.TRUE.equals(p.getClientProperty("kartu")) ? tema.kartu : tema.latar);
        }
        if (c instanceof Container) {
            for (Component anak : ((Container) c).getComponents()) warnai(anak);
        }
    }

    private static class DocListener implements DocumentListener {
        private final Runnable aksi;
        DocListener(Runnable aksi) { this.aksi = aksi; }
        @Override public void insertUpdate(DocumentEvent e) { aksi.run(); }
        @Override public void removeUpdate(DocumentEvent e) { aksi.run(); }
        @Override public void changedUpdate(DocumentEvent e) { aksi.run(); }
    }
}
