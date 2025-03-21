package src;

import javax.sound.sampled.*;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.util.Arrays;

public class MicReceiver {

    public static void main(String[] args) {
        int port = 6001;

        // Same AudioFormat as the sender
        AudioFormat format = new AudioFormat(48000, 16, 1, true, false);            DataLine.Info dataLineInfo = new DataLine.Info(TargetDataLine.class, format);

        try (DatagramSocket socket = new DatagramSocket(port)) {
            // 1) Open speaker line for playback
            DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);
            SourceDataLine speakers = (SourceDataLine) AudioSystem.getLine(info);
            speakers.open(format); // opens a line to the speakers
            speakers.start();

            byte[] buffer = new byte[65536];
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

            System.out.println("Listening for mic audio on port " + port);

            while (true) {
                // 2) Receive UDP packet
                socket.receive(packet);
                int length = packet.getLength();
                if (length < 1) continue; // if packet is empty move on


                byte[] data = Arrays.copyOfRange(buffer, 0, length); // copies data from the buffer to data array
                if (data[0] == 1) {
                    // The rest is raw PCM data

                    // 4) Write to speakers
                    speakers.write(data, 1, data.length - 1);
                    System.out.println("Played " + (data.length-1) + " bytes of audio.");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}