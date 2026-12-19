# RentalThreadJDBC — Manajemen Data Rental Kendaraan

Aplikasi desktop berbasis **Java Swing** untuk mengelola data kendaraan rental (tambah, ubah, hapus, dan cari) yang terhubung ke database **MySQL** menggunakan **JDBC**. Proyek ini dibuat sebagai latihan penerapan pola **DAO (Data Access Object)**, **transaksi SQL manual**, dan **multithreading menggunakan Java `Thread`** agar tampilan aplikasi tetap responsif.

**Identitas**

- Nama : Hari Fitratullah
- NIM : F1D02510008
- Kelas : INFORMATIKA B
- Mata Kuliah : PEMROGRAMAN BERORIENTASI OBJEK

---

## Fitur Utama

- **CRUD Data Kendaraan**: Simpan, Ubah, Hapus (dengan dialog konfirmasi), dan Reset form.
- **Pencarian & Muat Ulang**: Cari berdasarkan `Plat Nomor` atau `Merk` memakai tombol `Cari` atau tombol Enter. Tombol `Muat Ulang` menampilkan semua data kembali.
- **Multithreading pada UI**: Semua operasi database berjalan di `Thread` terpisah supaya tampilan tidak membeku. Pembaruan komponen tampilan dikembalikan ke Event Dispatch Thread lewat `SwingUtilities.invokeLater(...)`. Saat menyimpan data terdapat jeda simulasi `Thread.sleep(800)`.
- **Indikator Status & Penguncian Tombol**: Saat proses berjalan, semua tombol dinonaktifkan sementara dan status ditampilkan pada label di bagian bawah jendela.
- **Validasi Input**: Semua field wajib diisi dan `Tarif per Hari` harus berupa angka lebih dari 0.
- **Database & Tabel Otomatis**: Database `db_rental` dan tabel `kendaraan` dibuat otomatis saat koneksi pertama berhasil.
- **Transaksi Manual JDBC**: `INSERT`, `UPDATE`, dan `DELETE` memakai `setAutoCommit(false)`, `commit()`, dan `rollback()` jika terjadi `SQLException`.

---

## Struktur Folder

```
RentalThreadJDBC/
├── .vscode/
│   └── settings.json              # Konfigurasi source path, output path, dan library
├── lib/                           # Letakkan MySQL Connector/J (.jar) di sini
├── bin/                           # Hasil kompilasi (.class)
├── sql/
│   └── db_rental.sql              # Script database (opsional)
├── screenshots/                   # Bukti pengujian aplikasi
├── src/
│   ├── config/
│   │   └── KoneksiDB.java         # Koneksi JDBC dan pembuatan tabel otomatis
│   ├── model/
│   │   └── Kendaraan.java         # Kelas model data kendaraan
│   ├── data/
│   │   └── KendaraanDAO.java      # DAO: INSERT, SELECT, UPDATE, DELETE
│   └── ui/
│       └── KendaraanFrame.java    # Tampilan Swing, validasi, dan method main
└── README.md
```

### Alur Kerja

```
KendaraanFrame (UI / EDT)
        |  jalankan di Thread baru
        v
KendaraanDAO (DAO)
        |  ambil koneksi
        v
KoneksiDB  --JDBC-->  MySQL: db_rental.kendaraan
        |
        v  hasil query / status
SwingUtilities.invokeLater()  -->  perbarui tabel & status di UI
```

---

## Skema Database

Database `db_rental`, tabel `kendaraan`:

| Kolom            | Tipe Data     | Keterangan                      |
| ---------------- | ------------- | ------------------------------- |
| `id`             | `INT`         | `PRIMARY KEY`, `AUTO_INCREMENT` |
| `plat_nomor`     | `VARCHAR(15)` | `NOT NULL`, `UNIQUE`            |
| `merk`           | `VARCHAR(60)` | `NOT NULL`                      |
| `jenis`          | `VARCHAR(20)` | `NOT NULL` (Mobil/Motor/Bus/Truk) |
| `tarif_per_hari` | `DOUBLE`      | `NOT NULL`                      |

Script SQL tersedia di `sql/db_rental.sql`.

---

## Prasyarat

1. **JDK** versi 8 atau lebih baru.
2. **MySQL Server** (misalnya lewat XAMPP) pada `localhost:3306`.
3. **MySQL Connector/J** (driver JDBC), file `.jar` diletakkan di folder `lib/`.
4. *(Opsional)* Visual Studio Code dengan **Extension Pack for Java**.

---

## Konfigurasi

Buka `src/config/KoneksiDB.java`, lalu sesuaikan dengan MySQL Anda:

```java
private static final String USER = "root";
private static final String PASS = "";   // isi jika MySQL memakai password
```

Pengaturan bawaan XAMPP (user `root`, tanpa password) sudah sesuai.

---

## Cara Menjalankan

1. Nyalakan **MySQL** (tekan Start di XAMPP Control Panel).
2. Pastikan file driver `.jar` sudah ada di folder `lib/`.
3. Buka terminal di folder utama proyek, lalu jalankan:

**Windows**
```
javac -d bin -cp "lib/*" src\config\KoneksiDB.java src\model\Kendaraan.java src\data\KendaraanDAO.java src\ui\KendaraanFrame.java
java -cp "bin;lib/*" ui.KendaraanFrame
```

**Linux / macOS**
```
javac -d bin -cp "lib/*" src/config/*.java src/model/*.java src/data/*.java src/ui/*.java
java -cp "bin:lib/*" ui.KendaraanFrame
```

Atau lewat VS Code: buka `src/ui/KendaraanFrame.java`, lalu klik **Run** pada method `main`.

---

## Cara Penggunaan

1. **Tambah**: isi Plat Nomor, Merk, Jenis, dan Tarif, lalu klik **Simpan**.
2. **Ubah / Hapus**: klik satu baris pada tabel agar data masuk ke form, lalu klik **Ubah** atau **Hapus**.
3. **Reset**: kosongkan form dan batalkan pilihan baris.
4. **Cari**: ketik plat atau merk, lalu klik **Cari** atau tekan Enter. Klik **Muat Ulang** untuk menampilkan semua data.

---

## Hasil Pengujian

Seluruh screenshot disimpan di folder `screenshots/`.

| No | Pengujian | Hasil |
| -- | --------- | ----- |
| 1 | Tampilan awal dan koneksi database | Berhasil, 3 data contoh tampil |
| 2 | Simpan data baru | Berhasil, data ke-4 muncul di tabel |
| 3 | Ubah data | Berhasil, tarif berubah dari 300000 menjadi 320000 |
| 4 | Cari data | Berhasil, kata kunci `Toyota` menampilkan 1 data |
| 5 | Muat ulang data | Berhasil, semua data tampil kembali |
| 6 | Validasi field kosong | Peringatan "Semua field wajib diisi." muncul |
| 7 | Validasi tarif bukan angka | Peringatan "Tarif harus berupa angka" muncul |
| 8 | Plat nomor duplikat (rollback) | Error Duplicate entry muncul, data tidak bertambah |
| 9 | Hapus data | Berhasil, data kembali menjadi 3 |

### 1. Tampilan Awal

Aplikasi berhasil terhubung ke database `db_rental` dan menampilkan 3 data contoh.

<img width="617" height="413" alt="Screenshot 2026-12-19 171019" src="https://github.com/user-attachments/assets/4f811b7b-dbb7-4e32-b12b-5a516548b795" />


### 2. Simpan Data

Form diisi dengan data kendaraan baru (DR 3456 GH, Suzuki Ertiga, Mobil, 300000), lalu tombol **Simpan** diklik.

Sebelum disimpan:

<img width="619" height="413" alt="Screenshot 2026-12-19 171358" src="https://github.com/user-attachments/assets/2a2c5870-273b-4af3-9ace-89c8c4653423" />


Sesudah disimpan, data ke-4 muncul di tabel:

<img width="619" height="413" alt="Screenshot 2026-12-19 171445" src="https://github.com/user-attachments/assets/1bd5b5fa-9e91-4991-bafb-84bd253d6572" />


### 3. Ubah Data

Baris ke-4 dipilih, tarif diganti menjadi 320000, lalu tombol **Ubah** diklik.

Sebelum diubah:

<img width="620" height="413" alt="Screenshot 2026-12-19 171538" src="https://github.com/user-attachments/assets/dccf9e64-ec96-4827-8979-dbdc1ac15740" />


Sesudah diubah, tarif di tabel menjadi 320000:

<img width="616" height="411" alt="Screenshot 2026-12-19 171556" src="https://github.com/user-attachments/assets/bb5008e0-6754-41d6-84b8-78b5f0a64908" />


### 4. Cari Data

Kata kunci `Toyota` diketik pada kolom cari, lalu tombol **Cari** diklik. Hanya 1 data yang cocok.

<img width="619" height="414" alt="Screenshot 2026-12-19 171634" src="https://github.com/user-attachments/assets/4f3245cc-85ce-4444-b333-3a0dc6c8fe37" />


### 5. Muat Ulang

Tombol **Muat Ulang** diklik, sehingga seluruh data tampil kembali.

<img width="631" height="416" alt="Screenshot 2026-12-19 171801" src="https://github.com/user-attachments/assets/90fbe29e-7925-467b-b620-48c2f2068d19" />


### 6. Validasi Field Kosong

Field Merk dikosongkan lalu tombol **Simpan** diklik. Aplikasi menampilkan peringatan dan data tidak disimpan.

<img width="626" height="409" alt="Screenshot 2026-12-19 171958" src="https://github.com/user-attachments/assets/91fd2631-ce9d-486f-825b-ff30a2ebe1ec" />


### 7. Validasi Tarif Bukan Angka

Tarif diisi `abc` lalu tombol **Simpan** diklik. Aplikasi menampilkan peringatan.

<img width="620" height="413" alt="Screenshot 2026-12-19 172136" src="https://github.com/user-attachments/assets/b2c37903-2f37-445e-9c1b-b54af96c842c" />


### 8. Plat Nomor Duplikat (Rollback)

Plat `DR 1234 AB` yang sudah ada dicoba disimpan lagi. Database menolak karena kolom `plat_nomor` bersifat `UNIQUE`, transaksi di-`rollback`, dan jumlah data tidak bertambah.

<img width="617" height="416" alt="Screenshot 2026-12-19 172242" src="https://github.com/user-attachments/assets/aef8b5d6-ea39-44fa-900d-31ba115848d9" />


### 9. Hapus Data

Data DR 3456 GH dipilih, lalu tombol **Hapus** diklik dan dikonfirmasi. Data hilang dari tabel dan jumlah data kembali menjadi 3.


