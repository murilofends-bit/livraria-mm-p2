package br.com.livrariamm.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

@Entity
@Table(name = "cliente")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer codigo;

    private String nome;
    private String telefone;
    private String cpf;
    private String endereco;

    /** Só é recebida do front, nunca devolvida no JSON. Fica salva com BCrypt. */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String senha;

    @Column(unique = true, nullable = false)
    private String email;

    private int ativo = 1;

    /** Resposta de "não encontrado"/"não deu certo": o front confere codigo <= 0. */
    public static Cliente vazio() {
        Cliente c = new Cliente();
        c.codigo = 0;
        return c;
    }

    public Integer getCodigo() { return codigo; }
    public void setCodigo(Integer codigo) { this.codigo = codigo; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }
    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public int getAtivo() { return ativo; }
    public void setAtivo(int ativo) { this.ativo = ativo; }
}
