package src;

import java.awt.*;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;


public class FileReciever implements Runnable {
    int portNumber;
    String fileName;
    String filetype;
    public FileReciever(int portNumber, String fileName, String filetype) throws IOException {
        System.out.println("file recieve being initiated with port: " + portNumber + "file: " + fileName);
        this.portNumber = portNumber;
        this.fileName = fileName;
        this.filetype = filetype;
    }


    public static void handleIncomingFile(String fileName, int portNumber, String filetype) throws IOException {
        ServerSocket serverSocket = new ServerSocket(portNumber); // starts a server on portnumber inputted
        Socket clientSocket = serverSocket.accept();
        BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream())); // used to get the input from each client
        System.out.println("Client connected");
        System.out.println("Receiving file: " + fileName);
        DataInputStream dis = new DataInputStream(clientSocket.getInputStream());
        File file = new File(fileName);
        FileOutputStream fos = new FileOutputStream(file);
        Long fileSize = dis.readLong();
        System.out.println("reading file of size: " + fileSize);
        byte[] buffer = new byte[4096];
        int count;
        int totalRead = 0;
        while (totalRead < fileSize && (count = dis.read(buffer)) > 0) {
            fos.write(buffer, 0, count);
            totalRead += count;
        }
        fos.close();
        System.out.println("File received: " + file.getName());
        if (filetype.equals("image")){
            String filePath =  fileName;
            DisplayImage displayimage = new DisplayImage(filePath);
        }if(filetype.equals("video")){
            Desktop.getDesktop().open(new File(fileName));

        }
        serverSocket.close();

    }

    public static void main(String[] args) throws IOException {
        FileReciever fileReciever = new FileReciever(Integer.parseInt(args[0]), args[1], args[2]);
    }

    @Override
    public void run() {
        if(filetype.equals("livevideo")){
            VideoReciever v = new VideoReciever(portNumber);
            v.StreamVideo();
        }else{
            try {
                handleIncomingFile(fileName, portNumber, filetype);
            } catch (IOException e) {
                System.out.println(e.getMessage());
                throw new RuntimeException(e);
            }
        }
    }
}
