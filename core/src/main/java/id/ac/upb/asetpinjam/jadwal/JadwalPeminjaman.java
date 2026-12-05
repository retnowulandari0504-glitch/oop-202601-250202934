package id.ac.upb.asetpinjam.jadwal;

import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Jadwal peminjaman di memori.
 *
 * <p>Minggu 7: bentrok, semuaUrutMulai, perAset, hapus. Minggu 9: ajukan (melempar exception).
 * tambah() DISEDIAKAN dan sengaja TIDAK memeriksa apa pun.
 */
public class JadwalPeminjaman {

    private final List<Peminjaman> daftar = new ArrayList<>();
    private final int kuotaLaptop;

    public JadwalPeminjaman(int kuotaLaptop) {
        this.kuotaLaptop = kuotaLaptop;
    }

    protected int kuotaLaptop() {
        return kuotaLaptop;
    }

    protected List<Peminjaman> daftarMutable() {
        return daftar;
    }

    /** Menambah apa adanya tanpa pemeriksaan. */
    public void tambah(Peminjaman p) {
        daftar.add(p);
    }

    /**
     * True jika baru bentrok dengan peminjaman yang sudah ada untuk aset yang sama.
     * Di batas waktu (selesai sama dengan mulai) dianggap TIDAK bentrok.
     */
    public boolean bentrok(Peminjaman baru) {
        for (Peminjaman p : daftar) {
            boolean asetSama = p.getAset().getKode().equals(baru.getAset().getKode());
            boolean tumpangTindih = baru.getMulai().isBefore(p.getSelesai())
                    && p.getMulai().isBefore(baru.getSelesai());
            if (asetSama && tumpangTindih) {
                return true;
            }
        }
        return false;
    }

    /** Semua peminjaman, diurutkan menaik menurut waktu mulai. */
    public List<Peminjaman> semuaUrutMulai() {
        List<Peminjaman> hasil = new ArrayList<>(daftar);
        hasil.sort(Comparator.comparing(Peminjaman::getMulai));
        return hasil;
    }

    /** Peminjaman dikelompokkan menurut kode aset. */
    public Map<String, List<Peminjaman>> perAset() {
        Map<String, List<Peminjaman>> hasil = new HashMap<>();
        for (Peminjaman p : daftar) {
            hasil.computeIfAbsent(p.getAset().getKode(), k -> new ArrayList<>()).add(p);
        }
        return hasil;
    }

    /** Hapus peminjaman berdasarkan id. True jika ada yang terhapus. */
    public boolean hapus(String id) {
        return daftar.removeIf(p -> p.getId().equals(id));
    }

    /**
     * Periksa lalu tambahkan. Semua pemeriksaan dilakukan sebelum daftar diubah,
     * sehingga jadwal tidak berubah jika terjadi exception.
     * Bentrok: PeminjamanBentrokException. Kuota laptop habis: KuotaHabisException.
     */
    public void ajukan(Peminjaman baru) {
        // 1. Bentrok: aset sama, masih menempati jadwal, rentang tumpang tindih
        for (Peminjaman p : daftar) {
            boolean asetSama = p.getAset().getKode().equals(baru.getAset().getKode());
            boolean tumpangTindih = baru.getMulai().isBefore(p.getSelesai())
                    && p.getMulai().isBefore(baru.getSelesai());
            if (asetSama && menempatiJadwal(p) && tumpangTindih) {
                throw new PeminjamanBentrokException(baru.getAset().getKode());
            }
        }

        // 2. Kuota: hanya laptop, hanya status DISETUJUI atau DIPINJAM
        if (baru.getAset() instanceof Laptop) {
            String idBaru = idPeminjam(baru);
            long aktif = daftar.stream()
                    .filter(p -> p.getAset() instanceof Laptop)
                    .filter(p -> idPeminjam(p).equals(idBaru))
                    .filter(JadwalPeminjaman::dihitungKuota)
                    .count();
            if (aktif >= kuotaLaptop) {
                throw new KuotaHabisException(idBaru, kuotaLaptop);
            }
        }

        // 3. Mutasi paling akhir
        daftar.add(baru);
    }

    /** DITOLAK, DIBATALKAN, DIKEMBALIKAN tidak lagi menempati jadwal. */
    private static boolean menempatiJadwal(Peminjaman p) {
        StatusPeminjaman s = p.getStatus();
        return s != StatusPeminjaman.DITOLAK
                && s != StatusPeminjaman.DIBATALKAN
                && s != StatusPeminjaman.DIKEMBALIKAN;
    }

    /** Kuota hanya menghitung DISETUJUI dan DIPINJAM. */
    private static boolean dihitungKuota(Peminjaman p) {
        return p.getStatus() == StatusPeminjaman.DISETUJUI
                || p.getStatus() == StatusPeminjaman.DIPINJAM;
    }

    /** Identitas peminjam untuk kuota dan pesan exception. */
    private static String idPeminjam(Peminjaman p) {
        return p.getPeminjam().id();
    }
}