import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

public class EchoServerWithThreads {
    public static void main(String[] args) {
        int portNumber = Integer.parseInt(args[0]);
        ArrayList<PrintWriter> printwriters = new ArrayList<PrintWriter>(); // Create an ArrayList object
        ArrayList<Integer> clients = new ArrayList<Integer>(); // Create an ArrayList object
        try{

            ServerSocket serverSocket = new ServerSocket(portNumber);
            System.out.println("[SYSTEM]: Connected to port" + portNumber);

            while (true){
                Socket clientSocket = serverSocket.accept();
                Thread t = new Thread(() -> {
                    System.out.println("[SYSTEM]: New client connection");
                    try{
                        int clientID;
                        // possibly use a lock here bro
                        if (clients.isEmpty()){
                            clientID = 0;
                            clients.add(clientID);
                            printwriters.add(new PrintWriter(clientSocket.getOutputStream(), true));
                        }else{
                            clientID = clients.getLast() + 1;
                            clients.add(clientID);
                            printwriters.add(new PrintWriter(clientSocket.getOutputStream(), true));
                        }
                        printwriters.getLast().println("your client id is" + clientID);
                        // close lock here maybe

                        BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                        while (true){
                            if (in.ready()) {  // Only read if there's something available
                                String input = in.readLine();
                                System.out.println("[MESSAGE RECIEVED:] " + input);
                                int i = 0;
                                while (i < printwriters.size()) {
                                    if (i != clientID){
                                        printwriters.get(i).println(input);
                                    }
                                    i++;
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
