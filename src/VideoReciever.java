package src;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import javax.swing.*;
import java.awt.*;
import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;

public class VideoReciever { // this is a class to recieve a live video
    int port;
    boolean running = true;
    boolean resizable = true;
    public VideoReciever(int port) {
        this.port = port;
    }
    public static void main(String[] args) {  // main method allows testing in isolation
        VideoReciever video = new VideoReciever(6001);
        video.StreamVideo();
    }

    public void StreamVideo(){
        try {
            boolean frameSizeSet = false;
            DatagramSocket socket = new DatagramSocket(port);
            byte[] buffer = new byte[65536];  // Buffer size to receive UDP packets
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length); // makes a packet using the buffer to hold the data, max length is just the length of the buggger

            // Create a JFrame to display the video
            JFrame frame = new JFrame("Received Webcam Stream");
            frame.setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    System.out.println("Cleaning up resources before closing...");
                    running = false;
                }
            });

            frame.setSize(640, 480);
            frame.setVisible(true);
            frame.setResizable(resizable);
            JLabel label = new JLabel();
            frame.getContentPane().add(label, BorderLayout.CENTER);
            BufferedImage image;
            byte[] Data;
            ByteArrayInputStream bais;

            while (running) {
                // Receive the UDP packet with the frame data
                socket.receive(packet);

                // Get the image data from the received packet
                Data = packet.getData();
                bais = new ByteArrayInputStream(Data);
                int packetLength = packet.getLength();
                // Convert the byte array into a BufferedImage
                int frameType = bais.read();
                if(frameType == 0){
                    System.out.println("Frame type: " + frameType);
                    image = ImageIO.read(bais);
                    if(!frameSizeSet){ // if frame size hasnt been set yet set it to image width and height
                        frame.setSize(image.getWidth(), image.getHeight());
                        frameSizeSet = true;
                    }
                    if (image != null) {
                        if (resizable) {image = scaleImage(image, frame.getWidth(), frame.getHeight());}
                        // Display the image on the JFrame
                        label.setIcon(new ImageIcon(image));
                        frame.repaint();
                        System.out.println("Frame received: " + packetLength + " bytes");
                    } else {
                        System.out.println("Failed to decode image.");
                    }
                }else if(frameType == 1){
                    System.out.println("Audio frame recieved");
                }

            }
            socket.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static BufferedImage scaleImage(BufferedImage original, int targetWidth, int targetHeight) {
        BufferedImage resized = new BufferedImage(targetWidth, targetHeight, original.getType());
        Graphics2D g2d = resized.createGraphics();
        g2d.drawImage(original, 0, 0, targetWidth, targetHeight, null);
        g2d.dispose();
        return resized;
    }
}