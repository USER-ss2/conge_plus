package com.congeplus.congesplus.dto;

import com.congeplus.congesplus.model.Gender;
import com.congeplus.congesplus.model.Role;
import lombok.Data;

@Data
public class RegisterRequest {
    private String email;
    private String password;
    private String nom;
    private Role role;
    private Gender gender; 

}
