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
        synchronized (this){ // fix to concurrency issue 2
            if (messages.size() < maxSize){
                messages.addLast(message);
            }else{
                messages.removeFirst();
                messages.addLast(message);
            }
        }

    }

    public synchronized void printHistory(PrintWriter out){
        synchronized (this){ // fix to concurrency problem 2
            for(String message : messages){
                out.println(message);
            }
        }

    }
}
