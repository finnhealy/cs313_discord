package src;

import org.bytedeco.javacv.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;


public class VideoSender {
    int port;
    String hostAddress;
    String filepath;


    public VideoSender(int port, String address, String filepath) {
        this.port = port;
        this.hostAddress = address;
        this.filepath = filepath; // to send the video we need the ip address and port to send to and the filepath to read from
    }

    public static void main(String[] args) {
        VideoSender videosender = new VideoSender(6001, "127.0.0.1", "/Users/finnhealy/Desktop/top gear specials/boliviaSpecial.mp4");
        videosender.SendVideo(); // main method allows testing in isolation
    }

    public void SendVideo(){
        FFmpegFrameGrabber grabber = null;  // this is used  to grab frames from video
        DatagramSocket socket = null;
        ByteArrayOutputStream baos;
        BufferedImage image;
        long elapsedTime;
        long sleepTime;

        try {
            grabber = new FFmpegFrameGrabber(filepath);  // path to video file
            grabber.start();
            if (grabber.getImageWidth() > 640 || grabber.getImageHeight() > 360) { // limit the height and width to reduce image size
               grabber.setImageWidth(640);
                grabber.setImageHeight(360);
            }

            System.out.println("Video Width: " + grabber.getImageWidth());
            System.out.println("Video Height: " + grabber.getImageHeight());
            System.out.println("Frame Rate: " + grabber.getFrameRate());

            // Set up the UDP socket for sending the frames
            socket = new DatagramSocket();
            InetAddress serverAddress = InetAddress.getByName(hostAddress);  // Server IP

            // Set up a frame converter for converting frames to images
            Java2DFrameConverter converter = new Java2DFrameConverter();

            // Buffer for sending the image data
            byte[] imageData;
            byte[] audioData;
            DatagramPacket packet;
            Frame frame;
            long startTime = System.currentTimeMillis(); // times are used to make frames are sent at the right times
            long frameTime = (long) (1000 / grabber.getFrameRate());  // Time per frame in milliseconds
            double audioTime = (long) (1000 / grabber.getAudioFrameRate());

            while (true) {
                // Grab a frame from the video
                frame = grabber.grab();
                if (frame == null) {
                    System.out.println("No frame grabbed. End of video or grabber error.");
                    break;
                }
                if (frame.image != null) {
                    image = converter.getBufferedImage(frame);                 // Convert the frame to a BufferedImage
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
                    if (imageData.length > 65507) {  // Max UDP payload size (65,535 - 28 bytes for header)
                        System.out.println("Image data too large for UDP packet. Skipping frame. size was " + imageData.length);
                        continue;
                    }
                    // Create a DatagramPacket with the image data
                    packet = new DatagramPacket(imageData, imageData.length, serverAddress, port);

                    // Send the frame over UDP
                    socket.send(packet);
                    System.out.println("Frame sent: " + imageData.length + " bytes");

                    // Control frame rate
                    elapsedTime = System.currentTimeMillis() - startTime;
                    sleepTime = frameTime - elapsedTime; // if frames go out every 50ms and only 30ms has elpased, sleep 20ms
                    if (sleepTime > 0) {
                        Thread.sleep(sleepTime);
                        System.out.println("had a good sleep");
                    }
                    startTime = System.currentTimeMillis();
                }if(frame.samples != null){
                    System.out.println("audio samples sent");
                    baos = new ByteArrayOutputStream(); // we are writing the image to a bytearrayoutput stream then converting to a normal bytearray
                    baos.write(1);
                    audioData = baos.toByteArray();
                    packet = new DatagramPacket(audioData, audioData.length, serverAddress, port);
                    socket.send(packet);

                }










            }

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