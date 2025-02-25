package src;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class EchoServerWithThreads {
    public static void main(String[] args) {
        int portNumber = Integer.parseInt(args[0]); // only command line arguement is portnumber
        ConcurrentHashMap<String, PrintWriter> clientWriters = new ConcurrentHashMap<String, PrintWriter>(); // concurrent hash map synchronizes writes but allows multiple reads at once
        HashMap<String, ArrayList<String>> clients = new HashMap<String, ArrayList<String>>();
        ArrayList<ArrayList<String>> chatrooms = new ArrayList<>();
        ArrayList<MessageHistory> history = new ArrayList<>();
        ReentrantReadWriteLock chatroomlock =  new ReentrantReadWriteLock();
        for (int i = 0;i<5;i++){
            chatrooms.add(new ArrayList<String>());
            history.add(new MessageHistory());
        }
        // this hashmap stores an id for each client and the printwriter to write to that client: {ID : Printwriter}
        try{

            ServerSocket serverSocket = new ServerSocket(portNumber); // starts a server on portnumber inputted
            System.out.println("[SYSTEM]: Connected to port" + portNumber);
            while (true){
                Socket clientSocket = serverSocket.accept(); // this waits for each new client and continously accepts them
                Thread t = new Thread(() -> { // starts a thread for each client
                    try{
                        Boolean registered = false;
                        PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
                        BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream())); // used to get the input from each client
                        String clientID = in.readLine();
                        if (! clients.containsKey(clientID)){
                            clients.put(clientID, new ArrayList<String>());
                            System.out.println("new client");
                            out.println("new client id created: " + clientID);
                        }else{
                            System.out.println("client already exists");
                            out.println("Welcome back: " + clientID);
                        }
                        clientWriters.put(clientID, out); // creates a new printwriter for the client and adds a new entry to the hashmap
                        int chatroom = Integer.parseInt(in.readLine()) - 1;
                        chatroomlock.writeLock().lock();
                        try{
                            chatrooms.get(chatroom).add(clientID); // solution to chatroom concurrnecy problem
                        }finally{
                            chatroomlock.writeLock().unlock();
                        }
                        out.println("You have joined chatroom " + (chatroom+1));
                        history.get(chatroom).printHistory(out);
                        while (true){
                            if (in.ready()) {  // Only read if there's something available
                                String input = in.readLine();
                                System.out.println(input);
                                if (input.equals("exit")){ // if they exit, remove client from hashmap and break, essentially ending the thread. 'finally' statement may be needed later to close resources?
                                    in.close();
                                    chatroomlock.writeLock().lock(); // solution to chatroom concurrency problem
                                    try{
                                        clientWriters.remove(clientID);
                                        chatrooms.get(chatroom).remove(clientID);
                                    }finally{
                                        chatroomlock.writeLock().unlock();
                                    }

                                    break;

                                }if(input.contains("debug")){
                                    System.out.println("Client Length:" + clients.size());
                                    System.out.println("ClientWriters Length:" + clientWriters.size());
                                    System.out.println(chatrooms);
                                }
                                String message = input.split(": ")[1];
                                if(message.charAt(0) == '@'){
                                    String targetClient = input.split(" ")[1].substring(1);
                                    if(clientWriters.containsKey(targetClient)){
                                        clientWriters.get(targetClient).println("private message from " + clientID + ": " + message.split(" ", 2)[1]);
                                    }
                                }else{
                                    history.get(chatroom).addMessage(input);
                                    chatroomlock.readLock().lock(); // solution to chatroom concurrency problem - possibly make a copy of the list here and check if client is null?
                                    try{
                                        chatrooms.get(chatroom).forEach(client -> {
                                            if(! client.equals(clientID)){
                                                clientWriters.get(client).println(input);}

                                        });
                                    }finally{
                                        chatroomlock.readLock().unlock();
                                    }

                                }

                            }
                        }
                    }catch(IOException e){
                    System.out.println(e);}
                });
                t.start();
            }
        } catch (IOException e) {
            System.err.println("I/O Error");
            e.printStackTrace();
            System.exit(1);
        }
    }
}
