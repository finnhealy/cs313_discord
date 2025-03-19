package src;

import java.io.*;
import java.net.Socket;
import java.util.Arrays;

public class FileSender implements Runnable {
    Socket echoSocket;
    PrintWriter out;
    String file;
    String fileType;
    int port;
    String hostName;
    public FileSender(String hostName, int portNumber, String file, String filetype) {
        System.out.println("file send being initiayed with host " + hostName + "port : " + portNumber + "file : " + file);
        System.out.println("[SYSTEM]: Connected to " + hostName + ":" + portNumber);
        this.file = file;
        this.fileType = filetype;
        this.port = portNumber;
        this.hostName = hostName;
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
            dos.writeLong(file.length());
            dos.flush();

            FileInputStream fis = new FileInputStream(file);
            byte[] buffer = new byte[4096];
            int count;
            while ((count = fis.read(buffer)) > 0) {
                dos.write(buffer, 0, count);
            }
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
        if (fileType.equals("livevideo")){
            System.out.println("video detected as file type to be sent, ");
            VideoSender v = new VideoSender(port, hostName, file );
            v.SendVideo();

        }else{
        handleOutgoingFile(file, out, echoSocket, fileType, hostName, port);
        }
    }
}
