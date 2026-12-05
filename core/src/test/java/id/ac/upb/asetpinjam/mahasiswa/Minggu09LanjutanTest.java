package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.TestSupport;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Tes keputusan Minggu 9 yang berkaitan dengan kuota dan status (lihat docs/asumsi.md). */
@Tag("week9")
class Minggu09LanjutanTest {

    private final int kuota = Varian.aktif().kuotaLaptop;
    private final Peminjam budi = TestSupport.peminjam("P-BUDI");

    /** Menambah n laptop milik budi ke jadwal, masing-masing dibawa melalui langkah status. */
    private void isiLaptop(JadwalPeminjaman jadwal, StatusPeminjaman... langkah) {
        for (int i = 1; i <= kuota; i++) {
            Peminjaman p = pinjam("k" + i, budi, TestSupport.laptop("L-" + i), 8, 9);
            for (StatusPeminjaman s : langkah) {
                p.ubahStatus(s);
            }
            jadwal.tambah(p);
        }
    }

    @Test
    void diajukanTidakMenghabiskanKuota() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        isiLaptop(jadwal); // semua tetap DIAJUKAN

        assertThatCode(() -> jadwal.ajukan(pinjam("baru", budi, TestSupport.laptop("L-BARU"), 8, 9)))
                .doesNotThrowAnyException();
    }

    @Test
    void ajukanGagalKarenaKuotaTidakMengubahJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        isiLaptop(jadwal, StatusPeminjaman.DISETUJUI);

        assertThatThrownBy(() -> jadwal.ajukan(pinjam("lebih", budi, TestSupport.laptop("L-LEBIH"), 8, 9)))
                .isInstanceOf(KuotaHabisException.class);
        assertThat(jadwal.semuaUrutMulai()).hasSize(kuota);
    }

    @Test
    void terlambatTidakDihitungKuota() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        isiLaptop(jadwal, StatusPeminjaman.DISETUJUI, StatusPeminjaman.DIPINJAM, StatusPeminjaman.TERLAMBAT);

        assertThatCode(() -> jadwal.ajukan(pinjam("baru", budi, TestSupport.laptop("L-BARU"), 8, 9)))
                .doesNotThrowAnyException();
    }

    @Test
    void dikembalikanTidakMenempatiJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        Peminjaman lama = pinjam("lama", budi, TestSupport.ruang("R-1"), 9, 11);
        lama.ubahStatus(StatusPeminjaman.DISETUJUI);
        lama.ubahStatus(StatusPeminjaman.DIPINJAM);
        lama.ubahStatus(StatusPeminjaman.DIKEMBALIKAN);
        jadwal.tambah(lama);

        assertThatCode(() -> jadwal.ajukan(pinjam("baru", TestSupport.peminjam("P-ANI"), TestSupport.ruang("R-1"), 9, 11)))
                .doesNotThrowAnyException();
    }

    @Test
    void diajukanTidakBisaLangsungDibatalkan() {
        Peminjaman p = pinjam("x", budi, TestSupport.ruang("R-1"), 8, 9);

        assertThatThrownBy(() -> p.ubahStatus(StatusPeminjaman.DIBATALKAN))
                .isInstanceOf(StatusTidakSahException.class);
        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DIAJUKAN);
    }
}