package com.congeplus.congesplus.model;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Embeddable
public class SoldeId implements Serializable {

    private UUID userId;
    private Integer typeId;

    public SoldeId() {}

    public SoldeId(UUID userId, Integer typeId) {
        this.userId = userId;
        this.typeId = typeId;
    }

    // Getters & Setters

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public Integer getTypeId() {
        return typeId;
    }

    public void setTypeId(Integer typeId) {
        this.typeId = typeId;
    }

    // equals & hashCode nécessaires pour clé composite

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SoldeId)) return false;
        SoldeId that = (SoldeId) o;
        return Objects.equals(userId, that.userId) &&
               Objects.equals(typeId, that.typeId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, typeId);
    }
}
