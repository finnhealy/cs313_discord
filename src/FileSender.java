package src;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Arrays;

public class FileSender implements Runnable {
    Socket echoSocket;
    PrintWriter out;
    String file;
    public FileSender(String hostName, int portNumber, String file) throws IOException {
        System.out.println("file send being initiayed with host " + hostName + "port : " + portNumber + "file : " + file);
        echoSocket = new Socket(hostName, portNumber); // connects to server
        System.out.println("[SYSTEM]: Connected to " + hostName + ":" + portNumber);
        this.file = file;
        PrintWriter out = new PrintWriter(echoSocket.getOutputStream(), true); // used to print to server

    }

    public static void handleOutgoingFile(String filePath, PrintWriter out, Socket echoSocket) {
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                System.out.println("File not found: " + filePath);
                return;
            }
            System.out.println("[SYSTEM]: file path has been printed to server");
            DataOutputStream dos = new DataOutputStream(echoSocket.getOutputStream());
            dos.writeLong(file.length());
            dos.flush();

            FileInputStream fis = new FileInputStream(file);
            byte[] buffer = new byte[4096];
            int bytesRead;
            int count;
            while ((count = fis.read(buffer)) > 0) {
                dos.write(buffer, 0, count);
            }
            dos.flush();
            out.flush();
            fis.close();
        }catch(Exception e){
            System.out.println("I/O Error");
        }

    }

   public static void main(String[] args) throws IOException {
        //FileSender sender = new FileSender(args[0], Integer.parseInt(args[1]), args[2]);
       String text = "Finn : @file : C://filepath/.text";
       String[] array = text.split(" : ");
       System.out.println(Arrays.toString(array));
   }

    @Override
    public void run() {
        handleOutgoingFile(file, out, echoSocket);
    }
}
