package cli;
import cli.InputHandler;
import utils.Logger;
import utils.ValidationUtil;

public class MainMenu {
    public static void Login() {
        String User = InputHandler.GetUsernameOrPassword("請輸入帳號");
        Logger.debug(String.valueOf(User));
        String Password = InputHandler.GetUsernameOrPassword("請輸入密碼");
        Logger.debug(String.valueOf(Password));
    }
    public static void Sign(){
        String User = InputHandler.GetUsernameOrPassword("請輸入帳號");
        String Password = InputHandler.GetUsernameOrPassword("請輸入密碼");
    }
    public static void Show() {
        Logger.trace(
                "=====主選單=====\n" +
                "01.登入\n" +
                "02.註冊\n" +
                "03.離開\n"
        );
        int num=InputHandler.ReadIntRange("請輸入1~3:",1,3);
        Logger.debug(String.valueOf(num));
        switch (num){
            case 1: Login();
            case 2: Sign();
            case 3: break;
        }
    }
}
