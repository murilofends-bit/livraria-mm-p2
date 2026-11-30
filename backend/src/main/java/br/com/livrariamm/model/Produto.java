package br.com.livrariamm.model;

import jakarta.persistence.*;

/** Um livro da loja. */
@Entity
@Table(name = "produto")
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer codigo;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(length = 150)
    private String autor;

    @Column(length = 1000)
    private String descritivo;

    private double valor;
    private double valorPromo;
    private int estoque;
    private int destaque;

    /** Preço que vale na venda: o promocional, se tiver. */
    public double precoVenda() {
        return valorPromo > 0 ? valorPromo : valor;
    }

    public static Produto vazio() {
        Produto p = new Produto();
        p.codigo = 0;
        return p;
    }

    public Integer getCodigo() { return codigo; }
    public void setCodigo(Integer codigo) { this.codigo = codigo; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }
    public String getDescritivo() { return descritivo; }
    public void setDescritivo(String descritivo) { this.descritivo = descritivo; }
    public double getValor() { return valor; }
    public void setValor(double valor) { this.valor = valor; }
    public double getValorPromo() { return valorPromo; }
    public void setValorPromo(double valorPromo) { this.valorPromo = valorPromo; }
    public int getEstoque() { return estoque; }
    public void setEstoque(int estoque) { this.estoque = estoque; }
    public int getDestaque() { return destaque; }
    public void setDestaque(int destaque) { this.destaque = destaque; }
}
