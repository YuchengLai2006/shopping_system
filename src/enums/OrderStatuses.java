package enums;

public enum OrderStatuses {
    USER_PLACED_ORDER,     //用戶下單
    SHPO_CANCELS_ORDER,    //店鋪取消訂單
    USER_CANCELS_ORDER,    //用戶取消訂單
    PRODUCT_DELISTED,      //商品下架
    USER_ACCOUNT_DELETION, //用戶註銷
    SHOP_ACCOUNT_DELETION  //店鋪註銷
}
