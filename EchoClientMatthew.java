import java.io.*;
import java.net.*;

public class EchoClient {

    public static void main(String[] args) {

        String hostName = args[0];
        int port = Integer.parseInt(args[1]);

        try{

            Socket echoSocket = new Socket(hostName, port);

            PrintWriter out = new PrintWriter(echoSocket.getOutputStream(),true);
            BufferedReader in = new BufferedReader(new InputStreamReader(echoSocket.getInputStream()));
            BufferedReader stdIn = new BufferedReader(new InputStreamReader(System.in));

            String userInput, serverReply;
            while(true){

                System.out.print("You: ");
                userInput = stdIn.readLine();
                out.println(userInput);

                serverReply = in.readLine();
                System.out.println("Server: " + serverReply);

            }

        } catch(UnknownHostException uhe){

            System.err.println("Unknown host: " + hostName);
            uhe.printStackTrace();
            System.exit(1);

        } catch(IOException ioe){

            System.err.println("I/O error");
            ioe.printStackTrace();
            System.exit(1);

        }

    }

}
