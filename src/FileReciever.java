package src;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;


public class FileReciever implements Runnable {
    int portNumber;
    String fileName;
    public FileReciever(int portNumber, String fileName) throws IOException {
        System.out.println("file recieve being initiated with port: " + portNumber + "file: " + fileName);
        this.portNumber = portNumber;
        this.fileName = fileName;
    }


    public static void handleIncomingFile(String fileName, int portNumber) throws IOException {
        ServerSocket serverSocket = new ServerSocket(portNumber); // starts a server on portnumber inputted
        Socket clientSocket = serverSocket.accept();
        BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream())); // used to get the input from each client
        System.out.println("Client connected");
        System.out.println("Receiving file: " + fileName);
        DataInputStream dis = new DataInputStream(clientSocket.getInputStream());
        File file = new File("/Users/finnhealy/desktop/" + fileName);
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
    }

    public static void main(String[] args) throws IOException {
        FileReciever fileReciever = new FileReciever(Integer.parseInt(args[0]), args[1]);
    }

    @Override
    public void run() {
        try {
            handleIncomingFile(fileName, portNumber);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
