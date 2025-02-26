package src;
import java.io.BufferedReader;
import java.io.IOException;
public  class helper {

    // Function to get a number between min and max
    public static boolean isValidChatroom(String s){
        int number; // helper function used on client side to check if a chatroom number is valid
        try{
            number = Integer.parseInt(s);
        }catch(Exception e){
            number = 0;
        }
        return number > 0 && number < 5;
    }
}