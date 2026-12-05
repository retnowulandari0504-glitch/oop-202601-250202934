# Catatan Minggu 09: Penanganan Pengecualian

## Yang saya kerjakan
Saya mengisi pesan pada tiga exception domain (`StatusTidakSahException`, `PeminjamanBentrokException`, `KuotaHabisException`) supaya menyebut data yang relevan: status asal dan tujuan, kode aset, serta id peminjam dan angka kuota. Saya mengisi `Peminjaman.ubahStatus` dengan tabel transisi sesuai `docs/aturan-bisnis.md`, dan `JadwalPeminjaman.ajukan` yang memeriksa bentrok dan kuota laptop sebelum menambah ke daftar. Saya juga menulis dua file tes sendiri, `Minggu09KeputusanTest` dan `Minggu09LanjutanTest`, untuk membuktikan keputusan desain saya.

## Keputusan desain
Keputusan lengkap ada di `docs/asumsi.md`, entri A-03 sampai A-06.
- DIAJUKAN tidak dihitung dalam kuota laptop, karena pengajuan belum tentu disetujui (A-03).
- DITOLAK, DIBATALKAN, dan DIKEMBALIKAN tidak menempati jadwal. DIAJUKAN, DISETUJUI, DIPINJAM, dan TERLAMBAT menempati jadwal (A-04).
- TERLAMBAT tidak dihitung kuota mengikuti aturan dosen, walau itu celah karena laptop masih dipegang (A-05).
- DIAJUKAN tidak bisa langsung DIBATALKAN karena tidak ada di tabel transisi (A-06).
- Semua pemeriksaan di `ajukan` dilakukan sebelum `daftar.add`, sehingga jadwal tidak berubah jika terjadi exception. Begitu juga `ubahStatus`, yang memeriksa sebelum mengubah status.
- Method `bentrok` dari Minggu 7 tidak saya ubah. `ajukan` memakai pemeriksaan sendiri yang memperhitungkan status.

## Kendala
- Error kompilasi karena saya memakai nama getter yang salah (`getId()`, `getNim()`). Ternyata `Peminjam` adalah record, sehingga aksesornya `id()`. Saya menemukannya dengan melihat isi `Peminjam.java` lewat terminal.
-Keulitan mencari file `JadwalPeminjaman.java` sempat tersalin ke folder `model` dan menyebabkan error `duplicate class`. Saya menghapus salinan itu dan menutup tab lamanya.
- File `Peminjam.java` sempat terhapus dan saya pulihkan dengan `git restore` pada satu file saja.

## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: `Peminjaman.ubahStatus`, `JadwalPeminjaman.ajukan` beserta method bantunya, pesan tiga exception, `Minggu09KeputusanTest`, `Minggu09LanjutanTest`, dan draf entri A-03 sampai A-06 di `asumsi.md`.
- Prompt utama:
  1. "Minggu ke-9: Penanganan Pengecualian ... (tugas dari dosen)"
  2. "dimana bagian salahnya. dan kode yang benar bagaimana" (disertai hasil uji.ps1)
  3. "buatkan kodenya serta dengan letak-letaknya dimana"
- Yang saya ubah atau tolak dari saran AI, dan alasannya:
  - Draf pertama tabel transisi dari AI salah: mengizinkan DIAJUKAN ke DIBATALKAN dan belum punya TERLAMBAT. Saya cocokkan dengan `aturan-bisnis.md` lalu memakai tabel yang benar.
  - Nama getter `Peminjam` yang ditebak AI (`getId`, `getNim`) salah. Saya periksa kodenya sendiri dan memakai `id()`.
  - Format bagian "Minggu 9" yang AI usulkan untuk `asumsi.md` tidak sesuai format dosen. Saya ganti dengan entri A-NN lima kolom.
  - Semua kode saya jalankan lewat `uji.ps1` dan baru saya terima setelah tes hijau.
-  Satu hal yang saya pahami lebih baik sekarang: pemeriksaan harus dilakukan sebelum mengubah state. Di `ubahStatus` dan `ajukan`, exception dilempar sebelum `status` diubah atau `daftar.add` dipanggil, sehingga saat gagal objek tetap seperti semula dan tesnya bisa membuktikan itu.