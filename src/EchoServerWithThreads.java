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
        for (int i = 0;i<5;i++){
            chatrooms.add(new ArrayList<String>());
            history.add(new MessageHistory()); // populates chatroom and history arrays
        }
        try{

            ServerSocket serverSocket = new ServerSocket(portNumber); // starts a server on portnumber inputted
            System.out.println("[SYSTEM]: Connected to port" + portNumber);
            while (true){
                Socket clientSocket = serverSocket.accept(); // this waits for each new client and continously accepts them
                Thread t = new Thread(() -> { // starts a thread for each client
                    try{
                        PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true); // used to send output to this client
                        BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream())); // used to get the input from each client
                        String clientID = in.readLine(); // gets the clientID from the server
                        if (! clients.containsKey(clientID)){ // if client doesn't already exist
                            clients.put(clientID, new ArrayList<String>()); // add client to client array
                            System.out.println("new client");
                            out.println("new client id created: " + clientID); // tell client their id has been created
                        }else{
                            System.out.println("client already exists"); // otherwise welcome them back
                            out.println("Welcome back: " + clientID);
                        }
                        clientWriters.put(clientID, out); // creates a new printwriter for the client and adds a new entry to the hashmap
                        int chatroom = 0; // automatically puts the client in chatroom 1
                        chatroomlock.writeLock().lock(); // lock the chatroom for writing
                        try{
                            chatrooms.get(chatroom).add(clientID); // solution to chatroom concurrnecy problem
                        }finally{
                            chatroomlock.writeLock().unlock(); // all locks need to have finally statement with  unlock
                        }
                        //out.println("You have automatically joined chatroom " + (chatroom+1));
                        history.get(chatroom).printHistory(out); // print the history for that chatroom
                        while (true){
                            if (in.ready()) {  // Only read if there's something available
                                String input = in.readLine();
                                System.out.println(input);
                                if (input.equals("exit")){ // if they exit, remove client from hashmap and break, essentially ending the thread. 'finally' statement may be needed later to close resources?
                                    in.close();
                                    chatroomlock.writeLock().lock(); // solution to chatroom concurrency problem
                                    try{
                                        clientWriters.remove(clientID); // chatroom is locked here as the user is exiting and needs to  be removed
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

                                if(input.contains("@file")){
                                    String[] split = input.split(": ", 2);
                                    String[] split2 = split[1].split(" ", 2);
                                    String fileName = new File(split2[1]).getName();
                                    System.out.println("Receiving file: " + fileName);
                                    DataInputStream dis = new DataInputStream(clientSocket.getInputStream());

                                    Thread.sleep(50);
                                    //long fileSize = dis.readLong();
                                    long fileSize = 200;
                                    System.out.println("File size: " + fileSize + " bytes");

                                    File file = new File("received_" + fileName);
                                    FileOutputStream fos = new FileOutputStream(file);

                                    byte[] buffer = new byte[4096];
                                    int bytesRead;
                                    long totalRead = 0;

                                    while (totalRead < fileSize && (bytesRead = dis.read(buffer, 0, (int) Math.min(buffer.length, fileSize - totalRead))) != -1) {
                                        fos.write(buffer, 0, bytesRead);
                                        totalRead += bytesRead;
                                    }

                                    fos.close();
                                    System.out.println("File received: " + file.getName());
                                }

                                String message = input.split(": ")[1]; // client sends a message including their id e.g. "finn: hi" so split to get message
                                if(message.charAt(0) == '@'){ // if message begins with @ it's a private message
                                    String targetClient = input.split(" ")[1].substring(1); //  get the recipent by getting the name after the @
                                    if(clientWriters.containsKey(targetClient)){
                                        clientWriters.get(targetClient).println("private message from " + clientID + ": " + message.split(" ", 2)[1]); // send message to that recipent
                                    }
                                }else {
                                    if (message.startsWith("//->")) {
                                        chatroomlock.writeLock().lock(); // solution to chatroom concurrency problem
                                        try {
                                            chatrooms.get(chatroom).remove(clientID);
                                            chatroom = message.charAt(4) - '0' - 1;
                                            System.out.println(message.charAt(4));
                                            System.out.println(chatroom);
                                            chatrooms.get(chatroom).add(clientID);
                                        } finally {
                                            chatroomlock.writeLock().unlock();
                                        }
                                        history.get(chatroom).printHistory(out); // print the history for that chatroom

                                    } else {
                                        history.get(chatroom).addMessage(input); // if not a private message, add to the history for that chatroom
                                        chatroomlock.readLock().lock(); // solution to chatroom concurrency problem - possibly make a copy of the list here and check if client is null?
                                        try {
                                            chatrooms.get(chatroom).forEach(client -> { // locked for reading, iterate through list of clients in the chatroom and send the message
                                                if (!client.equals(clientID)) {
                                                    clientWriters.get(client).println(input);
                                                }

                                            });
                                        } finally {
                                            chatroomlock.readLock().unlock();
                                        }

                                    }
                                }

                            }
                        }
                    }catch(IOException e){
                    System.out.println(e);} catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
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
