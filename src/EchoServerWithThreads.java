package src;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class EchoServerWithThreads {
    public static void main(String[] args) {
        int portNumber = Integer.parseInt(args[0]); // only command line arguement is portnumber
        ConcurrentHashMap<String, PrintWriter> clientWriters = new ConcurrentHashMap<String, PrintWriter>(); // concurrent hash map synchronizes writes but allows multiple reads at once
        HashMap<String, ArrayList<String>> clients = new HashMap<String, ArrayList<String>>(); // Dictionary of type (clientID : Messages} Not fully used yet but might be used to store offline messages
        ArrayList<ArrayList<String>> chatrooms = new ArrayList<>(); // arraylist that contains 5 arraylists, each of these contain the clientID's for chatrooms 1-5 respectivey
        ArrayList<MessageHistory> history = new ArrayList<>(); // arraylist that stores 5 history objects, each history object is the message history for one chatroom
        ReentrantReadWriteLock chatroomlock =  new ReentrantReadWriteLock(); // lock for chatroom arraylists, allows concurrent reads but not at the same time as a write.
        colourChangeHandler colourChangeHandler = new colourChangeHandler(clientWriters, chatrooms, chatroomlock);
        ArrayList<BrokenAvailabilityDetails> availabilities = new ArrayList<BrokenAvailabilityDetails>();
        Thread c = new Thread(colourChangeHandler);
        c.start();
        for (int i = 0;i<5;i++){
            chatrooms.add(new ArrayList<String>());
            history.add(new MessageHistory()); // populates chatroom and history arrays
            availabilities.add(new BrokenAvailabilityDetails());
        }
        try{

            ServerSocket serverSocket = new ServerSocket(portNumber); // starts a server on portnumber inputted
            System.out.println("[SYSTEM]: Connected to port" + portNumber);
            while (true){
                Socket clientSocket = serverSocket.accept(); // this waits for each new client and continously accepts them
                Thread t = new Thread(new src.ClientHandler(clientSocket, clientWriters, clients, chatrooms, history, chatroomlock, colourChangeHandler, availabilities));
                t.start();
            }
        } catch (IOException e) {
            System.err.println("I/O Error");
            e.printStackTrace();
            System.exit(1);
        }
    }
}
