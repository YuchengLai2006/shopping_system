package controller;

public class MainController {
    private AccountController accountController;
    private AuthController authController;
    private CartController cartController;
    private InventoryController inventoryController;
    private OrderController orderController;
    private ProductController productController;
    private ReturnController returnController;
    private ShopController shopController;

    MainController(AccountController accountController,
                   AuthController authController,
                   CartController cartController,
                   InventoryController inventoryController,
                   OrderController orderController,
                   ProductController productController,
                   ReturnController returnController,
                   ShopController shopController
    ){
        this.accountController = accountController;
        this.authController = authController;
        this.cartController = cartController;
        this.inventoryController = inventoryController;
        this.orderController = orderController;
        this.productController = productController;
        this.returnController = returnController;
        this.shopController = shopController;
    }

    public void mainLoop(){
        //todo
    }
}
