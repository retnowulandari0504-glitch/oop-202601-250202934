package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Tes keputusan Minggu 9 (lihat docs/asumsi.md). */
@Tag("week9")
class Minggu09KeputusanTest {

    private final Peminjam peminjam = new Peminjam("M1", "Budi");
    private final Aset ruangA = new Ruang("R1", "Ruang A", 30);

    private static LocalDateTime jam(int j, int m) {
        return LocalDateTime.of(2026, 11, 10, j, m);
    }

    private Peminjaman pinjam(String id, LocalDateTime mulai, LocalDateTime selesai) {
        return new Peminjaman(id, peminjam, ruangA, mulai, selesai);
    }

    @Test
    void ditolakTidakMenempatiJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(2);
        Peminjaman lama = pinjam("P1", jam(9, 0), jam(11, 0));
        lama.ubahStatus(StatusPeminjaman.DITOLAK);
        jadwal.tambah(lama);

        jadwal.ajukan(pinjam("P2", jam(9, 0), jam(11, 0)));

        assertThat(jadwal.semuaUrutMulai()).hasSize(2);
    }

    @Test
    void dibatalkanTidakMenempatiJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(2);
        Peminjaman lama = pinjam("P1", jam(9, 0), jam(11, 0));
        lama.ubahStatus(StatusPeminjaman.DISETUJUI);
        lama.ubahStatus(StatusPeminjaman.DIBATALKAN);
        jadwal.tambah(lama);

        jadwal.ajukan(pinjam("P2", jam(9, 0), jam(11, 0)));

        assertThat(jadwal.semuaUrutMulai()).hasSize(2);
    }

    @Test
    void diajukanMenempatiJadwalDanBentrokMelempar() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(2);
        jadwal.ajukan(pinjam("P1", jam(9, 0), jam(11, 0)));

        assertThatThrownBy(() -> jadwal.ajukan(pinjam("P2", jam(10, 0), jam(12, 0))))
                .isInstanceOf(PeminjamanBentrokException.class)
                .hasMessageContaining("R1");
        assertThat(jadwal.semuaUrutMulai()).hasSize(1);
    }

    @Test
    void transisiTidakSahTidakMengubahStatus() {
        Peminjaman p = pinjam("P1", jam(9, 0), jam(11, 0));
        StatusPeminjaman awal = p.getStatus();

        assertThatThrownBy(() -> p.ubahStatus(StatusPeminjaman.DIPINJAM))
                .isInstanceOf(StatusTidakSahException.class)
                .hasMessageContaining(awal.name())
                .hasMessageContaining("DIPINJAM");
        assertThat(p.getStatus()).isEqualTo(awal);
    }
}