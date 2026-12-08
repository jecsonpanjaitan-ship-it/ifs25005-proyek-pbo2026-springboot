package org.delcom.jeckspringbootulos.domain.exception;

public class EntityNotFoundException extends DomainException {

    public EntityNotFoundException(String entity, Object id) {
        super(entity + " tidak ditemukan: " + id);
    }
}
