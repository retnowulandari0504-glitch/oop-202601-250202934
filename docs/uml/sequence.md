# Sequence Diagram: Pengajuan Peminjaman

```mermaid
sequenceDiagram
    actor U as Peminjam
    participant P as Peminjaman
    participant A as Aset
    participant J as JadwalPeminjaman
    U->>P: new Peminjaman(id, peminjam, aset, mulai, selesai)
    U->>A: bisaDipinjam()
    A-->>U: true
    U->>J: bentrok(peminjamanBaru)
    alt tidak bentrok (sukses)
        J-->>U: false
        U->>J: tambah(baru)
    else bentrok
        J-->>U: true
        U-->>U: tolak pengajuan
    end
```

## Alur pengajuan lewat API (minggu 14)

```mermaid
sequenceDiagram
    actor U as Peminjam
    participant C as PeminjamanController
    participant S as PeminjamanService
    participant J as JadwalPeminjaman
    participant R as Repository
    U->>C: POST /api/peminjaman
    C->>S: ajukan(...)
    S->>R: cari peminjam, aset, dan peminjaman
    S->>J: ajukan(baru)
    alt jadwal bebas
        S->>R: simpan(baru)
        C-->>U: 201 DIAJUKAN
    else bentrok
        J-->>S: PeminjamanBentrokException
        C-->>U: 409
    end
```
