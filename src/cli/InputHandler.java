package cli;
import utils.Logger;
import utils.ValidationUtil;
import java.util.Scanner;

public class InputHandler {
    private static final Scanner scanner = new Scanner(System.in);

    public static String ReadLine(String prompt){
        Logger.trace(prompt);
        return  scanner.nextLine();
    }

    public static int ReadIntRange(String prompt,int min,int max){  //讀取事件選擇 prompt要顯示的字
        while(true){
            String input = ReadLine(prompt);
            if(ValidationUtil.is_Int(input)) {
                int value = Integer.parseInt(input);
                if(ValidationUtil.is_IntInRange(value,min,max))return value;
                Logger.trace("請輸入"+min+"到"+max+"之間的數字");
            }
        }
    }

    public static String GetUsernameOrPassword(String prompt){
        while (true){
            String input = ReadLine(prompt);
            if(ValidationUtil.is_PasswordOrUsernameCompliant(input))return input;
            Logger.trace("請勿輸入空格or空值");
        }
    }
}
