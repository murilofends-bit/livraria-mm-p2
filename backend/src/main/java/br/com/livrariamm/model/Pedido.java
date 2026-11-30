package br.com.livrariamm.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedido")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer codigoPedido;

    private double valorTotal;
    private String entrega;
    private String obs;
    private String email;
    private LocalDateTime dataPedido;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("codigoItemPedido")
    private List<ItemPedido> itens = new ArrayList<>();

    public static Pedido vazio() {
        Pedido p = new Pedido();
        p.codigoPedido = 0;
        return p;
    }

    public Integer getCodigoPedido() { return codigoPedido; }
    public void setCodigoPedido(Integer codigoPedido) { this.codigoPedido = codigoPedido; }
    public double getValorTotal() { return valorTotal; }
    public void setValorTotal(double valorTotal) { this.valorTotal = valorTotal; }
    public String getEntrega() { return entrega; }
    public void setEntrega(String entrega) { this.entrega = entrega; }
    public String getObs() { return obs; }
    public void setObs(String obs) { this.obs = obs; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public LocalDateTime getDataPedido() { return dataPedido; }
    public void setDataPedido(LocalDateTime dataPedido) { this.dataPedido = dataPedido; }
    public List<ItemPedido> getItens() { return itens; }
    public void setItens(List<ItemPedido> itens) { this.itens = itens; }
}
