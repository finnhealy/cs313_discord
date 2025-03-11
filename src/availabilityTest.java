package src;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import src.helper;
import static java.lang.Thread.sleep;
import static src.helper.CheckColorTest;

public class availabilityTest {
    public static void main(String[] args) throws InterruptedException {
        availabilityTest test = new availabilityTest();
        List<Thread> senderThreads = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            int finalI = i;
            Thread t = new Thread(() -> test.Sender(finalI));
            t.start();
            senderThreads.add(t);
        }

        for (Thread a : senderThreads) {
            a.join();
        }
        try {
            Thread.sleep(20000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        String availability  = test.getAvailability(51);
        System.out.println(availability);
        System.out.println("should be 1, just the listening thread has availability");




    }


    public String getAvailability(int id){
        try {
            Socket echoSocket = new Socket("localhost", 7); // connects to server
            BufferedReader in = new BufferedReader(new InputStreamReader(echoSocket.getInputStream())); // used to get input from server
            PrintWriter out = new PrintWriter(echoSocket.getOutputStream(), true); // used to print to server
            String username = "Sender_" + id;
            out.println(username);
            String usernameAck = in.readLine();
            out.println(username + " : @availabilityRequest");
            String recieved = in.readLine();
            out.println(username + " : exit");
            return recieved;
        }catch(IOException e){
            System.out.println(e);
        }
        return "error";
    }

    public void Sender(int id) {
        try {
            Socket echoSocket = new Socket("localhost", 7); // connects to server
            BufferedReader in = new BufferedReader(new InputStreamReader(echoSocket.getInputStream())); // used to get input from server
            PrintWriter out = new PrintWriter(echoSocket.getOutputStream(), true); // used to print to server
            String username = "Sender_" + id;
            out.println(username);
            for(int i = 0; i < 100; i++){
                out.println(username + ": @availability : " + "1" ); // Increase availability 20 times
            }
            for(int i = 0; i < 100; i++){
                out.println(username + ": @availability : " + "0" ); // Decrease availability 20 times
            }
            out.println(username + " : exit");


        }catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
