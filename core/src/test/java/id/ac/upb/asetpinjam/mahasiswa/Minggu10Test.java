package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import org.junit.jupiter.api.Test;

class Minggu10Test {

    @Test
    void factoryRuangMengisiKapasitas() {
        Aset a = AsetFactory.buat(JenisAset.RUANG, "R-2", "Lab Komputer", "40");
        assertThat(a).isInstanceOf(Ruang.class);
        assertThat(((Ruang) a).getKapasitas()).isEqualTo(40);
    }

    @Test
    void factoryLaptopMengisiNomorInventaris() {
        Aset a = AsetFactory.buat(JenisAset.LAPTOP, "L-2", "Laptop B", "i5/16GB", "INV-9");
        assertThat(a).isInstanceOf(Laptop.class);
        assertThat(((Laptop) a).getNomorInventaris()).isEqualTo("INV-9");
    }

    @Test
    void factoryAlatLabMengisiRisiko() {
        Aset a = AsetFactory.buat(JenisAset.ALAT_LAB, "T-2", "Osiloskop", "Lab Elektro", "TINGGI");
        assertThat(a).isInstanceOf(AlatLab.class);
        assertThat(((AlatLab) a).getTingkatRisiko()).isEqualTo(TingkatRisiko.TINGGI);
    }

    @Test
    void factoryMenolakJenisNull() {
        assertThatThrownBy(() -> AsetFactory.buat(null, "X", "Y"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void factoryMenolakJumlahAtributSalah() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.LAPTOP, "L-1", "L", "hanya-satu"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void factoryMenolakKapasitasBukanAngka() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "banyak"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void factoryMenolakTingkatRisikoTidakDikenal() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "A", "Lab", "SANGAT-TINGGI"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void layananDendaMemakaiStrategiYangDisuntikkan() {
        Aset a = new Ruang("R-1", "Aula", 10);
        assertThat(new LayananDenda((aset, hari) -> 99L).hitung(a, 5)).isEqualTo(99L);
    }

    @Test
    void layananDendaFlatSamaDenganAsetHitungDenda() {
        Aset a = new Ruang("R-1", "Aula", 10);
        assertThat(new LayananDenda(new DendaFlat()).hitung(a, 4)).isEqualTo(a.hitungDenda(4));
    }

    @Test
    void dendaProgresifLebihBesarUntukKeterlambatanLama() {
        Aset a = new Ruang("R-1", "Aula", 10);
        assertThat(new LayananDenda(new DendaProgresif()).hitung(a, 30))
                .isGreaterThan(a.hitungDenda(30));
    }

    @Test
    void layananDendaMenolakStrategiNull() {
        assertThatThrownBy(() -> new LayananDenda(null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}