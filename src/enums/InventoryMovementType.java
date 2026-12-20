package enums;

public enum InventoryMovementType {
    RESTOCK,  //商品補貨
    REDUCE,   //人工減少庫存
    ORDER,    //確認下單時扣除庫存
    CANCEL    //取消未出貨訂單時恢復庫存
}

