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
        availabilityTest test = new availabilityTest(); // this test spins up 50 sender threads to the server
        List<Thread> senderThreads = new ArrayList<>(); // each of these threads will make numerous availability changes
        for (int i = 0; i < 50; i++) {  // the threads will make an equal number of increments and decrements
            int finalI = i; // a listener thread is then created to make sure the availability is back to normal
            Thread t = new Thread(() -> test.Sender(finalI));
            t.start();
            senderThreads.add(t);
        }

        for (Thread a : senderThreads) {
            a.join();
        }
        try {
            Thread.sleep(30000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        String availability  = test.getAvailability(51);
        System.out.println(availability);
        System.out.println("should be 1, just the listening thread has availability");




    }


    public String getAvailability(int id){
        try {
            Socket echoSocket = new Socket("localhost", 1234); // connects to server
            BufferedReader in = new BufferedReader(new InputStreamReader(echoSocket.getInputStream())); // used to get input from server
            PrintWriter out = new PrintWriter(echoSocket.getOutputStream(), true); // used to print to server
            String username = "Sender_" + id;
            out.println(username); // server expects username when a client joins
            String usernameAck = in.readLine(); // read in the acknowledement from server
            out.println(username + " : @availabilityRequest"); // ask the server for the availability in chatroom 1
            String recieved = in.readLine(); // this availabilty should = 1, just the listener thread
            out.println(username + " : exit"); // tells the server it is exiting the server
            return recieved; // returns the availability recieved
        }catch(IOException e){
            System.out.println(e);
        }
        return "error";
    }

    public void Sender(int id) {
        try {
            Socket echoSocket = new Socket("localhost", 1234); // connects to server
            BufferedReader in = new BufferedReader(new InputStreamReader(echoSocket.getInputStream())); // used to get input from server
            PrintWriter out = new PrintWriter(echoSocket.getOutputStream(), true); // used to print to server
            String username = "Sender_" + id;
            out.println(username);
            for(int i = 0; i < 150; i++){
                out.println(username + ": @availability : " + "1" ); // Increase availability 20 times
                out.println(username + ": @availability : " + "0" ); // Decrease availability 20 times

            }

            out.println(username + " : exit");


        }catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
