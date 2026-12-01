# Simulator Kamus Mini 

Tugas Kuliah Struktur data (HashMap)
Program Studi Informatika, Universitas Muhammadiyah Malang

Aplikasi GUI menggunakan JavaSwing berupa kamus **Inggris ⇄ Indonesia** yang datanya disimpan di `java.util.HashMap` (yang berisi 168 kosakata). Pencarian memakai `get(k)` sehingga berjalan dengan kompleksitas dengan rata-rata **O(1)**.

## Anggota Kelompok Tugas

| No | Nama | NIM |
|----|------|-----|
| 1  | Muhammad Hidayatul Isya Amruddin | 180 |
| 2  | Tegar dwi Gustaviano | 192 |
| 3  | Muhammad zaky Ahnaf | 216 |

## Fitur

**SPESIFIKASI SESUAI TUGAS**
1. Menggunakan GUI Java interaktif untuk mencari arti kata pada kamus.
2. Menggunakan `java.util.HashMap` dengan 168 kosakata (minimal 100).
3. Penanganan Exception: jika `get(k)` bernilai `null`, program melempar `KataTidakDitemukanException` dan menampilkan peringatan **"Kata tidak ada di kamus"**.

**Fitur tambahan**
- **Dua arah**: Dari Inggris → Indonesia dan Indonesia → Inggris (menggunakan tombol ⇄). Kamus balik dibuat otomatis dari HashMap utama.
- **Menggunakan Saran kata (autocomplete)**: saat user mengetik, muncul tombol saran kata yang diawali huruf yang diketik.
- **Terjemah kalimat pendek**: diterjemahkan kata per kata selama semua kata ada di kamus.
- **Kata Acak**: menampilkan kata acak dari kamus untuk belajar.
- **Riwayat** pencarian (klik dua kali untuk memakai lagi).
- **Favorit**: simpan kata dengan tombol ☆, kelola di tab Favorit.
- **Kelola Kamus**: lihat seluruh isi HashMap dengan pencarian, **tambah / perbarui** kata (`put`), dan **hapus** kata (`remove`).
- **Mode gelap / terang**, tombol **Salin** hasil, dan tekan **Enter** untuk menerjemahkan.

## Screenshot

### Halaman Terjemah
![Terjemah](./screenshots/terjemah.png)

### Saran kata
![Saran](./screenshots/saran.png)

### Kata tidak ditemukan
![Kata tidak ada](./screenshots/kata-tidak-ada.png)

### Mode gelap
![Mode gelap](./screenshots/mode-gelap.png)

### Riwayat dan Favorit
![Riwayat](./screenshots/riwayat.png)
![Favorit](./screenshots/favorit.png)

### Kelola Kamus
![Kelola kamus](./screenshots/kelola-kamus.png)

## Struktur Project Kamus Mini

```
KamusMini/
├── src/
│   ├── Main.java                         # Entry point
│   ├── KamusGUI.java                     # Tampilan GUI (Swing)
│   ├── Kamus.java                        # Data kamus (HashMap) + logika
│   ├── KataTidakDitemukanException.java  # Custom exception
│   ├── Tema.java                         # Warna tema terang/gelap
│   └── TombolBulat.java                  # Komponen tombol custom
├── screenshots/
└── README.md
```

## Operasi HashMap yang Dipakai

| Operasi | Dipakai untuk |
|---------|---------------|
| `put(k, v)` | Mengisi kamus & menambah / memperbarui kata |
| `get(k)` | Mencari terjemahan (`null` → exception) |
| `remove(k)` | Menghapus kata |
| `containsKey(k)` | Mengecek apakah kata ada |
| `keySet()` / `entrySet()` | Saran kata dan tabel isi kamus |
| `size()` | Total kosakata |

```java
String hasil = peta.get(key);               // O(1)
if (hasil == null) {
    throw new KataTidakDitemukanException(teks);
}
```
