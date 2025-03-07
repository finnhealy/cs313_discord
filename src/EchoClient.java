package src;
import java.net.*;
import java.io.*;

public class EchoClient {
    public static void main(String[] args) { // basic client program - mainly unchanged from stage 1
        String hostName = args[0]; // first command line arguement is hostname, second is portnumber
        int portNumber = Integer.parseInt(args[1]);

        try{
            Socket echoSocket = new Socket(hostName, portNumber); // connects to server
            System.out.println("[SYSTEM]: Connected to " + hostName + ":" + portNumber);
            PrintWriter out = new PrintWriter(echoSocket.getOutputStream(), true); // used to print to server
            BufferedReader in = new BufferedReader(new InputStreamReader(echoSocket.getInputStream())); // used to get input from server
            BufferedReader stdIn = new BufferedReader(new InputStreamReader(System.in)); // takes input in from user

            String userInput;
            System.out.println("please enter your desired username");
            String userID = stdIn.readLine(); // sends the clients username to the server
            out.println(userID);

            System.out.println("You have automatically been entered into chatroom 1");

            while (true){
                if (in.ready()) {  // Only read from server if there's something available
                    System.out.println(in.readLine());
                }
                if (stdIn.ready()) {  // Only take user input if available
                    System.out.println("input received");
                    userInput = stdIn.readLine(); // takes input from user
                    if (! userInput.equals("")) {
                        if(userInput.startsWith("@file")){
                            String filePath = userInput.substring(6).trim();
                            File file = new File(filePath);
                            if(!file.exists()){
                                System.out.println("File not found: " + filePath);
                                continue;
                            }
                            String fileName = file.getName();
                            out.println(userID + ":@file :" + fileName);
                            System.out.println(userID + ":@file :" + fileName);
                            DataOutputStream dos = new DataOutputStream(echoSocket.getOutputStream());
                            dos.writeLong(file.length());
                            dos.flush();

                            FileInputStream fis = new FileInputStream(file);
                            byte[] buffer = new byte[4096];
                            int bytesRead;
                            int count;
                            while ((count = fis.read(buffer)) > 0)
                            {
                                dos.write(buffer, 0, count);
                            }
                            dos.flush();
                            out.println("");
                            out.flush();

                            System.out.println("File sent: " + fileName + " (" + file.length() + " bytes)");
                            continue;
                        }
                        out.println(userID + ": " + userInput); // prints it to server with the username
                        if(userInput.equals("exit")){ // if user types in exit, close all connections and end the program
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