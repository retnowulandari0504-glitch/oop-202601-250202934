package id.ac.upb.asetpinjam.factory;

import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;

public final class AsetFactory {

    private AsetFactory() {
    }

    public static Aset buat(JenisAset jenis, String kode, String nama, String... atribut) {
        if (jenis == null) {
            throw new IllegalArgumentException("Jenis aset tidak boleh null");
        }
        switch (jenis) {
            case RUANG:
                periksaJumlah(atribut, 1);
                return new Ruang(kode, nama, angka(atribut[0]));
            case LAPTOP:
                periksaJumlah(atribut, 2);
                return new Laptop(kode, nama, atribut[0], atribut[1]);
            case ALAT_LAB:
                periksaJumlah(atribut, 2);
                return new AlatLab(kode, nama, atribut[0], risiko(atribut[1]));
            default:
                throw new IllegalArgumentException("Jenis aset tidak dikenal: " + jenis);
        }
    }

    private static void periksaJumlah(String[] atribut, int diharapkan) {
        if (atribut == null || atribut.length != diharapkan) {
            throw new IllegalArgumentException(
                    "Jumlah atribut harus " + diharapkan);
        }
    }

    private static int angka(String s) {
        if (s == null) {
            throw new IllegalArgumentException("Angka tidak boleh null");
        }
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Angka tidak valid: " + s, e);
        }
    }

    private static TingkatRisiko risiko(String s) {
        if (s == null) {
            throw new IllegalArgumentException("Tingkat risiko tidak boleh null");
        }
        try {
            return TingkatRisiko.valueOf(s.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Tingkat risiko tidak valid: " + s, e);
        }
    }
}