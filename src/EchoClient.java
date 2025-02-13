import java.net.*;
import java.io.*;
public class EchoClient {
    public static void main(String[] args) {
        String hostName = args[0];
        int portNumber = Integer.parseInt(args[1]);

        try{
            Socket echoSocket = new Socket(hostName, portNumber);
            System.out.println("[SYSTEM]: Connected to " + hostName + ":" + portNumber);
            PrintWriter out = new PrintWriter(echoSocket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(echoSocket.getInputStream()));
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
                        if(userInput.equals("exit")){
                            in.close();
                            out.close();
                            echoSocket.close();
                            System.exit(0);
                        }
                    }
                }
            }

        }catch(UnknownHostException uhe){
            System.err.println("Unkown Host: " + hostName);
            uhe.printStackTrace();
            System.exit(1);

        } catch (IOException e) {
            System.out.println("I/O Error");
            e.printStackTrace();
            System.exit(1);
        }

    }
}