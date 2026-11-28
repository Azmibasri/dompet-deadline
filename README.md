# Dompet Deadline

- **Nama Tugas:** Tugas Besar Praktikum PBO — Aplikasi GUI Java Swing (Dompet Deadline)
- **Nama Lengkap:** Azmi Basri
- **NPM:** 250810701100044
- **Kelas Praktikum:** Praktikum PBO Kelas A

## Deskripsi Singkat

Mahasiswa sering menghadapi dua masalah sekaligus di akhir bulan: kehabisan uang dan kewalahan mengejar tenggat tugas kuliah. **Dompet Deadline** adalah aplikasi desktop berbasis Java Swing dan SQLite yang menyatukan pencatatan keuangan pribadi dengan manajemen tenggat tugas dalam satu tempat. Nilai utamanya adalah keterhubungan antara transaksi pengeluaran dan tugas terkait, sehingga mahasiswa dapat melihat biaya nyata yang dikeluarkan untuk setiap tugas kuliah.

## Fitur Utama

- **Dashboard Satu Layar:** Menampilkan sisa uang bulan berjalan (pemasukan dikurangi pengeluaran), total biaya dari tugas yang masih aktif, daftar tiga tenggat terdekat yang belum selesai, serta grafik batang pengeluaran per kategori pada bulan yang dipilih.
- **Manajemen Transaksi & Kategori:** Menambah, mengubah, dan menghapus pemasukan maupun pengeluaran dengan tanggal, nominal, kategori, catatan, dan tautan opsional ke tugas kuliah. Pengguna juga dapat menambahkan kategori pemasukan atau pengeluaran baru dan mengurutkan tabel berdasarkan kolom.
- **Manajemen Tugas Kuliah:** Menambah, mengubah, menghapus, dan menandai tugas sebagai selesai atau aktif kembali lengkap dengan mata kuliah, tenggat (tanggal & jam), tingkat prioritas, serta akumulasi otomatis total biaya per tugas.
- **Grafik Batang Mandiri:** Menampilkan ringkasan pengeluaran per kategori per bulan yang digambar langsung menggunakan `paintComponent` tanpa pustaka grafik eksternal, dengan sumbu dan label yang tetap terbaca rapi saat jendela diubah ukurannya.
- **Pengingat Tenggat Otomatis:** Memeriksa tugas secara berkala lewat `Timer` dan menampilkan notifikasi melalui `SystemTray` (atau dialog cadangan jika `SystemTray` tidak didukung) untuk tugas aktif dengan tenggat kurang dari 24 jam tanpa mengulang notifikasi untuk tugas yang sama.
- **Ekspor CSV:** Mengekspor seluruh riwayat transaksi ke berkas `.csv` (kolom tanggal, kategori, jenis, jumlah, tugas terkait, dan catatan) melalui dialog pilih lokasi simpan.
- **Penyimpanan Permanen Lokal:** Seluruh data tersimpan otomatis di database SQLite pada folder pengguna (`~/.dompet-deadline/dompet_deadline.db`) sehingga tetap aman saat aplikasi ditutup.

## Konsep OOP yang Diterapkan

| Konsep OOP | Lokasi Penerapan (Class / Method) | Alasan Pemilihan |
| :--- | :--- | :--- |
| **Enkapsulasi** | `model.Transaksi`, `model.Tugas`, `model.Kategori` (seluruh atribut `private` + getter/setter) | Melindungi integritas data domain (misalnya mencegah `totalBiaya` bernilai negatif dan menjaga default `prioritas`/`catatan`). |
| **Enumerasi (Type Safety)** | `model.JenisTransaksi`, `model.Prioritas` | Membatasi nilai jenis transaksi dan prioritas ke himpunan konstanta valid sehingga mencegah salah ketik string di seluruh lapisan. |
| **Inheritance & Polymorphism** | `view.BarChartPanel extends JPanel` (override `paintComponent`), `TransaksiTableModel` & `TugasTableModel extends AbstractTableModel`, `MainFrame extends JFrame` | Memungkinkan kustomisasi penggambaran grafik batang, pengurutan tipe data tabel (`LocalDate`, `LocalDateTime`, `Long`), dan komponen jendela Swing secara bersih. |
| **Abstraction & Separation of Concerns (Layered Architecture)** | Paket `model`, `repository`, `service`, dan `view` | Memisahkan tampilan Swing, logika bisnis/validasi, dan query SQL sehingga kode mudah dirawat dan lapisan `service` bisa diuji secara mandiri dengan JUnit. |
| **Composition & Dependency Injection** | `DompetService` menerima 3 `Repository`, `MainFrame` menerima `DompetService` & `CsvExportService` | Mengurangi ketergantungan keras antarkelas dan memudahkan pengujian unit pada `DompetServiceTest` tanpa perlu koneksi database sungguhan. |

## Struktur Project

```text
dompet-deadline/
├── pom.xml
├── LICENSE
├── README.md
├── .gitignore
├── docs/
│   ├── dashboard.png
│   ├── transaksi.png
│   ├── tambah-tugas.png
│   └── validasi-error.png
└── src/
    ├── main/java/com/dompetdeadline/
    │   ├── Main.java
    │   ├── model/
    │   │   ├── JenisTransaksi.java
    │   │   ├── Kategori.java
    │   │   ├── Prioritas.java
    │   │   ├── Transaksi.java
    │   │   └── Tugas.java
    │   ├── repository/
    │   │   ├── DatabaseManager.java
    │   │   ├── KategoriRepository.java
    │   │   ├── TransaksiRepository.java
    │   │   └── TugasRepository.java
    │   ├── service/
    │   │   ├── CsvExportService.java
    │   │   └── DompetService.java
    │   └── view/
    │       ├── BarChartPanel.java
    │       ├── DashboardPanel.java
    │       ├── DeadlineReminderManager.java
    │       ├── FormatUtil.java
    │       ├── MainFrame.java
    │       ├── TransaksiPanel.java
    │       └── TugasPanel.java
    └── test/java/com/dompetdeadline/service/
        └── DompetServiceTest.java

```

## Prasyarat

- **Java Development Kit (JDK):** Versi 11 atau lebih baru (dikembangkan pada JDK 22.0.1 dengan target kompilasi Java 11).
- **Apache Maven:** Versi 3.8 atau lebih baru.
- **IDE yang Disarankan:** Visual Studio Code (dengan Extension Pack for Java) atau IntelliJ IDEA.

## Cara Menjalankan Program

### Melalui IntelliJ IDEA atau VS Code
1. Clone repositori ini lalu buka folder `dompet-deadline` sebagai proyek Maven.
2. Tunggu proses sinkronisasi dependensi `pom.xml` selesai.
3. Jalankan metode `main` pada kelas `com.dompetdeadline.Main`.

### Melalui Command Line (Terminal / PowerShell)
Kompilasi, jalankan unit test JUnit, dan bangun berkas executable JAR:

    mvn clean package

Jalankan aplikasi dari berkas JAR hasil build:

    java -jar target/dompet-deadline-1.0.0.jar

Atau unduh langsung berkas `dompet-deadline-1.0.0.jar` dari halaman **GitHub Releases** lalu jalankan:

    java -jar dompet-deadline-1.0.0.jar

## Contoh Output

### 1. Dashboard & Grafik Batang Pengeluaran
<img src="docs/dashboard.png" alt="Dashboard Dompet Deadline" width="750" />

### 2. Tabel Transaksi Tersortir
<img src="docs/transaksi.png" alt="Tabel Transaksi" width="750" />

### 3. Dialog Tambah Tugas
<img src="docs/tambah-tugas.png" alt="Dialog Tambah Tugas" width="750" />

### 4. Skenario Validasi Menolak Input Tidak Valid
<img src="docs/validasi-error.png" alt="Validasi Input Gagal" width="750" />

## Nilai Default

Ketika input pengguna tidak valid pada form (misalnya jumlah uang <= 0, bukan angka, atau format tanggal salah), aplikasi **menolak penyimpanan** dan menampilkan dialog pesan kesalahan yang menjelaskan cara memperbaikinya. Sementara itu, pada lapisan model dan pemetaan data, beberapa nilai default aman diterapkan untuk menjaga stabilitas sistem:

- **Prioritas Tugas:** Jika bernilai `null` atau tidak dikenali pada `Prioritas.fromString(...)`, nilai default adalah `Prioritas.SEDANG`.
- **Jenis Transaksi:** Jika bernilai `null` atau tidak dikenali pada `JenisTransaksi.fromString(...)`, nilai default adalah `JenisTransaksi.PENGELUARAN`.
- **Tugas Terkait pada Transaksi (`tugasId`):** Default `null` (`(Tidak terkait tugas)`) jika transaksi tidak berhubungan dengan tugas kuliah.
- **Catatan Transaksi:** Default string kosong (`""`) jika bernilai `null`.
- **Total Biaya Tugas:** Default `0L` (dan dipastikan tidak kurang dari `0L`) jika belum ada pengeluaran terkait.
- **Kategori Awal:** Saat database pertama kali dibuat, sistem otomatis mengisi 8 kategori dasar mahasiswa (Uang Saku, Beasiswa, Freelance, Makan & Minum, Cetak & Fotokopi, Alat Tulis & Bahan, Transportasi, Internet & Kuota).

## Batasan dan Pengembangan Lanjutan

- Belum mendukung fitur **Impor CSV** untuk memuat data transaksi massal dari berkas eksternal.
- Belum tersedia tombol ganti **tema terang/gelap (FlatLaf)** yang tersimpan antar-sesi.
- Belum memiliki **kotak pencarian dan filter lanjutan** (berdasarkan rentang tanggal, kategori, atau prioritas tugas).
- Belum menyediakan fitur **anggaran bulanan per kategori** beserta peringatan saat mendekati batas, maupun pemaketan installer native menggunakan `jpackage`.