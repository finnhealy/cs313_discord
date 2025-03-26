package src;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class HistoryTest {
    public static void main(String args[]){
        List<Thread> senderThreads = new ArrayList<>();

        for(int i = 0;i<30;i++){
            int finalI = i;
            Thread t = new Thread(() -> sender(finalI));
            t.start();
            senderThreads.add(t);
        }
        for (Thread a : senderThreads) {
            try {
                a.join();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public static void sender(int id){
        try {
            Socket echoSocket = new Socket("localhost", 1234); // connects to server
            BufferedReader in = new BufferedReader(new InputStreamReader(echoSocket.getInputStream())); // used to get input from server
            PrintWriter out = new PrintWriter(echoSocket.getOutputStream(), true); // used to print to server
            String username = "Sender_" + id;
            out.println(username);
            for(int i = 0; i < 30; i++){
                out.println(username + ": hey" );
                out.println(username + ": @history");
            }
            out.println(username + " : exit");


        }catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
