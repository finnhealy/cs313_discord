package src;

import org.bytedeco.javacv.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.concurrent.atomic.AtomicBoolean;

public class webcamSender implements Runnable { // see the comments for videosender and reciever, very very similar but just uses frames from webcam
    int port;
    String hostAddress;
    AtomicBoolean running;
    public webcamSender(AtomicBoolean running, int port, String address) {
        this.running = running;
        this.port = port;
        this.hostAddress = address;
    }


    public static void main(String[] args) {
       webcamSender webcamSender = new webcamSender(new AtomicBoolean(true), 6001, "localhost");
       webcamSender.run();
    }


    @Override
    public void run() {
        OpenCVFrameGrabber grabber = null;  // this is used  to grab frames from video
        DatagramSocket socket = null;
        ByteArrayOutputStream baos;
        BufferedImage image;
        long elapsedTime;
        long sleepTime;
        byte[] audioData;
        Thread m = new Thread(new src.MicSender(running, hostAddress, port));
        m.start();
        try {
            System.out.println("Webcam sender Started");
            grabber = new OpenCVFrameGrabber(0);  // path to video file
            grabber.setImageWidth(640);
            grabber.setImageHeight(360);
            grabber.start();
            System.out.println("grabber started");

            System.out.println("Video Width: " + grabber.getImageWidth());
            System.out.println("Video Height: " + grabber.getImageHeight());
            System.out.println("Frame Rate: " + grabber.getFrameRate());


            // Set up the UDP socket for sending the frames
            socket = new DatagramSocket();
            System.out.println("Datagram socket started");
            InetAddress serverAddress = InetAddress.getByName(hostAddress);  // Server IP

            // Set up a frame converter for converting frames to images
            Java2DFrameConverter converter = new Java2DFrameConverter();

            // Buffer for sending the image data
            byte[] imageData;
            DatagramPacket packet;
            Frame frame;
            long startTime = System.currentTimeMillis();
            long frameTime = (long) (1000 / grabber.getFrameRate());  // Time per frame in milliseconds

            while (running.get()) {
                // Grab a frame from the video
                frame = grabber.grab();
                if (frame == null) {
                    System.out.println("No frame grabbed. End of video or grabber error.");
                    break;
                }
                if (frame.image != null) {
                    image = converter.getBufferedImage(frame);  // Convert the frame to a BufferedImage
                    if (image == null) {
                        System.out.println("Failed to convert frame to image.");
                        continue;
                    }
                    // Convert the image to byte array using ImageIO
                    baos = new ByteArrayOutputStream(); // we are writing the image to a bytearrayoutput stream then converting to a normal bytearray
                    baos.write(0);
                    ImageIO.write(image, "JPEG", baos);
                    imageData = baos.toByteArray();
                    // Check if the image data is too large for a single UDP packet
                    if (imageData.length > 65507) {  // Max UDP size
                        System.out.println("Image data too large for UDP packet. Skipping frame. size was " + imageData.length);
                        continue;
                    }
                    // Create a DatagramPacket with the image data
                    packet = new DatagramPacket(imageData, imageData.length, serverAddress, port);

                    // Send the frame over UDP
                    socket.send(packet);
                    System.out.println("Frame sent: " + imageData.length + " bytes");

                    // Control frame rate
                    /*elapsedTime = System.currentTimeMillis() - startTime;
                    sleepTime = frameTime - elapsedTime; // if frames go out every 50ms and only 30ms has elpased, sleep 20ms
                    if (sleepTime > 0) {
                        Thread.sleep(sleepTime);
                        System.out.println("had a good sleep");
                    }
                    startTime = System.currentTimeMillis();*/
                }
                /*if (frame.samples != null) {
                    System.out.println("audio samples sent");
                    baos = new ByteArrayOutputStream(); // we are writing the audio to a bytearrayoutput stream then converting to a normal bytearray
                    baos.write(1); // writing a 1 so that the reciever knows its audio
                    audioData = baos.toByteArray();
                    packet = new DatagramPacket(audioData, audioData.length, serverAddress, port);
                    socket.send(packet);

                }*/
            }
            byte[] output = new byte[1];
            output[0] = 3;
            System.out.println("sent 3 code (exit)");
            packet = new DatagramPacket(output, output.length, serverAddress, port);
            socket.send(packet);
            socket.close();


        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // Clean up resources
            try {
                if (grabber != null) {
                    grabber.stop();
                }
                if (socket != null) {
                    socket.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}