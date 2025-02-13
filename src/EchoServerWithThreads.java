import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.UUID;

public class EchoServerWithThreads {
    public static void main(String[] args) {
        int portNumber = Integer.parseInt(args[0]);
        LinkedHashMap<String, PrintWriter> clients = new LinkedHashMap<String, PrintWriter>();
        try{

            ServerSocket serverSocket = new ServerSocket(portNumber);
            System.out.println("[SYSTEM]: Connected to port" + portNumber);

            while (true){
                Socket clientSocket = serverSocket.accept();
                Thread t = new Thread(() -> {
                    try{
                        String clientID = UUID.randomUUID().toString();;
                        System.out.println("[SYSTEM]: New client ID: " + clientID);
                        // possibly use a lock here bro
                        clients.put(clientID, new PrintWriter(clientSocket.getOutputStream(), true));
                        clients.get(clientID).println("your client id is" + clientID);
                        // close lock here maybe

                        BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                        while (true){
                            if (in.ready()) {  // Only read if there's something available
                                String input = in.readLine();
                                System.out.println("[MESSAGE RECIEVED:] " + input);
                                if (input.equals("exit")){
                                    clients.remove(clientID);
                                    break;

                                }
                                clients.forEach((id, writer) -> {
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
