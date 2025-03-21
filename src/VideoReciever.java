package src;

import java.awt.image.BufferedImage;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import javax.swing.*;
import java.awt.*;
import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;

public class VideoReciever {
    int port;
    public VideoReciever(int port) {
        this.port = port;
    }
    public static void main(String[] args) {
        VideoReciever video = new VideoReciever(5321);
        video.StreamVideo();
    }

    public void StreamVideo(){
        try {
            boolean frameSizeSet = false;
            // Set up the UDP socket to listen on port 6000
            DatagramSocket socket = new DatagramSocket(port);
            byte[] buffer = new byte[65536];  // Buffer size to receive UDP packets
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

            // Create a JFrame to display the video
            JFrame frame = new JFrame("Received Webcam Stream");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(640, 480);
            frame.setVisible(true);

            JLabel label = new JLabel();
            frame.getContentPane().add(label, BorderLayout.CENTER);
            BufferedImage image;
            byte[] imageData;
            ByteArrayInputStream bais;

            while (true) {
                // Receive the UDP packet with the frame data
                socket.receive(packet);

                // Get the image data from the received packet
                imageData = packet.getData();
                bais = new ByteArrayInputStream(imageData);
                int packetLength = packet.getLength();
                // Convert the byte array into a BufferedImage
                image = ImageIO.read(bais);

                if (image != null) {
                    if(!frameSizeSet){
                        frame.setSize(image.getWidth(), image.getHeight());
                        frameSizeSet = true;
                    }
                    // Display the image on the JFrame
                    label.setIcon(new ImageIcon(image));
                    frame.repaint();
                    System.out.println("Frame received: " + packetLength + " bytes");
                } else {
                    System.out.println("Failed to decode image.");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static BufferedImage scaleImage(BufferedImage image, int newWidth, int newHeight) {
        BufferedImage scaledImage = new BufferedImage(newWidth, newHeight, image.getType());
        Graphics2D g = scaledImage.createGraphics();
        g.drawImage(image, 0, 0, newWidth, newHeight, null);
        g.dispose();
        return scaledImage;
    }
}