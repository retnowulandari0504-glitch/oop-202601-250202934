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