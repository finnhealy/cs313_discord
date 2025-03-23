package src;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.SourceDataLine;
import javax.swing.*;
import java.awt.*;
import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicBoolean;

public class webcamReciever implements Runnable { // see the comments for videosender and reciever, very very similar but just uses frames from webcam
    int port;
    AtomicBoolean running;
    AtomicBoolean webcamBusy;
    public webcamReciever(AtomicBoolean running, int port, AtomicBoolean webcamBusy) {
        this.port = port;
        this.running = running;
        this.webcamBusy = webcamBusy;
    }
    public static void main(String[] args) {
       webcamReciever webcamReciever = new webcamReciever(new AtomicBoolean(true), 6001, new AtomicBoolean(true));
       webcamReciever.run();

    }

    @Override
    public void run() {
        System.out.println("Webcam Reciever Started");
        DatagramSocket socket = null;
        try {
            boolean frameSizeSet = false;
            boolean resizable = true;
            // Set up the UDP socket to listen on port 6000
            socket = new DatagramSocket(port);
            socket.setSoTimeout(8000);  // sets a timeout so if we dont recieve webcam data in 8 secs stop waiting
            byte[] buffer = new byte[65536];  // Buffer size to receive UDP packets
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

            // Create a JFrame to display the video
            JFrame frame = new JFrame("Received Webcam Stream");
            frame.setResizable(resizable);
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    System.out.println("Cleaning up resources before closing..., setting webcamBusy to false");
                    running.set(false);
                    webcamBusy.set(false);

                }
            });
            frame.setSize(640, 480);
            frame.setVisible(true);

            JLabel label = new JLabel();
            frame.getContentPane().add(label, BorderLayout.CENTER);
            BufferedImage image;
            byte[] Data;
            ByteArrayInputStream bais;
            AudioFormat format = new AudioFormat(48000, 16, 1, true, false);

            DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);
            SourceDataLine speakers = (SourceDataLine) AudioSystem.getLine(info);
            speakers.open(format); // opens a line to the speakers
            speakers.start();

            while (running.get()) {
                // Receive the UDP packet with the frame data
                socket.receive(packet);

                // Get the image data from the received packet
                Data = packet.getData();
                bais = new ByteArrayInputStream(Data);
                int packetLength = packet.getLength();
                // Convert the byte array into a BufferedImage
                int frameType = bais.read();
                if(frameType == 3){
                    System.out.println("received 3 code (exit), setting webcambusy to false");
                    running.set(false);
                    frame.dispose();
                    webcamBusy.set(false);
                    socket.close();
                    break;
                }
                if(frameType == 0){
                    //System.out.println("Frame type: " + frameType);
                    image = ImageIO.read(bais);
                    if(!frameSizeSet){ // if frame size hasnt been set yet set it to image width and height
                        frame.setSize(image.getWidth(), image.getHeight());
                        frameSizeSet = true;
                    }
                    if (image != null) {
                        if (resizable) {image = VideoReciever.scaleImage(image, frame.getWidth(), frame.getHeight());}
                        // Display the image on the JFrame
                        label.setIcon(new ImageIcon(image));
                        frame.repaint();
                        //System.out.println("Frame received: " + packetLength + " bytes");
                    } else {
                        System.out.println("Failed to decode image.");
                    }
                }else if(frameType == 1){
                    byte[] audiodata = Arrays.copyOfRange(buffer, 1, packetLength);
                    speakers.write(audiodata, 0, audiodata.length);
                    //System.out.println("Audio frame recieved");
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