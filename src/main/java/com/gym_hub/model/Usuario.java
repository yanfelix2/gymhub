package com.gym_hub.model;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "tb_usuarios")

public class Usuario implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    @Email
    @Column(unique = true)
    private String email;

    @Size(min = 8, message = "A senha deve conter no mínimo 8 caracteres")
    private String senha;

    @Enumerated(EnumType.STRING)
    private TipoUsuario tipo;

    private Boolean ativo = true;



    private LocalDate dataNascimento;
    private Double peso;
    private Double altura;
    private String condicoesSaude;
    private String celular;
    private String cref;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String fotoPerfil;


    public Usuario() {
    }

    public Usuario(Long id, String nome, String email, String senha, TipoUsuario tipo, Boolean ativo, LocalDate dataNascimento, Double peso, Double altura, String condicoesSaude, String celular, String cref, String fotoPerfil) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.tipo = tipo;
        this.ativo = ativo;
        this.dataNascimento = dataNascimento;
        this.peso = peso;
        this.altura = altura;
        this.condicoesSaude = condicoesSaude;
        this.celular = celular;
        this.cref = cref;
        this.fotoPerfil = fotoPerfil;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getSenha() {
        return senha;
    }

    public TipoUsuario getTipo() {
        return tipo;
    }

    public Boolean getAtivo() {
        return ativo;
    }



    public void setId(Long id) {
        this.id = id;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public void setTipo(TipoUsuario tipo) {
        this.tipo = tipo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }



    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public Double getPeso() {
        return peso;
    }

    public void setPeso(Double peso) {
        this.peso = peso;
    }

    public Double getAltura() {
        return altura;
    }

    public void setAltura(Double altura) {
        this.altura = altura;
    }

    public String getCondicoesSaude() {
        return condicoesSaude;
    }

    public void setCondicoesSaude(String condicoesSaude) {
        this.condicoesSaude = condicoesSaude;
    }

    public String getCelular() {
        return celular;
    }

    public void setCelular(String celular) {
        this.celular = celular;
    }

    public String getCref() {
        return cref;
    }

    public void setCref(String cref) {
        this.cref = cref;
    }

    public String getFotoPerfil() {
        return fotoPerfil;
    }

    public void setFotoPerfil(String fotoPerfil) {
        this.fotoPerfil = fotoPerfil;
    }


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Adicione esta proteção contra nulos
        if (this.tipo == null) {
            System.out.println(">>> ERRO: O tipo do usuário está NULO no banco!");
            return List.of();
        }

        String roleName = "ROLE_" + this.tipo.name();
        System.out.println(">>> DEBUG: Gerando autoridade: " + roleName);
        return List.of(new SimpleGrantedAuthority(roleName));
    }



    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public String getPassword() {
        return senha;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
