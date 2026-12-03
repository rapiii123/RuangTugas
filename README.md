# RuangTugas - Aplikasi Manajemen Tugas Mahasiswa

**RuangTugas** adalah aplikasi desktop berbasis Java yang membantu mahasiswa mengelola tugas perkuliahan, memantau tenggat waktu, dan mengetahui perkembangan pengerjaan tugas. Aplikasi menggunakan Java Swing untuk antarmuka, MySQL untuk penyimpanan data, Hibernate ORM untuk pemetaan objek ke database, Spring Framework untuk pengelolaan komponen, serta JasperReports untuk menghasilkan laporan PDF.

## Daftar Isi
1. [Fitur Aplikasi](#-fitur-aplikasi)
2. [Teknologi yang Digunakan](#️-teknologi-yang-digunakan)
3. [Struktur Proyek](#-struktur-proyek)
4. [Persyaratan Sistem](#️-persyaratan-sistem)
5. [Persiapan Database](#️-persiapan-database)
6. [Konfigurasi Aplikasi](#️-konfigurasi-aplikasi)
7. [Instalasi dan Menjalankan Aplikasi](#-instalasi-dan-menjalankan-aplikasi)
8. [Fitur Cetak Laporan PDF](#-fitur-cetak-laporan-pdf)
9. [Pengembang](#-pengembang)

## ✨ Fitur Aplikasi
- **Dashboard** — Menampilkan halaman utama dan navigasi aplikasi.
- **Manajemen Tugas** — Menambahkan, melihat, mengubah status, dan menghapus data tugas.
- **Pengelolaan Tenggat Waktu** — Memilih tanggal, bulan, dan tahun tenggat tugas.
- **Status Pengerjaan** — Mengelompokkan tugas menjadi Belum Dikerjakan, Sedang Dikerjakan, dan Selesai.
- **Integrasi Database** — Menyimpan dan mengambil data melalui MySQL dengan Hibernate ORM.
- **Integrasi Spring Framework** — Mengelola komponen dan dependency injection.
- **Cetak Laporan PDF** — Menghasilkan laporan daftar tugas menggunakan JasperReports.
- **Antarmuka Desktop** — Menggunakan Java Swing dengan tampilan yang dirancang agar mudah digunakan.

## 🛠️ Teknologi yang Digunakan

| Teknologi | Kegunaan |
|---|---|
| Java JDK 17 | Bahasa pemrograman dan lingkungan aplikasi |
| Java Swing | Pembuatan antarmuka desktop |
| Spring Framework 6.2.8 | Pengelolaan komponen dan dependency injection |
| Hibernate ORM 6.6.15.Final | Pemetaan objek Java dengan tabel database |
| MySQL | Penyimpanan data aplikasi |
| MySQL Connector/J 8.4.0 | Konektor Java ke MySQL |
| JasperReports 6.21.3 | Pembuatan dan ekspor laporan PDF |
| Apache Maven | Pengelolaan proyek dan dependency |
| Visual Studio Code / NetBeans | Lingkungan pengembangan |
| Git dan GitHub | Pengelolaan versi dan repository |
| XAMPP | Menjalankan MySQL secara lokal |

## 📂 Struktur Proyek

```text
RuangTugas/
├── src/
│   └── main/
│       ├── java/
│       │   └── ruangtugas/
│       │       ├── config/
│       │       │   └── SpringConfig.java
│       │       ├── HibernateUtil.java
│       │       ├── JasperReportService.java
│       │       ├── RuangTugas.java
│       │       ├── Tugas.java
│       │       └── TugasService.java
│       └── resources/
│           ├── reports/
│           │   └── laporan_tugas.jrxml
│           └── hibernate.cfg.xml
├── pom.xml
├── .gitignore
└── README.md
```

**Keterangan file utama:**

| File/Folder | Keterangan |
|---|---|
| `RuangTugas.java` | Class utama yang mengatur tampilan dan interaksi pengguna. |
| `Tugas.java` | Entity yang merepresentasikan data tugas pada database. |
| `TugasService.java` | Menangani proses pengelolaan data tugas. |
| `HibernateUtil.java` | Menyediakan akses ke `SessionFactory` Hibernate. |
| `SpringConfig.java` | Konfigurasi Spring dan pemindaian komponen. |
| `JasperReportService.java` | Memproses template dan menghasilkan laporan PDF. |
| `hibernate.cfg.xml` | Konfigurasi koneksi Hibernate ke MySQL. |
| `laporan_tugas.jrxml` | Template desain laporan daftar tugas. |
| `pom.xml` | Konfigurasi Maven, versi Java, dan dependency proyek. |

*Struktur di atas merupakan gambaran struktur utama. Sesuaikan jika terdapat perubahan file atau folder pada versi proyek yang digunakan.*

## ⚙️ Persyaratan Sistem

Sebelum menjalankan aplikasi, siapkan:
- JDK 17.
- Apache Maven.
- MySQL Server atau XAMPP.
- Visual Studio Code atau NetBeans.

Periksa instalasi Java dan Maven melalui terminal:

```bash
java -version
mvn -version
```

## 🗄️ Persiapan Database

Jika menggunakan XAMPP, aktifkan layanan **MySQL** melalui XAMPP Control Panel. Buka phpMyAdmin melalui:

```text
http://localhost/phpmyadmin
```

Buat database bernama `ruangtugas`:

```sql
CREATE DATABASE IF NOT EXISTS ruangtugas;
```

Jika tabel `tugas` belum tersedia, buat dengan perintah:

```sql
USE ruangtugas;

CREATE TABLE IF NOT EXISTS tugas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama_tugas VARCHAR(100) NOT NULL,
    mata_kuliah VARCHAR(100) NOT NULL,
    deadline DATE NOT NULL,
    status VARCHAR(30) NOT NULL
);
```

Struktur tabel:

| Kolom | Tipe Data | Keterangan |
|---|---|---|
| `id` | INT | Identitas unik tugas dan primary key. |
| `nama_tugas` | VARCHAR(100) | Nama atau deskripsi tugas. |
| `mata_kuliah` | VARCHAR(100) | Nama mata kuliah. |
| `deadline` | DATE | Tanggal tenggat tugas. |
| `status` | VARCHAR(30) | Status pengerjaan tugas. |

> Jika database atau tabel sudah tersedia dan berisi data, jangan membuat ulang atau menghapusnya. Sesuaikan langkah ini dengan kondisi database lokal.

## ⚙️ Konfigurasi Aplikasi

Buka file konfigurasi:

```text
src/main/resources/hibernate.cfg.xml
```

Sesuaikan URL database, nama pengguna, dan kata sandi MySQL dengan konfigurasi lokal. Contoh koneksi MySQL lokal:

```xml
<property name="hibernate.connection.url">
    jdbc:mysql://localhost:3306/ruangtugas
</property>
<property name="hibernate.connection.username">root</property>
<property name="hibernate.connection.password"></property>
```

Contoh tersebut menggunakan pengguna `root` tanpa kata sandi. Ubah jika konfigurasi MySQL pada komputer berbeda.

## 🚀 Instalasi dan Menjalankan Aplikasi

### 1. Mengunduh repository

```bash
git clone https://github.com/rapiii123/RuangTugas.git
```

### 2. Masuk ke folder proyek

```bash
cd RuangTugas
```

Buka folder proyek menggunakan Visual Studio Code atau NetBeans.

### 3. Menyiapkan database

Pastikan MySQL aktif, kemudian buat database `ruangtugas` dan tabel `tugas` sesuai petunjuk sebelumnya.

### 4. Memeriksa konfigurasi

Pastikan `hibernate.cfg.xml` berisi alamat database, nama pengguna, dan kata sandi yang benar.

### 5. Melakukan kompilasi

Jalankan perintah berikut pada terminal di folder utama proyek:

```bash
mvn clean compile
```

### 6. Menjalankan aplikasi

Jalankan aplikasi menggunakan konfigurasi Maven yang tersedia:

```bash
mvn exec:java
```

Aplikasi juga dapat dijalankan melalui class utama `RuangTugas.java` dari IDE dengan konfigurasi proyek yang sesuai.

> **Pemecahan masalah:** Jika muncul pesan koneksi ditolak (*connection refused*), periksa apakah MySQL sudah aktif dan konfigurasi koneksi database sudah benar.

## 📄 Fitur Cetak Laporan PDF

RuangTugas menyediakan fitur pembuatan laporan daftar tugas dalam format PDF menggunakan JasperReports.

Alur pembuatan laporan:
1. Pengguna membuka halaman **Daftar Tugas**.
2. Pengguna menekan tombol **Cetak Laporan**.
3. Aplikasi mengambil daftar tugas melalui `TugasService`.
4. `JasperReportService` membaca template `laporan_tugas.jrxml`.
5. JasperReports mengompilasi template laporan.
6. Data tugas dimasukkan menggunakan `JRBeanCollectionDataSource`.
7. Template diisi dengan data dan parameter laporan.
8. Hasil laporan diekspor menjadi PDF.
9. Pengguna memilih lokasi penyimpanan file PDF.

Laporan memuat:
- ID tugas.
- Nama tugas.
- Mata kuliah.
- Deadline.
- Status pengerjaan.
- Total jumlah tugas.

Lokasi file terkait:

```text
src/main/java/ruangtugas/JasperReportService.java
src/main/resources/reports/laporan_tugas.jrxml
```

## 🧑‍💻 Pengembangan dan Kontribusi

Untuk menyimpan perubahan ke repository GitHub, gunakan perintah berikut:

```bash
git status
git add .
git commit -m "Memperbarui aplikasi RuangTugas"
git push
```

Periksa perubahan dan jalankan aplikasi sebelum mengirimkan commit ke repository.

## 👨‍💻 Pengembang

**Muhammad Rafi Baihaqi**

RuangTugas dikembangkan sebagai proyek aplikasi desktop Java untuk membantu mahasiswa mengelola tugas perkuliahan, memantau tenggat waktu, dan melihat status pengerjaan tugas.

Repository GitHub:  
https://github.com/rapiii123/RuangTugas

---

<p align="center">
  <strong>RuangTugas</strong><br>
  Kelola Tugas, Atur Waktu, Selesaikan Target.
</p>
