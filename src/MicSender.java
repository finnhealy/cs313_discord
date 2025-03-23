package src;

import javax.sound.sampled.*;
import java.io.ByteArrayOutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.concurrent.atomic.AtomicBoolean;

public class MicSender implements Runnable {
    String senderAddress;
    int senderPort;
    AtomicBoolean running;
    public MicSender(AtomicBoolean running, String SenderAddress, int senderPort){
        this.senderAddress = SenderAddress;
        this.senderPort = senderPort;
        this.running = running;
    }

    public static void main(String[] args) {
        MicSender m = new MicSender(new AtomicBoolean(true), "10.12.105.99", 6001);
        m.run();
    }


    @Override
    public void run() {
        System.out.println("sending audio to " + senderAddress);
        Mixer.Info[] mixers = AudioSystem.getMixerInfo();  // array of information about the audio ports
        for (int i = 0; i < mixers.length; i++) {
            System.out.println(i + ": " + mixers[i].getName() + " : " + mixers[i].getDescription()); // iterates through each port giving informations
        }
        try (DatagramSocket socket = new DatagramSocket()) {
            InetAddress address = InetAddress.getByName(senderAddress);

            Mixer.Info selectedInfo = mixers[2]; // works on lab computers, index 4 for my macbook
            Mixer mixer = AudioSystem.getMixer(selectedInfo); // get the mixer that has the info we want, disablec currently uses sytems pecified default but leaving here for flexibility

            AudioFormat format = new AudioFormat(48000, 16, 1, true, false); // audio format that works on my macbook
            DataLine.Info dataLineInfo = new DataLine.Info(TargetDataLine.class, format); // starts capturing audio in the specified format

            TargetDataLine mic = (TargetDataLine) AudioSystem.getLine(dataLineInfo); // returns the mic capture line
            mic.open(format);
            mic.start(); // start capture
            System.out.println("Using device: " + selectedInfo.getName());

            System.out.println("Microphone opened. Sending data to " + senderAddress + ":" + senderPort);

            byte[] buffer = new byte[4096];

            while (running.get()) {
                // 2) Read PCM data from microphone
                int bytesRead = mic.read(buffer, 0, buffer.length); // read from the capture line
                /*System.out.println("Mic first 8 bytes: ");
                for (int i = 0; i < 8; i++) {
                    System.out.print(buffer[i] + " ");
                }*/
                if (bytesRead > 0) {
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    baos.write(1); // 1 = audio
                    baos.write(buffer, 0, bytesRead);

                    byte[] audioData = baos.toByteArray();
                    DatagramPacket packet = new DatagramPacket(audioData, audioData.length, address, senderPort);
                    socket.send(packet);
                    System.out.println("Sent " + audioData.length + " bytes from mic.");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}