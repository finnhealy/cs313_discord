import java.net.*;
import java.io.*;
import java.util.Locale;

public class EchoServer {
    public static void main(String[] args) {
        int portNumber = Integer.parseInt(args[0]);

        try{

            ServerSocket serverSocket = new ServerSocket(portNumber);
            System.out.println("[SYSTEM]: Connected to port" + portNumber);
            Socket clientSocket = serverSocket.accept();
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            BufferedReader stdIn = new BufferedReader(new InputStreamReader(System.in));
            String userInput;
            while (true){
                if (in.ready()) {  // Only read if there's something available
                    System.out.println("[MESSAGE RECIEVED:] " + in.readLine());
                }
                if (stdIn.ready()) {  // Only take user input if available
                    userInput = stdIn.readLine();
                    if (userInput != null) {
                        out.println(userInput);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("I/O Error");
            e.printStackTrace();
            System.exit(1);
        }
    }
}
