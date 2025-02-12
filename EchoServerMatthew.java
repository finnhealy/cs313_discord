import java.io.*;
import java.net.*;

public class EchoServer {

    public static void main(String[] args) {

        int portNumber = Integer.parseInt(args[0]);

        try{

            ServerSocket serverSocket = new ServerSocket(portNumber);

            Socket clientSocket = serverSocket.accept();

            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(),true);
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            BufferedReader stdIn = new BufferedReader(new InputStreamReader(System.in));

            String clientMessage, serverReply;
            while((clientMessage = in.readLine()) != null){

                System.out.println("Client says: " + clientMessage);

                System.out.print("Your reply: ");
                serverReply = stdIn.readLine();

                out.println(serverReply);

            }

            System.out.println("Server stopped");

        } catch(IOException ioe){

            System.err.println("I/O error");
            ioe.printStackTrace();
            System.exit(1);

        }

    }

}
