package com.congeplus.congesplus.dto;

import com.congeplus.congesplus.model.Gender;
import com.congeplus.congesplus.model.Role;
import com.congeplus.congesplus.model.User;

public class UserProfileDTO {



    private String nom;
    private String email;
    private Role role;
    private Gender gender;
    private String managerNom;

    public UserProfileDTO(User user) {
        this.nom = user.getNom();
        this.email = user.getEmail();
        this.role = user.getRole();
        this.gender = user.getGender();
        this.managerNom = (user.getManager() != null) ? user.getManager().getNom() : null;
    }

    // Getters
    public String getNom() {
        return nom;
    }

    public String getEmail() {
        return email;
    }

    public Role getRole() {
        return role;
    }

    public Gender getGender() {
        return gender;
    }

    public String getManagerNom() {
        return managerNom;
    }

}