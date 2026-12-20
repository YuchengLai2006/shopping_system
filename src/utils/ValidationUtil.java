package utils;

public class ValidationUtil {

    public static boolean is_AmountCompliant(long cost){  //判斷金額是否合法
        if(cost<0) return false;
        return true;
    }

    public static boolean is_PasswordOrUsernameCompliant(String passwordorusername){  //判斷密碼或帳號是否為空或有空格
        if(passwordorusername != null && !passwordorusername.isEmpty() && !java.util.regex.Pattern.compile("[\\s\\u3000]").matcher(passwordorusername).find()){
            return true;
        }
        return false;
    }

    public static boolean is_IntInRange(int num,int min,int max){  //判斷輸入的數字是否在規定範圍內
        if(num>=min && num<=max)return true;
        return false;
    }

    public static boolean is_Int(String input){  //判斷是否是數字
        try{
            int value = Integer.parseInt(input);
            return true;
        }
        catch (NumberFormatException e){
            Logger.error("不是數字");
            return false;
        }
    }
}
