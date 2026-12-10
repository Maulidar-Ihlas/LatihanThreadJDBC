# LatihanThreadJDBC — Manajemen Data Mahasiswa

Aplikasi desktop berbasis **Java Swing** untuk mengelola data mahasiswa (CRUD dan pencarian) yang terhubung ke database **MySQL** menggunakan **JDBC**. Proyek ini dirancang sebagai latihan penerapan pola arsitektur **DAO (Data Access Object)**, manajemen **transaksi SQL**, serta pemrosesan **asinkron menggunakan Java `Thread`** agar antarmuka pengguna tetap responsif.

---

## Fitur Utama

- **CRUD Data Mahasiswa**: Tambah (`Simpan`), ubah (`Ubah`), hapus (`Hapus` dengan dialog konfirmasi), dan bersihkan form (`Reset`).
- **Pencarian & Muat Ulang**: Cari data berdasarkan `NIM` atau `Nama` menggunakan tombol `Cari` atau menekan `Enter`, serta tombol `Muat Ulang` untuk menampilkan semua data kembali.
- **Multithreading pada UI (Swing)**: Semua operasi database dijalankan di *background* `Thread` terpisah agar Event Dispatch Thread (EDT) Swing tidak membeku. Pembaruan komponen UI dilakukan kembali di EDT melalui `SwingUtilities.invokeLater(...)`. Terdapat pula simulasi jeda proses latar belakang (`Thread.sleep(800)`) saat menyimpan data.
- **Indikator Status & Penguncian Tombol**: Selama proses database berjalan, tombol aksi dinonaktifkan sementara dan status proses ditampilkan pada label di bagian bawah jendela.
- **Validasi Input**: Memastikan seluruh field (`NIM`, `Nama Lengkap`, `Jurusan`, `IPK`) terisi serta `IPK` berupa angka desimal antara `0.00` hingga `4.00`.
- **Inisialisasi Database & Tabel Otomatis**: Database `db_kampus` dan tabel `mahasiswa` dibuat secara otomatis saat koneksi pertama berhasil.
- **Transaksi Manual JDBC**: Operasi `insert`, `update`, dan `delete` menggunakan `setAutoCommit(false)`, `commit()`, dan `rollback()` jika terjadi `SQLException`.

---

## Arsitektur & Struktur Folder

```text
LatihanThreadJDBC/
├── .vscode/
│   └── settings.json                  # Konfigurasi source path, output path, dan library JAR
├── lib/                               # Direktori untuk library eksternal (MySQL Connector/J)
├── bin/                               # Hasil kompilasi file .class
└── src/
    ├── config/
    │   └── DatabaseConnection.java    # Koneksi JDBC MySQL & inisialisasi tabel mahasiswa
    ├── model/
    │   └── Mahasiswa.java             # Kelas model/entitas data mahasiswa
    ├── data/
    │   └── MahasiswaDATA.java         # DAO untuk operasi INSERT, SELECT, UPDATE, DELETE
    └── ui/
        └── MahasiswaFrame.java        # Antarmuka Swing (JFrame), validasi, dan entry point (main)
```

### Alur Kerja Aplikasi

```mermaid
flowchart LR
    UI["MahasiswaFrame (UI / EDT)"] -->|Jalankan di Thread baru| DAO["MahasiswaDATA (DAO)"]
    DAO -->|Ambil koneksi| DBConn["DatabaseConnection"]
    DBConn -->|JDBC| MySQL[("MySQL: db_kampus.mahasiswa")]
    DAO -->|Hasil query / status| Invoke["SwingUtilities.invokeLater()"]
    Invoke -->|Perbarui tabel & status| UI
```

---

## Skema Database

Aplikasi menggunakan database **`db_kampus`** dengan tabel **`mahasiswa`** yang dibuat otomatis oleh `DatabaseConnection.initTable(...)`:

| Kolom | Tipe Data | Keterangan |
| :--- | :--- | :--- |
| `id` | `INT` | `PRIMARY KEY`, `AUTO_INCREMENT` |
| `nim` | `VARCHAR(20)` | `NOT NULL`, `UNIQUE` |
| `nama` | `VARCHAR(100)` | `NOT NULL` |
| `jurusan` | `VARCHAR(80)` | `NOT NULL` |
| `ipk` | `DOUBLE` | `NOT NULL` |

---

## Prasyarat

1. **Java Development Kit (JDK)** (JDK 8 atau lebih baru).
2. **MySQL Server** yang berjalan pada `localhost:3306`.
3. **MySQL Connector/J** (driver JDBC untuk MySQL).

---

## Konfigurasi Sebelum Menjalankan

### 1. Driver MySQL Connector/J
Pada `.vscode/settings.json`, proyek ini dikonfigurasi untuk membaca library dari `lib/**/*.jar` serta sebuah path lokal (`d:\Java_library\mysql-connector-j-26.10.0\...`).

Agar proyek dapat berjalan di perangkat mana pun:
- Unduh **MySQL Connector/J** (`.jar`), lalu letakkan ke dalam folder `lib/` pada direktori proyek ini.
- *(Opsional)* Hapus atau sesuaikan path lokal absolut di `.vscode/settings.json` jika Anda tidak menggunakan lokasi tersebut.

### 2. Kredensial Database
Buka `src/config/DatabaseConnection.java` dan sesuaikan pengaturan berikut dengan konfigurasi MySQL Anda:

```java
private static final String URL =
    "jdbc:mysql://localhost:3306/db_kampus?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC";
private static final String USER = "root";
private static final String PASS = ""; // Sesuaikan dengan password MySQL Anda
```

---

## Cara Menjalankan

### Melalui Visual Studio Code
1. Pastikan ekstensi **Extension Pack for Java** sudah terpasang.
2. Pastikan service **MySQL** sudah aktif dan driver `.jar` tersedia di `lib/` (atau sesuai `.vscode/settings.json`).
3. Buka file `src/ui/MahasiswaFrame.java`.
4. Klik **Run** pada method `main`.

### Melalui Terminal
Pastikan driver MySQL Connector/J sudah berada di folder `lib/` (misalnya `lib/mysql-connector-j.jar`), lalu jalankan perintah berikut dari root folder proyek:

**Windows (PowerShell / CMD):**
```powershell
javac -d bin -cp "lib/*" src/config/*.java src/model/*.java src/data/*.java src/ui/*.java
java -cp "bin;lib/*" ui.MahasiswaFrame
```

**Linux / macOS:**
```bash
javac -d bin -cp "lib/*" src/config/*.java src/model/*.java src/data/*.java src/ui/*.java
java -cp "bin:lib/*" ui.MahasiswaFrame
```

---

## Cara Penggunaan Singkat

1. **Tambah Data**: Isi `NIM`, `Nama Lengkap`, `Jurusan`, dan `IPK` (contoh: `3.75`), lalu klik **Simpan**.
2. **Ubah / Hapus Data**: Klik salah satu baris pada tabel agar data termuat ke form, lalu ubah data dan klik **Ubah**, atau klik **Hapus** untuk menghapus data terpilih.
3. **Reset Form**: Klik **Reset** untuk mengosongkan form dan membatalkan pilihan baris tabel.
4. **Cari Data**: Ketik kata kunci `NIM` atau `Nama` pada kolom pencarian lalu klik **Cari** (atau tekan `Enter`). Klik **Muat Ulang** untuk mereset pencarian.
