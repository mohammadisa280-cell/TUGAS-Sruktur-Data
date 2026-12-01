import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Kamus Inggris <-> Indonesia berbasis java.util.HashMap.
 *
 * enToId : key = kata Inggris,   value = terjemahan Indonesia
 * idToEn : key = kata Indonesia, value = terjemahan Inggris (hasil pembalikan enToId)
 */
public class Kamus {

    private final HashMap<String, String> enToId = new HashMap<>();
    private final HashMap<String, String> idToEn = new HashMap<>();

    public Kamus() {
        isiData();
        buatKamusBalik();
    }

    /** Apakah mode offline mampu menangani pasangan bahasa ini? */
    public boolean mendukung(String sumber, String tujuan) {
        boolean tujuanOk = tujuan.equals("en") || tujuan.equals("id");
        boolean sumberOk = sumber.equals("auto") || sumber.equals("en") || sumber.equals("id");
        return tujuanOk && sumberOk;
    }

    /**
     * Terjemahan offline memakai HashMap.get(k).
     * Jika hasil get(k) == null, dilempar KataTidakDitemukanException.
     */
    public String terjemahkan(String teks, String sumber, String tujuan)
            throws KataTidakDitemukanException {
        if (teks == null || teks.trim().isEmpty()) {
            throw new IllegalArgumentException("Teks tidak boleh kosong");
        }
        if (!mendukung(sumber, tujuan)) {
            throw new UnsupportedOperationException("Mode offline hanya mendukung Inggris - Indonesia");
        }
        if (sumber.equals(tujuan)) {
            return teks.trim();
        }

        HashMap<String, String> peta = tujuan.equals("id") ? enToId : idToEn;
        String key = bersihkan(teks);
        String hasil = peta.get(key);                       // O(1)

        // Jika berupa kalimat: terjemahkan kata per kata (semua kata harus ada)
        if (hasil == null && key.contains(" ")) {
            StringBuilder sb = new StringBuilder();
            for (String kata : key.split("\\s+")) {
                String t = peta.get(bersihkan(kata));
                if (t == null) {
                    throw new KataTidakDitemukanException(kata);
                }
                if (sb.length() > 0) sb.append(' ');
                sb.append(t);
            }
            hasil = sb.toString();
        }

        if (hasil == null) {
            throw new KataTidakDitemukanException(teks.trim());
        }
        return hasil;
    }

    /** Daftar pasangan (Inggris, Indonesia) terurut, untuk tab Kamus Offline. */
    public List<Map.Entry<String, String>> semuaEntri() {
        List<Map.Entry<String, String>> daftar = new ArrayList<>(enToId.entrySet());
        daftar.sort(Map.Entry.comparingByKey());
        return Collections.unmodifiableList(daftar);
    }

    public int jumlahKata() {
        return enToId.size();
    }

    /** put(k, v): jika key sudah ada, value lama diganti. Mengembalikan value lama (atau null). */
    public String tambahKata(String inggris, String indonesia) {
        if (inggris == null || inggris.trim().isEmpty() || indonesia == null || indonesia.trim().isEmpty()) {
            throw new IllegalArgumentException("Kata tidak boleh kosong");
        }
        String lama = enToId.put(bersihkan(inggris), indonesia.trim().toLowerCase());
        buatKamusBalik();
        return lama;
    }

    /** remove(k): menghapus kata Inggris dari kamus. */
    public String hapusKata(String inggris) throws KataTidakDitemukanException {
        String lama = enToId.remove(bersihkan(inggris));
        if (lama == null) {
            throw new KataTidakDitemukanException(inggris.trim());
        }
        buatKamusBalik();
        return lama;
    }

    public boolean punyaKata(String inggris) {
        return enToId.containsKey(bersihkan(inggris));
    }

    /** Saran kata yang diawali teks yang diketik (autocomplete). */
    public List<String> saran(String awalan, boolean enKeId, int maks) {
        List<String> hasil = new ArrayList<>();
        String a = awalan == null ? "" : awalan.trim().toLowerCase();
        if (a.isEmpty()) return hasil;
        List<String> kunci = new ArrayList<>((enKeId ? enToId : idToEn).keySet());
        Collections.sort(kunci);
        for (String k : kunci) {
            if (k.startsWith(a) && !k.equals(a)) {
                hasil.add(k);
                if (hasil.size() >= maks) break;
            }
        }
        return hasil;
    }

    /** Kata acak dari kamus. */
    public String kataAcak(boolean enKeId) {
        List<String> kunci = new ArrayList<>((enKeId ? enToId : idToEn).keySet());
        Collections.sort(kunci);
        return kunci.get(new java.util.Random().nextInt(kunci.size()));
    }

    private String bersihkan(String s) {
        return s.trim().toLowerCase().replaceAll("^\\p{Punct}+|\\p{Punct}+$", "");
    }

    private void buatKamusBalik() {
        idToEn.clear();
        List<String> kunci = new ArrayList<>(enToId.keySet());
        Collections.sort(kunci);                            // urutan deterministik
        for (String en : kunci) {
            String id = enToId.get(en);
            // jika satu kata Indonesia punya banyak padanan, gabungkan (mis. bulan -> month / moon)
            idToEn.merge(id, en, (lama, baru) -> lama + " / " + baru);
        }
    }

    private void tambah(String inggris, String indonesia) {
        enToId.put(inggris, indonesia);
    }

    private void isiData() {
        // --- Alam ---
        tambah("sun", "matahari");
        tambah("moon", "bulan");
        tambah("star", "bintang");
        tambah("sky", "langit");
        tambah("earth", "bumi");
        tambah("tree", "pohon");
        tambah("flower", "bunga");
        tambah("river", "sungai");
        tambah("mountain", "gunung");
        tambah("sea", "laut");
        tambah("rain", "hujan");
        tambah("wind", "angin");
        tambah("cloud", "awan");
        tambah("water", "air");
        tambah("fire", "api");
        tambah("road", "jalan");
        // --- Hewan ---
        tambah("cat", "kucing");
        tambah("dog", "anjing");
        tambah("bird", "burung");
        tambah("fish", "ikan");
        tambah("chicken", "ayam");
        // --- Orang & keluarga ---
        tambah("teacher", "guru");
        tambah("student", "siswa");
        tambah("friend", "teman");
        tambah("family", "keluarga");
        tambah("mother", "ibu");
        tambah("father", "ayah");
        tambah("brother", "saudara laki-laki");
        tambah("sister", "saudara perempuan");
        tambah("child", "anak");
        tambah("man", "pria");
        tambah("woman", "wanita");
        tambah("people", "orang-orang");
        tambah("name", "nama");
        // --- Waktu ---
        tambah("day", "hari");
        tambah("night", "malam");
        tambah("morning", "pagi");
        tambah("afternoon", "siang");
        tambah("evening", "sore");
        tambah("today", "hari ini");
        tambah("tomorrow", "besok");
        tambah("yesterday", "kemarin");
        tambah("time", "waktu");
        tambah("year", "tahun");
        tambah("month", "bulan");
        tambah("week", "minggu");
        tambah("hour", "jam");
        tambah("minute", "menit");
        // --- Makanan & minuman ---
        tambah("food", "makanan");
        tambah("rice", "nasi");
        tambah("bread", "roti");
        tambah("milk", "susu");
        tambah("egg", "telur");
        tambah("meat", "daging");
        tambah("vegetable", "sayuran");
        tambah("fruit", "buah");
        tambah("apple", "apel");
        tambah("sugar", "gula");
        tambah("salt", "garam");
        tambah("coffee", "kopi");
        tambah("tea", "teh");
        // --- Benda & tempat ---
        tambah("house", "rumah");
        tambah("car", "mobil");
        tambah("school", "sekolah");
        tambah("book", "buku");
        tambah("table", "meja");
        tambah("chair", "kursi");
        tambah("door", "pintu");
        tambah("window", "jendela");
        tambah("room", "kamar");
        tambah("kitchen", "dapur");
        tambah("bed", "tempat tidur");
        tambah("bag", "tas");
        tambah("pen", "pena");
        tambah("paper", "kertas");
        tambah("computer", "komputer");
        tambah("phone", "telepon");
        tambah("money", "uang");
        tambah("city", "kota");
        tambah("village", "desa");
        tambah("country", "negara");
        tambah("language", "bahasa");
        tambah("word", "kata");
        tambah("number", "angka");
        tambah("work", "pekerjaan");
        // --- Warna ---
        tambah("color", "warna");
        tambah("red", "merah");
        tambah("blue", "biru");
        tambah("green", "hijau");
        tambah("yellow", "kuning");
        tambah("black", "hitam");
        tambah("white", "putih");
        // --- Kata sifat ---
        tambah("big", "besar");
        tambah("small", "kecil");
        tambah("long", "panjang");
        tambah("short", "pendek");
        tambah("new", "baru");
        tambah("old", "lama");
        tambah("good", "baik");
        tambah("bad", "buruk");
        tambah("beautiful", "cantik");
        tambah("hot", "panas");
        tambah("cold", "dingin");
        tambah("happy", "senang");
        tambah("sad", "sedih");
        tambah("fast", "cepat");
        tambah("slow", "lambat");
        tambah("easy", "mudah");
        tambah("difficult", "sulit");
        // --- Kata kerja ---
        tambah("eat", "makan");
        tambah("drink", "minum");
        tambah("run", "berlari");
        tambah("walk", "berjalan");
        tambah("read", "membaca");
        tambah("write", "menulis");
        tambah("sleep", "tidur");
        tambah("speak", "berbicara");
        tambah("listen", "mendengarkan");
        tambah("see", "melihat");
        tambah("buy", "membeli");
        tambah("sell", "menjual");
        tambah("learn", "belajar");
        tambah("teach", "mengajar");
        tambah("love", "cinta");
        tambah("help", "membantu");
        tambah("open", "membuka");
        tambah("close", "menutup");
        tambah("come", "datang");
        tambah("go", "pergi");
        tambah("give", "memberi");
        tambah("take", "mengambil");
        tambah("think", "berpikir");
        tambah("know", "tahu");
        tambah("want", "ingin");
        tambah("need", "butuh");
        tambah("live", "hidup");
        tambah("play", "bermain");
        tambah("sing", "menyanyi");
        tambah("swim", "berenang");
        tambah("cook", "memasak");
        tambah("wash", "mencuci");
        // --- Tubuh ---
        tambah("hand", "tangan");
        tambah("head", "kepala");
        tambah("eye", "mata");
        tambah("ear", "telinga");
        tambah("mouth", "mulut");
        tambah("heart", "hati");
        tambah("health", "kesehatan");

        // --- Sapaan & kata dasar ---
        tambah("hello", "halo");
        tambah("goodbye", "selamat tinggal");
        tambah("good morning", "selamat pagi");
        tambah("good afternoon", "selamat siang");
        tambah("good evening", "selamat sore");
        tambah("good night", "selamat malam");
        tambah("welcome", "selamat datang");
        tambah("thank you", "terima kasih");
        tambah("please", "tolong");
        tambah("sorry", "maaf");
        tambah("yes", "ya");
        tambah("no", "tidak");
        tambah("i", "saya");
        tambah("you", "kamu");
        tambah("we", "kita");
        tambah("they", "mereka");
        tambah("he", "dia");
        tambah("and", "dan");
        tambah("with", "dengan");
        tambah("where", "di mana");
    }
}
