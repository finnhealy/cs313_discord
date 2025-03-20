package src;
import java.awt.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static java.lang.Character.getNumericValue;

public  class helper { // this is a helper class to handle validation

    // Function to get a number between min and max
    public static boolean isValidChatroom(char s){
        System.out.println("chatroom number is" + s);
        int number; // helper function used on client side to check if a chatroom number is valid
        try{
            number = getNumericValue(s);
        }catch(Exception e){
            number = 0;
        }
        return number > 0 && number <= 5;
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

    public static boolean isValidAvailabilityChange(String input){
        String[] messageSplit = input.split(":");
        System.out.println("handling availability change, message split is" + messageSplit[0] + messageSplit[1] + messageSplit[2]);
        if (messageSplit.length != 3){
            return false;
        }if (!messageSplit[1].trim().equals("@availability")){
            return false;
        }if(!messageSplit[2].trim().equals("1") && !messageSplit[2].trim().equals("0")){
            return false;
        }
        return true;
    }

    public static boolean isValidColorChange(String input){
        ArrayList<String> validColors =  new ArrayList<String>();
        validColors.add("red");
        validColors.add("blue");
        validColors.add("green");
        validColors.add("orange");
        validColors.add("pink");
        validColors.add("black");
        String[] messageSplit = input.split(":");
        if (messageSplit.length != 3){
            return false;
        }if (!validColors.contains(messageSplit[2].trim())){
            return false;
        }if(!messageSplit[1].trim().equals("@color")){
            return false;
        }
        return true;
    }

    public static boolean isValidSenderRequest(String input) {

        return true;
    }

    public static boolean isValidWebcamSendRequest(String input) {
        try{
            String[] messageSplit = input.split(":");
            if(messageSplit.length != 2){
                return false;
            }
            if(!messageSplit[0].trim().equals("@webcamSend")){
                return false;
            }
        }catch(Exception e){
            return false;
        }
        return true;
    }

    public static boolean isValidWebcamRecieveRequest(String input) {
        try{
            String[] messageSplit = input.split(":");
            if(messageSplit.length != 2){
                return false;
            }
            if(!messageSplit[0].trim().equals("@webcamRecieve")){
                return false;
            }
        }catch(Exception e){
            return false;
        }
        return true;
    }

    public static boolean isValidRecieverRequest(String input) {
        return true;
    }
}
