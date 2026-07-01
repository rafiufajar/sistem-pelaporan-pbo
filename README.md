# Sistem Pelaporan Fasilitas JavaFX

Aplikasi desktop JavaFX + Maven untuk mengelola fasilitas, laporan kerusakan, perbaikan, dan ekspor PDF.

## Fitur utama
- Login sederhana dengan akun pengguna dari database
- Dashboard ringkas
- Manajemen fasilitas
- Pengelolaan laporan kerusakan
- Riwayat perbaikan
- Ekspor dan baca file PDF

## Koneksi database
Aplikasi menghubungkan ke MySQL PHPMyAdmin menggunakan konfigurasi default:
- Host: localhost
- Database: sistem_pelaporan
- User: root
- Password: kosong

Jika berbeda, jalankan aplikasi dengan argumen sistem:
- `-Ddb.url=jdbc:mysql://localhost:3306/sistem_pelaporan?useSSL=false&serverTimezone=UTC`
- `-Ddb.user=root`
- `-Ddb.password=your_password`

## Jalankan
```bash
mvn javafx:run
```

## Build
```bash
mvn clean package
```
