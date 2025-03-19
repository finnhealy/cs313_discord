package src;
import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import src.helper;

public class ClientHandler implements Runnable {
    private Socket clientSocket;
    private ConcurrentHashMap<String, PrintWriter> clientWriters;
    private HashMap<String, ArrayList<String>> clients;
    private ArrayList<ArrayList<String>> chatrooms;
    private ArrayList<MessageHistory> history;
    private ReentrantReadWriteLock chatroomlock;
    private PrintWriter out;
    private BufferedReader in;
    private String clientID;
    private int chatroom;
    private Boolean active = true;
    private colourChangeHandler colourChangeHandler;
    private ArrayList<BrokenAvailabilityDetails> availabilities;
    public ClientHandler(Socket clientSocket,
                         ConcurrentHashMap<String, PrintWriter> clientWriters,
                         HashMap<String, ArrayList<String>> clients,
                         ArrayList<ArrayList<String>> chatrooms,
                         ArrayList<MessageHistory> history,
                         ReentrantReadWriteLock chatroomlock,
                         colourChangeHandler colourChangeHandler, ArrayList<BrokenAvailabilityDetails> availabilities) {
        this.clientSocket = clientSocket;
        this.clientWriters = clientWriters;
        this.clients = clients;
        this.chatrooms = chatrooms;
        this.history = history;
        this.chatroomlock = chatroomlock;
        this.colourChangeHandler = colourChangeHandler;
        this.availabilities = availabilities;
    }

    @Override
    public void run() {

        login();
        while(true) {
            try {
                if(active && in.ready()){
                    HandleIncomingMessage();
                }
            } catch (Exception e) {
                System.out.println("exception caught");
                System.out.println("error user " + clientID + " has disconnected");
                System.out.println(e);
                out.println("Error : you have been disconnected from the server");
                try {
                    System.out.println("client " + clientID + " has crashed but has been handled properly");
                    HandleExit();
                } catch (Exception ex) {
                    System.out.println("another error occured when trying to do exit procedure, exit not handled properly");
                    throw new RuntimeException(ex);
                }
                throw new RuntimeException(e);
            }
        }
    }


    public void login(){
        try{
            out = new PrintWriter(clientSocket.getOutputStream(), true); // used to send output to this client
            in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream())); // used to get the input from each client
            clientID = in.readLine(); // gets the clientID from the server
            if (! clients.containsKey(clientID)){ // if client doesn't already exist
                clients.put(clientID, new ArrayList<String>()); // add client to client array
                System.out.println("new client");
                out.println("new client id created: " + clientID); // tell client their id has been created
            }else{
                System.out.println("client already exists"); // otherwise welcome them back
                out.println("Welcome back: " + clientID);
            }
            clientWriters.put(clientID, out); // creates a new printwriter for the client and adds a new entry to the hashmap
            chatroom = 0; // automatically puts the client in chatroom 1
            availabilities.get(chatroom).availabilityIncrease(); // when user joins increase availability by 1
            chatroomlock.writeLock().lock(); // lock the chatroom for writing
            try{
                chatrooms.get(chatroom).add(clientID); // solution to chatroom concurrnecy problem
            }finally{
                chatroomlock.writeLock().unlock(); // all locks need to have finally statement with  unlock
            }
            history.get(chatroom).printHistory(out); // print the history for that chatroom


        }catch(IOException e){
            throw new RuntimeException(e);
        }

    }

    public void HandleIncomingMessage() throws IOException, java.lang.ArrayIndexOutOfBoundsException {
        String input = in.readLine();
        System.out.println(input);
        String[] messageSplit = input.split(":");
        if (messageSplit.length < 2 || messageSplit[1].trim().isEmpty()) {
            out.println("error, server should have recieved message of format username : message but message received was " + input);
            return;
        }
        if (messageSplit[1].trim().equals("exit")) { // if they exit, remove client from hashmap and break, essentially ending the thread. 'finally' statement may be needed later to close resources?
            availabilities.get(chatroom).availabilityDecrease(); // when user joins increase availability by 1
            HandleExit();
            return;
        }

        if (input.contains("debug")) {
            System.out.println("Client Length:" + clients.size());
            System.out.println("ClientWriters Length:" + clientWriters.size());
            System.out.println(chatrooms);
        }

        if (input.contains("@sendFile")){ // this is a user requesting to swap metadata for private file trasnfer
            handleSenderRequest(input);
            return;
        }

        if(input.contains("@recieveFile")){
            handleRecieverRequest(input);
            return;
        }



        if(input.contains("@availabilityRequest")){
            displayAvailability();
            return;
        }

        if(input.contains("@webcamSend")){
            handleWebcamInitiator(input);
        }
        if(input.contains("@webcamRecieve")){
            handleWebcamRecipient(input);
        }

        if(input.contains("@availability")){
            handleAvailabilityChange(input);
            return;
        }



        if(input.contains("@color")){
            if(!helper.isValidColorChange(input)){
                out.println("invalid color change request. request recieved: " + input);
                return;
            }
            String color = messageSplit[2].trim();
            colourChangeHandler.addToQueue(new ColorRequest(chatroom, color));
            //handleColourChange(color);
            return;
        }

        String message = messageSplit[1].trim(); // client sends a message including their id e.g. "finn: hi" so split to get message
        String targetClient = input.split(" ")[1].substring(1); //  get the recipent by getting the name after the @
        if (message.charAt(0) == '@') { // if message begins with @ it's a private message
            sendPrivateMessage(message, targetClient);
            return;
        }

        if (message.startsWith("//->")) {
            if(!(helper.isValidChatroom(message.charAt(4)) && message.length() == 5 )){
                out.println("invalid chatroom change request. request recieved: " + input);
                return;
            }
            handleChatroomChange(message.charAt(4));
            return;
        }

        broadcastMessage(input);
    }

    private void handleWebcamRecipient(String input) {
        if(!helper.isValidWebcamRecieveRequest(input)){
            out.println("invalid webcam recieve request. request recieved: " + input);
            return;
        }
        String[] messageSplit = input.split(":");
        String target = messageSplit[2].trim();
        String address = messageSplit[3].trim();
        clientWriters.get(target).println("@webcamRecieve" + " : " + clientID + " : " + address); // send message to that recipent

    }

    private void handleWebcamInitiator(String input) {
        if(!helper.isValidWebcamSendRequest(input)){
            out.println("invalid webcam Send request. request recieved: " + input);
            return;
        }
        String[] messageSplit = input.split(":");
        String target = messageSplit[2].trim();
        String address = messageSplit[3].trim();
        clientWriters.get(target).println("@webcamSend" + " : " + clientID + " : " + address); // send message to that recipent

    }

    private void handleRecieverRequest(String input) {
        if(!helper.isValidRecieverRequest(input)){
            out.println("invalid reciever request. request recieved: " + input);
            return;
        }
        input = input.split(":", 2)[1].trim(); // splits the input after the first : to get rid of the clientID
        String[] message = input.split(" : ");
        String target = message[1].trim();
        String address = message[2].trim();
        String port = message[3].trim();
        clientWriters.get(target).println(clientID + " : @recieveFile " + " : " + address + " : " + port); // send message to that recipent
    }

    private void handleSenderRequest(String input) {
        if(!helper.isValidSenderRequest(input)){
            out.println("invalid sender request. request recieved: " + input);
            return;
        }
        input = input.split(":", 2)[1].trim(); // splits the input after the first : to get rid of the clientID
        String[] message = input.split(" : "); // valid request of the form Sender : @sendFile : reciever : filepath
        String reciever = message[1].trim();
        String filePath = message[2].trim();
        String imageType = message[3].trim();
        File file = new File(filePath);
        String fileName = file.getName();
        clientWriters.get(reciever).println(clientID + " : @sendFile " + " : " + fileName + " : " + imageType); // send message to that recipent


    }

    private void handleAvailabilityChange(String input) {
        if(!helper.isValidAvailabilityChange(input)){
            out.println("invalid availability change request. request recieved: " + input);
            return;
        }
        String upOrDown = input.split(":")[2].trim();
        if (upOrDown.equals("1")) {
            availabilities.get(chatroom).availabilityIncrease();
        }else{
            availabilities.get(chatroom).availabilityDecrease();
        }
    }

    private void displayAvailability(){
        out.println("The number of available users in your chatroom is " + availabilities.get(chatroom).getAvailability());
    }

    public void  handleColourChange(String color){
        chatroomlock.readLock().lock(); // solution to chatroom concurrency problem - possibly make a copy of the list here and check if client is null?
        try {
            chatrooms.get(chatroom).forEach(client -> { // locked for reading, iterate through list of clients in the chatroom and send the message
                clientWriters.get(client).println("//c :" + color);
            });

        } finally {
            chatroomlock.readLock().unlock();
        }

    }



    public void HandleExit() throws IOException {
        in.close();
        out.close();
        clientSocket.close();
        chatroomlock.writeLock().lock(); // solution to chatroom concurrency problem
        try {
            clientWriters.remove(clientID); // chatroom is locked here as the user is exiting and needs to  be removed
            chatrooms.get(chatroom).remove(clientID);
        } finally {
            chatroomlock.writeLock().unlock();
        }
        active = false;

    }

    public void sendPrivateMessage(String message, String targetClient) throws IOException {
        if (clientWriters.containsKey(targetClient)) {
            clientWriters.get(targetClient).println("private message from " + clientID + ": " + message.split(" ", 2)[1]); // send message to that recipent
        }
    }

    public void handleChatroomChange(char number){
        chatroomlock.writeLock().lock(); // solution to chatroom concurrency problem
        try {
            chatrooms.get(chatroom).remove(clientID);
            chatroom = number - '0' - 1;
            System.out.println(chatroom);
            chatrooms.get(chatroom).add(clientID);
        } finally {
            chatroomlock.writeLock().unlock();
        }
        history.get(chatroom).printHistory(out); // print the history for that chatroom

    }

    public void broadcastMessage(String input){
        history.get(chatroom).addMessage(input); // if not a private message, add to the history for that chatroom
        chatroomlock.readLock().lock(); // solution to chatroom concurrency problem - possibly make a copy of the list here and check if client is null?
        try {
            chatrooms.get(chatroom).forEach(client -> { // locked for reading, iterate through list of clients in the chatroom and send the message
                if (!client.equals(clientID)) {
                    clientWriters.get(client).println(input);
                }

            });
        } finally {
            chatroomlock.readLock().unlock();
        }
    }
}