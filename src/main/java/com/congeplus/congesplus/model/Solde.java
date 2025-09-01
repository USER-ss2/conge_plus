package com.congeplus.congesplus.model;

import jakarta.persistence.*;

@Entity
@Table(name = "solde")
public class Solde {

    @EmbeddedId
    private SoldeId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("userId")
    @JoinColumn(name = "id_user")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("typeId")
    @JoinColumn(name = "id_type")
    private Categorie categorie;

    @Column(nullable = false)
    private Integer solde;

    public Solde() {}

    // Getters & Setters

    public SoldeId getId() {
        return id;
    }

    public void setId(SoldeId id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Categorie getCategorie() {
        return categorie;
    }

    public void setCategorie(Categorie categorie) {
        this.categorie = categorie;
    }

    public Integer getSolde() {
        return solde;
    }

    public void setSolde(Integer solde) {
        this.solde = solde;
    }
}

