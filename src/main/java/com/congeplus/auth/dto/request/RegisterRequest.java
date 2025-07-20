package com.congeplus.auth.dto.request;
import java.util.UUID;

import com.congeplus.auth.entities.Role;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {
    private String username;
    private String email;
    private String password;
    private Role role;
    private UUID manager_id;
    private boolean account_status;
    private boolean user_status;

}