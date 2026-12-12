# Catatan Minggu 10: Perancangan Pola dan Testing

## Yang saya kerjakan
- Saya mengisi AsetFactory membuat objek Ruang, Laptop, dan AlatLab dibuat
- lewat satu pintu sesuai JenisAset. Saya juga mengubah LayananDenda agar menerima AturanDenda lewat konstruktor, lalu menghitungan denda ke strategi denda. Terakhir saya menulis 11 tes sendiri di Minggu10Test.java.

## Keputusan desain
- IllegalArgumentException, supaya pemanggil hanya perlu menangani satu jenis error.
- LayananDenda menolak strategi null di konstruktor, supaya kesalahan
  ketahuan sejak objek dibuat, bukan saat denda dihitung.
- Strategi dibuat final dan disuntikkan lewat konstruktor, jadi LayananDenda tidak bergantung pada DendaFlat atau DendaProgresif secara langsung.

## Kendala
- Skrip uji.ps1 diblokir execution policy PowerShell
- File Minggu10PatternTest.java sempat tertimpa kode lain sehingga paket dan
  nama kelasnya salah. Saya kembalikan isinya sesuai soal.
- Tombol Run Code (Code Runner) memunculkan 69 error karena tidak memakai
  Maven. Lalu saya menjalankan tes lewat mvn.

## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: AsetFactory, LayananDenda, kerangka Minggu10Test,
  dan pemecahan error terminal.
- Prompt utama:
  1. Menempel soal minggu 10 beserta kode Minggu10PatternTest, lalu bertanya
     apakah AsetFactory.java dan LayananDenda.java sama dengan Aset.java.
  2. "bagaimana solusinya biar tidak merah" (dengan screenshot AsetFactory.java),
     lalu "buatkan kode yang benar utk aset factory dan layanan denda".
  3. Menempel output error terminal (execution policy PowerShell, Code Runner
     dengan 69 error, dan package mismatch di Minggu10PatternTest) dan meminta langkah perbaikannya.
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Kode Minggu10Test dari AI sempat tertukar dengan Minggu10PatternTest sehingga paket dan nama kelasnya salah. Lalu dikembalikan Minggu10PatternTest sesuai soal dosen karena file itu tidak boleh diubah, lalu membuat ulang Minggu10Test difolder mahasiswa. Saya juga tidak memakai tombol Run Code karena hasilnya error, tetapi menjalankan tes lewat Maven.
- Satu hal yang saya pahami lebih baik sekarang:
  Factory menyatukan pembuatan objek Ruang, Laptop, dan AlatLab di satu tempat sehingga validasi masukan tidak tersebar. Strategy membuat aturan denda bisa diganti lewat konstruktor tanpa mengubah LayananDenda. Saya juga paham tes perlu menguji kasus gagal (masukan salah, strategi null), karena di situlah objek rusak bisa lolos ke sistem, dan bahwa tes JUnit harus dijalankan lewat Maven supaya dependensinya ditemukan.