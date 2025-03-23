package src;

import java.io.*;
import java.net.Socket;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicBoolean;

public class FileSender implements Runnable {
    Socket echoSocket;
    PrintWriter out;
    String file;
    String fileType;
    int port;
    String hostName;
    AtomicBoolean fileServiceBusy;
    public FileSender(String hostName, int portNumber, String file, String filetype, AtomicBoolean fileServiceBusy) {
        System.out.println("file send being initiayed with host " + hostName + "port : " + portNumber + "file : " + file);
        System.out.println("[SYSTEM]: Connected to " + hostName + ":" + portNumber);
        this.file = file;
        this.fileType = filetype; // reads in the ip address and portnumber to send file to, the name of the file and the type of the file
        this.port = portNumber;
        this.hostName = hostName;
        this.fileServiceBusy = fileServiceBusy;
    }


    public static void handleOutgoingFile(String filePath, PrintWriter out, Socket echoSocket, String fileType, String hostName, int port) {
        try {
            echoSocket = new Socket(hostName, port); // connects to server
            File file = new File(filePath);
            if (!file.exists()) {
                System.out.println("File not found: " + filePath);
                return;
            }
            System.out.println("[SYSTEM]: file path has been printed to server");
            DataOutputStream dos = new DataOutputStream(echoSocket.getOutputStream());
            dos.writeLong(file.length()); // start a stream to the other client and write the length of the file
            dos.flush();

            FileInputStream fis = new FileInputStream(file);
            byte[] buffer = new byte[4096];
            int count;
            while ((count = fis.read(buffer)) > 0) {
                dos.write(buffer, 0, count);
            } // reads the file in in chunks of 4KB, fis.read(buffer) reads up to 4KB into the buffer and returns the amount of bytes read
            dos.flush();
            fis.close();
            echoSocket.close();
        }catch(Exception e){
            System.out.println("I/O Error" + e.getMessage());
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
        if (fileType.equals("livevideo")){ // if a livevideo is being sent, pass to videosender class
            System.out.println("video detected as file type to be sent, ");
            VideoSender v = new VideoSender(port, hostName, file );
            v.SendVideo();

        }else{
        handleOutgoingFile(file, out, echoSocket, fileType, hostName, port); // otherwise send the file
        }
        fileServiceBusy.set(false);
        System.out.println("file sending completed, fileServiceBusy set to false");
    }
}
