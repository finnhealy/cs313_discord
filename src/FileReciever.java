package src;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicBoolean;


public class FileReciever implements Runnable {
    int portNumber;
    String fileName;
    String filetype;
    AtomicBoolean fileServiceBusy;
    public FileReciever(int portNumber, String fileName, String filetype, AtomicBoolean fileServiceBusy){
        System.out.println("file recieve being initiated with port: " + portNumber + "file: " + fileName);
        this.portNumber = portNumber; // takes in a portnumber, filename and filetype
        this.fileName = fileName; // this could also be a full path if you want to save the file somewhere other than project folder
        this.filetype = filetype;
        this.fileServiceBusy = fileServiceBusy;
    }


    public static void handleIncomingFile(String fileName, int portNumber, String filetype) throws IOException {
        ServerSocket serverSocket = new ServerSocket(portNumber); // starts a server on portnumber inputted
        Socket clientSocket = serverSocket.accept(); // accept the connection from the incoming client
        BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream())); // used to get the input from each client
        System.out.println("Client connected");
        System.out.println("Receiving file: " + fileName);
        DataInputStream dis = new DataInputStream(clientSocket.getInputStream()); // open a stream to get the data for the client
        File file = new File(fileName); // create a new file on the computer
        FileOutputStream fos = new FileOutputStream(file);
        Long fileSize = dis.readLong(); // first thing sent over the stream is the file size
        System.out.println("reading file of size: " + fileSize);
        byte[] buffer = new byte[4096];
        int count;
        int totalRead = 0; // reads the file in chunks of 4096 bytes (4KB)
        while (totalRead < fileSize && (count = dis.read(buffer)) > 0) { // while we have read less than the total file size and the stream is not empty
            fos.write(buffer, 0, count);  // dis.read reads from the stream and also returns the number of bytes read
            totalRead += count;
        }
        fos.close();
        System.out.println("File received: " + file.getName());  // getname gets the name of a file if its a path
        if (isImageFile(file)){ // if its an image, display it
            String filePath =  fileName;
            DisplayImage displayimage = new DisplayImage(filePath);
        }if(isVideoFile(file)){ // if its a video, display it using the desktop's preferred  method
            Desktop.getDesktop().open(new File(fileName));
        }
        serverSocket.close();

    }



    public static void main(String[] args) throws IOException {
        FileReciever fileReciever = new FileReciever(Integer.parseInt(args[0]), args[1], args[2], new AtomicBoolean(true)); // main method allows testing in isolation
    }

    @Override
    public void run() {
        if(filetype.equals("livevideo")){ // if its a livevideo, pass over to videoreceiver class
            VideoReciever v = new VideoReciever(portNumber);
            v.StreamVideo();
        }else{
            try {
                handleIncomingFile(fileName, portNumber, filetype); // otherwise save it and display (if applicable)
            } catch (IOException e) {
                System.out.println(e.getMessage());
                throw new RuntimeException(e);
            }
        }
        fileServiceBusy.set(false);
        System.out.println("file receiving completed, fileservicebusy set to false");
    }


    public static boolean isImageFile(File file) {
        try {
            BufferedImage img = ImageIO.read(file);
            return img != null;
        } catch (IOException e) {
            return false;
        }
    }

    private static boolean isVideoFile(File file) {
        String[] videoExtensions = { "mp4", "avi", "mov", "mkv", "flv", "wmv", "webm" };
        String name = file.getName().toLowerCase();

        for (String ext : videoExtensions) {
            if (name.endsWith("." + ext)) {
                return true;
            }
        }
        return false;
    }
}
