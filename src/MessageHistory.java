package src;
import java.io.PrintWriter;
import java.util.LinkedList;

public class MessageHistory {
    private LinkedList<String> messages;
    private final int maxSize = 100;
    public MessageHistory(){
        messages = new LinkedList<>();
    }
    public void addMessage(String message){
        if (messages.size() < maxSize){
            messages.addLast(message);
        }else{
            messages.removeFirst();
            messages.addLast(message);
        }
    }

    public void printHistory(PrintWriter out){
        for(String message : messages){
            out.println(message);
        }
    }
}
