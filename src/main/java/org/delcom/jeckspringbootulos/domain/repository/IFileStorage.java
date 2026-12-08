package org.delcom.jeckspringbootulos.domain.repository;

public interface IFileStorage {

    /** Menyimpan gambar dan mengembalikan path publik, misalnya /uploads/abc.png. */
    String store(String originalName, byte[] content);
}
