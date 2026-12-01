package org.delcom.ifs25007springbootcashflow.domain.exception;

/** Entitas tidak ditemukan berdasarkan ID. */
public class EntityNotFoundException extends DomainException {

    private static final long serialVersionUID = 1L;

    public EntityNotFoundException(String entity, Object id) {
        super(entity + " dengan ID " + id + " tidak ditemukan");
    }
}
