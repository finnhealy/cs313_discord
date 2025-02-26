package src;
import java.io.PrintWriter;
import java.util.LinkedList;

public class MessageHistory { // this is an object to store message history, works in similar way to simple shell history, older messages are lost and newer messages are added
    private LinkedList<String> messages;
    private final int maxSize = 100;
    public MessageHistory(){
        messages = new LinkedList<>();
    }
    public void addMessage(String message){
        synchronized (this){ // fix to concurrency issue 2
            if (messages.size() < maxSize){ // if history not reached size, add message to history
                messages.addLast(message);
            }else{
                messages.removeFirst(); // otherwise remove first message in history and add the last one
                messages.addLast(message);
            }
        }

    }

    public synchronized void printHistory(PrintWriter out){
        synchronized (this){ // fix to concurrency problem 2
            for(String message : messages){ // prints the history
                out.println(message);
            }
        }

    }
}
