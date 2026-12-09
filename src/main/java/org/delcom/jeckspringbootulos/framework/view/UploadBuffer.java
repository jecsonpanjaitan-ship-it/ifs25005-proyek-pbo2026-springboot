package org.delcom.jeckspringbootulos.framework.view;

import java.util.concurrent.atomic.AtomicReference;
import org.delcom.jeckspringbootulos.domain.repository.IFileStorage;

/** Penampung satu berkas unggahan (nama + isi) yang aman antar-thread. */
final class UploadBuffer {

    private static final class Entry {
        private final String name;
        private final byte[] data;

        private Entry(String name, byte[] data) {
            this.name = name;
            this.data = data;
        }
    }

    private final AtomicReference<Entry> current = new AtomicReference<>();

    void accept(String fileName, byte[] data) {
        current.set(new Entry(fileName, data));
    }

    boolean isEmpty() {
        return current.get() == null;
    }

    /** Menyimpan berkas ke storage dan mengembalikan path-nya; null bila belum ada unggahan. */
    String storeIn(IFileStorage storage) {
        Entry entry = current.get();
        return entry == null ? null : storage.store(entry.name, entry.data);
    }
}