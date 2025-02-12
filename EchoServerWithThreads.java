import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class EchoServerWithThreads {
    public static void main(String[] args) {
        int portNumber = Integer.parseInt(args[0]);

        try{

            ServerSocket serverSocket = new ServerSocket(portNumber);
            System.out.println("[SYSTEM]: Connected to port" + portNumber);

            while (true){
                Socket clientSocket = serverSocket.accept();
                System.out.println("[SYSTEM]: New client connection");
                Thread t = new Thread(() -> {
                    System.out.println("[SYSTEM]: New client connection");
                    try{
                        PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
                        BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                        BufferedReader stdIn = new BufferedReader(new InputStreamReader(System.in));
                        while (true){
                            if (in.ready()) {  // Only read if there's something available
                                System.out.println("[MESSAGE RECIEVED:] " + in.readLine());
                                out.println(in.readLine());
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
