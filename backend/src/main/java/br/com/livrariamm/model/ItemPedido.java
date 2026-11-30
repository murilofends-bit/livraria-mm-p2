package br.com.livrariamm.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "item_pedido")
public class ItemPedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer codigoItemPedido;

    private int codigoProduto;
    private String nome;          // título do livro na hora da compra
    private int quantidade;
    private double valorUnitario;
    private double valorTotal;

    @ManyToOne
    @JoinColumn(name = "codigo_pedido")
    @JsonIgnore
    private Pedido pedido;

    public Integer getCodigoItemPedido() { return codigoItemPedido; }
    public void setCodigoItemPedido(Integer codigoItemPedido) { this.codigoItemPedido = codigoItemPedido; }
    public int getCodigoProduto() { return codigoProduto; }
    public void setCodigoProduto(int codigoProduto) { this.codigoProduto = codigoProduto; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }
    public double getValorUnitario() { return valorUnitario; }
    public void setValorUnitario(double valorUnitario) { this.valorUnitario = valorUnitario; }
    public double getValorTotal() { return valorTotal; }
    public void setValorTotal(double valorTotal) { this.valorTotal = valorTotal; }
    public Pedido getPedido() { return pedido; }
    public void setPedido(Pedido pedido) { this.pedido = pedido; }
}
