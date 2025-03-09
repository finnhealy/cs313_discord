package src;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;
import java.util.Random;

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

    public static String getRandom(String[] array) {
        int rnd = new Random().nextInt(array.length);
        return array[rnd];
    }

    public static boolean CheckColorTest(List<List<String>> results ){
        for(int i = 0; i < results.size() - 1; i++){
            if(!results.get(i).equals(results.get(i+1))){
                return false;
            }
        }
        return true;
    }
}