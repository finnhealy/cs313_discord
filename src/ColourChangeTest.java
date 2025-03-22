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

public class ColourChangeTest {
    private static  AtomicInteger listenersReady = new AtomicInteger(0);
    private static  AtomicInteger sendersCompleted = new AtomicInteger(0);
    static List<List<String>> results = new ArrayList<>();;
    public static void main(String[] args) throws InterruptedException {
        ColourChangeTest test = new ColourChangeTest();
        List<Thread> listenerThreads = new ArrayList<>();
        List<Thread> senderThreads = new ArrayList<>();

        for (int i = 0; i < 2; i++) {
            int finalI = i;
            Thread t = new Thread(() -> test.Listener(finalI));
            t.start();
            listenerThreads.add(t);
        }
        while (listenersReady.get() < 2) {
            Thread.sleep(1000);
        }
        System.out.println("listeners ready");
        for (int i = 0; i < 8; i++) {
            int finalI = i;
            Thread t = new Thread(() -> test.Sender(finalI));
            t.start();
            senderThreads.add(t);
        }

        for (Thread a : senderThreads) {
            a.join();
        }

        for (Thread a : listenerThreads) {
            a.join();
        }
        boolean testpass = CheckColorTest(results);
        if(testpass){
            System.out.println("test passed");
        }else{
            System.out.println("test failed");
        }
        printResults();

        // Wait for all Sender Threads to finish



    }

    public void Listener(int id){
        // get set up to listen for messages
        List<String> input = new ArrayList<>();
        try{
            Socket echoSocket = new Socket("localhost", 1234); // connects to server
            echoSocket.setSoTimeout(5000); // this will end the test if no color changes recieved in 5 seconds
            BufferedReader in = new BufferedReader(new InputStreamReader(echoSocket.getInputStream())); // used to get input from server
            PrintWriter out = new PrintWriter(echoSocket.getOutputStream(), true); // used to print to server
            out.println("Listener_" + id);
            in.readLine();
            listenersReady.incrementAndGet();
            while(true){
                input.add(in.readLine());
            }
        }catch(IOException e){
            System.out.println("Server has processed all changes");
        }
        synchronized (results){
            results.add(input);
        }
    }

    public void Sender(int id) {
        // get set up to send messages
        //send messages
        String[] colours = {"red", "green", "orange", "blue", "black", "pink"};
        String randomColour;

        try {
            Socket echoSocket = new Socket("localhost", 1234); // connects to server
            BufferedReader in = new BufferedReader(new InputStreamReader(echoSocket.getInputStream())); // used to get input from server
            PrintWriter out = new PrintWriter(echoSocket.getOutputStream(), true); // used to print to server
            out.println("Sender_" + id);
            for(int i = 0; i < 8; i++){
                randomColour = helper.getRandom(colours);
                out.println(id + " : @color : " + randomColour);
            }

        }catch (IOException e) {
            throw new RuntimeException(e);
        }
        sendersCompleted.incrementAndGet();
    }

    private static void printResults() {
        for (int i = 0; i < results.size(); i++) {
            List<String> innerList = results.get(i);
            System.out.println("Sublist " + i + ": " + innerList);
        }
    }
}


