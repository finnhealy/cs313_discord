package src;
import java.io.BufferedReader;
import java.io.IOException;
public  class helper {

    // Function to get a number between min and max
    public static boolean isValidChatroom(String s){
        int number;
        try{
            number = Integer.parseInt(s);
        }catch(Exception e){
            number = 0;
        }
        return number > 0 && number < 5;
    }
}