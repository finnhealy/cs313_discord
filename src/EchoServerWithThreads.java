package src;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class EchoServerWithThreads {
    public static void main(String[] args) {
        int portNumber = Integer.parseInt(args[0]); // only command line arguement is portnumber
        ConcurrentHashMap<String, PrintWriter> clients = new ConcurrentHashMap<String, PrintWriter>(); // concurrent hash map synchronizes writes but allows multiple reads at once
        // this hashmap stores an id for each client and the printwriter to write to that client: {ID : Printwriter}
        try{

            ServerSocket serverSocket = new ServerSocket(portNumber); // starts a server on portnumber inputted
            System.out.println("[SYSTEM]: Connected to port" + portNumber);

            while (true){
                Socket clientSocket = serverSocket.accept(); // this waits for each new client and continously accepts them
                Thread t = new Thread(() -> { // starts a thread for each client
                    try{
                        String clientID = UUID.randomUUID().toString(); // used to give a random id to each client
                        System.out.println("[SYSTEM]: New client ID: " + clientID);
                        synchronized (clients) {
                            clients.put(clientID, new PrintWriter(clientSocket.getOutputStream(), true)); // creates a new printwriter for the client and adds a new entry to the hashmap
                            clients.get(clientID).println("your client id is" + clientID); // prints client id to the client
                        }
                        BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream())); // used to get the input from each client
                        while (true){
                            if (in.ready()) {  // Only read if there's something available
                                String input = in.readLine();
                                System.out.println("[MESSAGE RECIEVED:] " + input);
                                if (input.equals("exit")){ // if they exit, remove client from hashmap and break, essentially ending the thread. 'finally' statement may be needed later to close resources?
                                    in.close();
                                    synchronized (clients) {
                                        clients.remove(clientID);
                                    }
                                    break;

                                }
                                clients.forEach((id, writer) -> { // prints the input from this client to every single client that doesnt have our client's ID
                                    if (! id.equals(clientID)){
                                        writer.println(input);
                                    }
                                });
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
