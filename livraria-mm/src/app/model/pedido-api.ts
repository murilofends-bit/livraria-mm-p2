// formato do pedido que a API recebe e devolve
export interface ItemPedidoApi {
  codigoItemPedido?: number;
  codigoProduto: number;
  nome?: string;
  quantidade: number;
  valorUnitario?: number;
  valorTotal?: number;
}

export interface PedidoApi {
  codigoPedido?: number;
  valorTotal?: number;
  entrega: string;
  obs: string;
  email: string;
  dataPedido?: string;
  itens: ItemPedidoApi[];
}
