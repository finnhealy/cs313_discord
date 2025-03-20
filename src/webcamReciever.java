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
import java.util.concurrent.atomic.AtomicBoolean;

public class webcamReciever implements Runnable { // see the comments for videosender and reciever, very very similar but just uses frames from webcam
    int port;
    AtomicBoolean running;
    public webcamReciever( AtomicBoolean running, int port) {
        this.port = port;
        this.running = running;
    }
    public static void main(String[] args) {
       // webcamReciever webcamReciever = new webcamReciever(6001);

    }

    @Override
    public void run() {
        DatagramSocket socket = null;
        try {
            boolean frameSizeSet = false;
            // Set up the UDP socket to listen on port 6000
            socket = new DatagramSocket(port);
            socket.setSoTimeout(8000);  // sets a timeout so if we dont recieve webcam data in 8 secs stop waiting
            byte[] buffer = new byte[65536];  // Buffer size to receive UDP packets
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

            // Create a JFrame to display the video
            JFrame frame = new JFrame("Received Webcam Stream");
            frame.setResizable(false);
            frame.setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    System.out.println("Cleaning up resources before closing...");
                    running.set(false);
                }
            });
            frame.setSize(640, 480);
            frame.setVisible(true);

            JLabel label = new JLabel();
            frame.getContentPane().add(label, BorderLayout.CENTER);
            BufferedImage image;
            byte[] imageData;
            ByteArrayInputStream bais;

            while (running.get()) {
                // Receive the UDP packet with the frame data
                socket.receive(packet);

                // Get the image data from the received packet
                imageData = packet.getData();
                bais = new ByteArrayInputStream(imageData);
                int packetLength = packet.getLength();
                // Convert the byte array into a BufferedImage
                image = ImageIO.read(bais);
                if (!frameSizeSet) {
                    frame.setSize(image.getWidth(), image.getHeight());
                    frameSizeSet = true;
                }
                if (image != null) {
                    // Display the image on the JFrame
                    label.setIcon(new ImageIcon(image));
                    frame.repaint();
                    //System.out.println("Frame received: " + packetLength + " bytes");
                } else {
                    System.out.println("Failed to decode image.");
                }
            }
            System.out.println("value of running variable is" + running.get());
            System.out.println("closing socket");
            socket.close();

        } catch (Exception e) {
            System.out.println("closing socket");
            socket.close();
            e.printStackTrace();
        }
    }
}