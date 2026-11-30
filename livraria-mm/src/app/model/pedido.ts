import { ItemCesta } from "./item-cesta";

export class Pedido {
    numero: number = 0;
    itens: ItemCesta[] = [];
    total: number = 0;
}
