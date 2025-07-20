package com.congeplus.auth.entities;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "user")

@Getter
@Setter

public class User implements UserDetails{
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    
    @Column(name = "userId")

    private UUID userId;
    
    @Column(name = "username", length = 45, nullable = false )
    private String username;

    @Column(name = "email", length = 45, nullable = false, unique = true)

    private String email;


    @Column(name = "password", nullable = false)
    private String password;
    
    @Enumerated(EnumType.STRING)
    private Role role; 

    @ManyToOne
    @JoinColumn(name = "manager_id")
    private User manager;

    private Boolean user_status;
    private Boolean account_status;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role.name()));
    }

    @JsonIgnore
    @Override
    public String getUsername(){
        return this.email;
    }

    @JsonIgnore
    @Override
    public boolean isAccountNonExpired() {
        return UserDetails.super.isAccountNonExpired();
    }

    @JsonIgnore
    @Override
    public boolean isAccountNonLocked() {
        return UserDetails.super.isAccountNonLocked();
    }

    @JsonIgnore
    @Override
    public boolean isEnabled() {
        return UserDetails.super.isEnabled();
    }

    @JsonIgnore
    @Override
    public String getPassword() {
        return this.password;
    }

    @JsonIgnore

    public UUID getManagerId() {
        return this.manager.userId;
    }

    @JsonIgnore

    public Role getRole() {
        return this.role;
    }

    @JsonIgnore

    public boolean getUser_status() {
        return this.user_status;
    }

    @JsonIgnore

    public boolean getAccount_status() {
        return this.account_status;
    }

    @JsonIgnore
    @Override
    public boolean isCredentialsNonExpired() {
        return UserDetails.super.isCredentialsNonExpired();
    }
}
