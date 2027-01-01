package id.ac.upb.asetpinjam.api.peminjaman;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("week14")
class HariTerlambatTest {

    private final LocalDateTime batas = LocalDateTime.of(2026, 1, 10, 9, 0);

    private int hari(LocalDateTime kembali) {
        return PeminjamanService.hariTerlambat(batas, kembali);
    }

    @Test
    void tepatWaktuAtauLebihAwalTidakTerlambat() {
        assertEquals(0, hari(batas));
        assertEquals(0, hari(batas.minusHours(1)));
    }

    @Test
    void periodeYangSudahDimulaiDihitungSatuHari() {
        assertEquals(1, hari(batas.plusMinutes(1)));
        assertEquals(1, hari(batas.plusHours(24)));
        assertEquals(2, hari(batas.plusHours(25)));
    }
}
