package src;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class colourChangeHandler implements Runnable{
    ConcurrentLinkedQueue<ColorRequest> colorChanges =  new ConcurrentLinkedQueue<ColorRequest>();
    ConcurrentHashMap<String, PrintWriter> clientWriters;
    private HashMap<String, ArrayList<String>> clients;
    private ArrayList<ArrayList<String>> chatrooms;
    private ArrayList<MessageHistory> history;
    private ReentrantReadWriteLock chatroomlock;
    public colourChangeHandler(ConcurrentHashMap<String, PrintWriter> clientWriters, ArrayList<ArrayList<String>> chatrooms, ReentrantReadWriteLock chatroomlock) {
        this.clientWriters = clientWriters;
        this.chatrooms = chatrooms;
        this.chatroomlock = chatroomlock;
    }

    public void addToQueue(ColorRequest request){
        colorChanges.add(request);
    }

    @Override
    public void run() {
        while(true){
            while (!colorChanges.isEmpty()){
                ColorRequest request = colorChanges.poll();
                chatroomlock.readLock().lock(); // solution to chatroom concurrency problem - possibly make a copy of the list here and check if client is null?
                try {
                    chatrooms.get(request.getChatroom()).forEach(client -> { // locked for reading, iterate through list of clients in the chatroom and send the message
                        clientWriters.get(client).println("//c :" + request.getColor());
                    });

                } finally {
                    chatroomlock.readLock().unlock();
                }
            }
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
