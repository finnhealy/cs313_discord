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
    private ConcurrentHashMap<String, PrintWriter> clientWriters; // used to hold the ClientID : printwriter for all clients
    private HashMap<String, ArrayList<String>> clients; // list of clients that have joined since the server began, not really used.
    private ArrayList<ArrayList<String>> chatrooms; // list containing 5 lists, each inside list is the clients in  chatrooms 1-5
    private ArrayList<MessageHistory> history; // arraylist of 5 messageHistory objects, each object contains the history for each chatroom
    private ReentrantReadWriteLock chatroomlock; // used to ensure efficent but thread safe operations on the chatrooms list
    private PrintWriter out; // out and in readers for the client
    private BufferedReader in;
    private String clientID;
    private int chatroom; // what chatroom the client is in
    private Boolean active = true; // updated if the client exits, possibly not needed
    private colourChangeHandler colourChangeHandler; // this links to a class that is used to handle all colour changes in a thread safe manner
    private ArrayList<AvailabilityDetails> availabilities; // availability for each chatroom, handles all availability changes in a thread safe manner
    public ClientHandler(Socket clientSocket,
                         ConcurrentHashMap<String, PrintWriter> clientWriters,
                         HashMap<String, ArrayList<String>> clients,
                         ArrayList<ArrayList<String>> chatrooms,
                         ArrayList<MessageHistory> history,
                         ReentrantReadWriteLock chatroomlock,
                         colourChangeHandler colourChangeHandler, ArrayList<AvailabilityDetails> availabilities) {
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
                    HandleIncomingMessage(); // if theres input ready from the user, handle it.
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
        if (messageSplit.length < 2 || messageSplit[1].trim().isEmpty()) { // server requires mesages in the form CLIENTID : message (at least, possibly more colons)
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

        if(input.contains("@receiveFile")){ // this is a user responding to a send file request and agreeing to recieve the file
            handleRecieverRequest(input);
            return;
        }

        if(input.contains("@RejectFileRequest")){
            handleFileRequestRejection(input);
        }

        if(input.contains("@RejectWebcamRequest")){
            handleWebcamRequestRejection(input);
        }



        if(input.contains("@availabilityRequest")){ // a user is asking for the availability in their chatroom
            displayAvailability();
            return;
        }

        if(input.contains("@webcamSend")){ // a  user is trying to initiate a webcam call with another user
            handleWebcamInitiator(input);
            return;
        }
        if(input.contains("@webcamReceive")){ // a user is repsonding to a webcam initiation request
            handleWebcamRecipient(input);
            return;
        }

        if(input.contains("@availability")){ // a user is updating their availability status
            handleAvailabilityChange(input);
            return;
        }



        if(input.contains("@color")){ // a user is making a  color change inside of a chatroom
            if(!helper.isValidColorChange(input)){
                out.println("invalid color change request. request recieved: " + input);
                return;
            }
            String color = messageSplit[2].trim();
            colourChangeHandler.addToQueue(new ColorRequest(chatroom, color));
            //handleColourChange(color);  this is the non thread safe implementation
            return;
        }

        String message = messageSplit[1].trim(); // client sends a message including their id e.g. "finn: hi" so split to get message
        String targetClient = input.split(" ")[1].substring(1); //  get the recipent by getting the name after the @
        if (message.charAt(0) == '@') { // if message begins with @ it's a private message
            sendPrivateMessage(message, targetClient);
            return;
        }

        if (message.startsWith("//->")) { // this is a request to change chatroom
            if(!(helper.isValidChatroom(message.charAt(4)) && message.length() == 5 )){
                out.println("invalid chatroom change request. request recieved: " + input);
                return;
            }
            handleChatroomChange(message.charAt(4));
            return;
        }

        broadcastMessage(input); // if none of these commands are seen, its a normal message so broadcast it to that chatroom
    }

    private void handleWebcamRequestRejection(String input) {
        String[] messageSplit = input.split(":");
        String target = messageSplit[2].trim();
        clientWriters.get(target).println("@RejectWebcamRequest" + " : " + clientID);

    }

    private void handleFileRequestRejection(String input) {
        String[] messageSplit = input.split(":");
        String target = messageSplit[2].trim();
        System.out.println(input);
        clientWriters.get(target).println("@RejectFileRequest" + " : " + clientID);
    }

    private void handleWebcamRecipient(String input) { // user is responding to a webcam initiation request

        String[] messageSplit = input.split(":"); // splits it up by " : "
        String target = messageSplit[2].trim(); // get the client they wish to video call with
        String address = messageSplit[3].trim(); // get the users IP address
        if(clientWriters.containsKey(target)){
            clientWriters.get(target).println("@webcamReceive" + " : " + clientID + " : " + address); // send message to other party with the clients name and ip address
        }else{
            out.println("@RejectWebcamRequest" + " : " + target); // spoof a rejection request from non exsistent client so exsiting client cancels request
        }

    }

    private void handleWebcamInitiator(String input) { // a  user is trying to initiate a webcam call with another user

        String[] messageSplit = input.split(":");  // very similar to handleWebcamRecipient method
        String target = messageSplit[2].trim();
        String address = messageSplit[3].trim();
        if(clientWriters.containsKey(target)){
            clientWriters.get(target).println("@webcamSend" + " : " + clientID + " : " + address);  // send message to other party with the clients name and ip address
        }else{
            out.println("@RejectWebcamRequest" + " : " + target); // spoof a rejection request from non exsistent client so exsiting client cancels request
        }

    }

    private void handleRecieverRequest(String input) { // user is agreeing to recieve a file (responding to a send request)
        if(!helper.isValidRecieverRequest(input)){
            out.println("invalid reciever request. request recieved: " + input);
            return;
        }
        input = input.split(":", 2)[1].trim(); // splits the input after the first : to get rid of the clientID
        String[] message = input.split(" : ");
        String target = message[1].trim();
        String address = message[2].trim(); // sends a message to the file sender with the clientname, ip address and port
        String port = message[3].trim(); // note : port is set at 5321 ( i think) so probably not needed but gives flexibility to change port if needed
        if(clientWriters.containsKey(target)){
            clientWriters.get(target).println(clientID + " : @receiveFile " + " : " + address + " : " + port); // send message to that recipent
        }else{
            out.println("@RejectWebcamRequest" + " : " + target); // spoof a rejection request from non exsistent client so exsiting client cancels request
        }
    }

    private void handleSenderRequest(String input) { // user is requesting to send a file to another user
        System.out.println("Handling sender request");
        if(!helper.isValidSenderRequest(input)){
            out.println("invalid sender request. request recieved: " + input);
            return;
        }
        input = input.split(":", 2)[1].trim(); // splits the input after the first : to get rid of the clientID
        String[] message = input.split(" : "); // valid request of the form Sender : @sendFile : reciever : filepath
        String reciever = message[1].trim();
        String filePath = message[2].trim(); // sends the clientID, filename and filetype to the user
        String filetype = message[3].trim(); // the filetype can be image, video or livevideo. anything else will be stored as a normal file and not displayed
        File file = new File(filePath);
        String fileName = file.getName();
        if(clientWriters.containsKey(reciever)){
            clientWriters.get(reciever).println(clientID + " : @sendFile " + " : " + fileName + " : " + filetype); // send message to that recipent
        }else{
            out.println("@RejectFileRequest" + " : " + reciever); // spoof a rejection request from non exsistent client so exsiting client cancels request
        }


    }

    private void handleAvailabilityChange(String input) { // user is updating their availability
        if(!helper.isValidAvailabilityChange(input)){
            out.println("invalid availability change request. request recieved: " + input);
            return;
        }
        String upOrDown = input.split(":")[2].trim();
        if (upOrDown.equals("1")) {
            availabilities.get(chatroom).availabilityIncrease(); // if its a 1, increase availabilty
        }else{ // validation to make sure that the user cant just keep sending availability increases is done client side.
            availabilities.get(chatroom).availabilityDecrease(); // if its a 0, decrease availabilty
        }
    }

    private void displayAvailability(){
        out.println("The number of available users in your chatroom is " + availabilities.get(chatroom).getAvailability());
    }

    public void  handleColourChange(String color){ // this is a non thread safe implementation of colour changes
        chatroomlock.readLock().lock();  // when one color change is being printed out to clients it could be interupted
        try { // by another client also making color changes leading to an order mix up and getting oclor changes in the wrong order
            chatrooms.get(chatroom).forEach(client -> {
                clientWriters.get(client).println("//c :" + color);
            });

        } finally {
            chatroomlock.readLock().unlock();
        }

    }



    public void HandleExit() throws IOException {
        in.close();
        out.close(); // gets called if the client types exit or closes the window, removes them from clientWriters ( V important) and closes socket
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
        } // fairly self explanatory, if its a private message and targetclient exists send them the messgae
        // possibly add in a line or two to explain to the client if they tried to message a non existing client
    }

    public void handleChatroomChange(char number){
        chatroomlock.writeLock().lock(); // solution to chatroom concurrency problem
        try {
            chatrooms.get(chatroom).remove(clientID); // handles a client changing chatroom
            chatroom = number - '0' - 1; // converts the char '1' into a integer 0, used to get the first chatroom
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