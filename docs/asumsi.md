# Asumsi dan Keputusan Desain

Isi bagian ini sendiri. Satu entri per keputusan. Dinilai dari kejelasan alasan dan konsistensi dengan kode dan tes Anda,
bukan dari jawaban "benar".

Format tiap entri:

```
## A-NN: judul singkat
- Pertanyaan: ...
- Keputusan: ...
- Alasan: ...
- Dampak ke kode: ... (kelas/metode)
- Tes yang membuktikan: ... (nama tes di folder mahasiswa/)
```

## Aturan ambigu dari docs/aturan-bisnis.md

Salin setiap pertanyaan ambigu (nomor 1 sampai 7) ke sini dan jawab. 


## A-01: batas waktu bentrok
- Pertanyaan: 09:00-11:00 dan 11:00-13:00 pada aset yang sama bentrok atau tidak?
- Keputusan: Tidak bentrok.
- Alasan: Rentang saya perlakukan setengah terbuka (mulai, selesai), sehingga peminjaman yang berakhir tepat saat peminjaman lain mulai tidak berbagi waktu. Aset bisa langsung dipakai peminjam berikutnya.
- Dampak ke kode: `JadwalPeminjaman.bentrok`: bentrok jika aset sama dan `baru.mulai < lama.selesai` dan `lama.mulai < baru.selesai`, memakai `isBefore` (ketat).
- Tes yang membuktikan: `BatasBentrokTest.selesaiSamaDenganMulai` dan `BatasBentrokTest.mulaiSamaDenganSelesaiLamaTidakBentrokDariArahSebaliknya`.


## Asumsi lain

Tambahkan di sini keputusan lain yang Anda ambil: rumus denda progresif, perubahan skema database, format error API, dan seterusnya.
## A-02: Rumus Denda Progresif
- Pertanyaan: bagaimana rumus `DendaProgresif`?
- Keputusan: hari 1 sampai 7 sama dengan flat; tiap hari setelah hari ke-7 ditambah 50% tarif harian.
- Alasan: sederhana, tidak pernah lebih murah dari flat, tidak turun saat hari bertambah, dan pada hari ke-30 lebih mahal dari flat.
- Dampak ke kode: `DendaProgresif.hitung`.
- Tes yang membuktikan: `Minggu05AbstraksiTest.dendaProgresifMemenuhiSyaratMinimal` (tes dosen).

## A-03: DIAJUKAN dan kuota laptop
- Pertanyaan: Apakah peminjaman berstatus DIAJUKAN dihitung dalam kuota laptop?
- Keputusan: Tidak. Kuota hanya menghitung DISETUJUI dan DIPINJAM.
- Alasan: Aturan pasti nomor 5 membatasi kuota pada laptop yang aktif (DISETUJUI atau DIPINJAM). Pengajuan belum tentu disetujui, jadi belum boleh menghabiskan jatah peminjam.
- Dampak ke kode: `JadwalPeminjaman.dihitungKuota` dan pemeriksaan kuota di `JadwalPeminjaman.ajukan`.
- Tes yang membuktikan: `Minggu09LanjutanTest.diajukanTidakMenghabiskanKuota` dan `Minggu09LanjutanTest.ajukanGagalKarenaKuotaTidakMengubahJadwal`.

## A-04: status yang masih menempati jadwal
- Pertanyaan: Apakah peminjaman DITOLAK atau DIBATALKAN masih menempati jadwal aset?
- Keputusan: Tidak. DIKEMBALIKAN juga tidak. DIAJUKAN, DISETUJUI, DIPINJAM, dan TERLAMBAT tetap menempati jadwal.
- Alasan: Aset yang ditolak, dibatalkan, atau sudah kembali bebas dipakai orang lain. DIAJUKAN menempati jadwal supaya dua pengajuan pada slot yang sama tidak lolos bersamaan. TERLAMBAT menempati jadwal karena aset masih dipegang peminjam.
- Dampak ke kode: `JadwalPeminjaman.menempatiJadwal`, dipakai di `JadwalPeminjaman.ajukan`. Method `bentrok` dari Minggu 7 tidak memeriksa status dan sengaja tidak diubah.
- Tes yang membuktikan: `Minggu09KeputusanTest.ditolakTidakMenempatiJadwal`, `Minggu09KeputusanTest.dibatalkanTidakMenempatiJadwal`, `Minggu09KeputusanTest.diajukanMenempatiJadwalDanBentrokMelempar`, dan `Minggu09LanjutanTest.dikembalikanTidakMenempatiJadwal`.

## A-05: TERLAMBAT dan kuota (celah aturan)
- Pertanyaan: Laptop berstatus TERLAMBAT masih dipegang peminjam. Apakah dihitung dalam kuota?
- Keputusan: Tidak, mengikuti aturan pasti yang hanya menyebut DISETUJUI dan DIPINJAM.
- Alasan: Aturan dosen dipakai tes, jadi saya ikuti. Ini celah yang saya sadari: peminjam yang terlambat bisa mengajukan laptop lagi. Perbaikannya adalah menambahkan TERLAMBAT ke `dihitungKuota`, tetapi itu mengubah aturan pasti.
- Dampak ke kode: `JadwalPeminjaman.dihitungKuota`.
- Tes yang membuktikan: `Minggu09LanjutanTest.terlambatTidakDihitungKuota` (mendokumentasikan perilaku saat ini).

## A-06: DIAJUKAN langsung DIBATALKAN
- Pertanyaan: Bolehkah pengajuan yang belum disetujui langsung dibatalkan?
- Keputusan: Tidak. Perpindahan itu melempar `StatusTidakSahException` dan status tetap DIAJUKAN.
- Alasan: Tabel transisi di aturan bisnis hanya mengizinkan DIAJUKAN ke DISETUJUI atau DITOLAK. Keterbatasannya: peminjam tidak bisa menarik pengajuan sendiri sebelum diproses petugas.
- Dampak ke kode: tabel `TRANSISI` di `Peminjaman.ubahStatus`.
- Tes yang membuktikan: `Minggu09LanjutanTest.diajukanTidakBisaLangsungDibatalkan` dan `Minggu09KeputusanTest.transisiTidakSahTidakMengubahStatus`.

## A-07: cara menghitung hari terlambat
- Pertanyaan: Terlambat kurang dari 24 jam dihitung berapa hari?
- Keputusan: Setiap periode 24 jam yang sudah dimulai dihitung satu hari.
- Alasan: Keterlambatan sekecil apa pun tetap berdampak, dan aturannya mudah dihitung.
- Dampak ke kode: `PeminjamanService.hariTerlambat`.
- Tes yang membuktikan: `HariTerlambatTest` (di api/src/test, paket peminjaman).
