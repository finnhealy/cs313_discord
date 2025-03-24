package src;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

public class chatRoom {
    private JPanel mainPanel;
    private JPanel southPanel;
    private JPanel eastPanel; // panel for spacing
    private JPanel westPanel; // panel for spacing
    private JPanel NorthPanel; // holds title and username labels
    private JPanel chatAreaPanel;  // Panel to hold the scrollable text area
    private JScrollPane chatScrollPane;  // JScrollPane to wrap JTextArea
    private JTextArea chatTextArea;  // JTextArea for displaying messages
    private JTextField messageTextField;  // User input field
    private JButton sendButton;
    private JButton chat1Button;
    private JButton chat2Button;
    private JButton chat3Button;
    private JButton chat4Button;
    private JButton chat5Button;
    private JComboBox isAvailable;
    private JLabel Title;
    private JLabel usernameLabel;
    Map<String, Color> colorMap = new HashMap<>();
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String username;
    private String availability = "Available";
    private String hostAddress; // this is the user's ip address

     // used to keep track of wether the user is available for live video sharing requests
    private static String filename;
    private static String filetype; // fields used to store detail or incoming file sharing request
    private static Boolean fileServiceBusy = false; // used to keep track of wether the user is available for file sharing requests
    private static String fileTarget; // user we are sending/ receving file from
    private static Boolean isFileReceiver;

    private boolean initiatedWebcamRequest;
    private static String webcamTarget;
    private static String webcamAddress; // fields used to store detail of incoming webcam request
    private static Boolean webcamBusy = false; // used to keep track of wether the user is available for webcam calls

    public chatRoom(String username, String serverAddress, int port) {
        Socket socket = new Socket();
        try{
            socket.connect(new InetSocketAddress("google.com", 80));
            hostAddress = String.valueOf(socket.getLocalAddress()).substring(1);
            System.out.println(hostAddress);
        }catch(IOException e){
            System.out.println("error occured when getting ip address " + e);
        }


        this.username = username;
        colorMap.put("red", Color.RED);
        colorMap.put("blue", Color.BLUE);
        colorMap.put("green", Color.GREEN);
        colorMap.put("orange", Color.ORANGE);
        colorMap.put("black", Color.BLACK);
        colorMap.put("pink", Color.PINK);


        isAvailable = new JComboBox<>(new String[]{"Available", "Unavailable"});

        isAvailable.addActionListener(e -> {
            if (!availability.equals((String) isAvailable.getSelectedItem())){
                availability = (String) isAvailable.getSelectedItem();
                if (availability.equals("Available")){
                    out.println(username + ": @availability : " + "1" );
                }else{
                    out.println(username + ": @availability : " + "0" );
                }
            }

        });

        // text area inside scroll panel
        chatTextArea = new JTextArea(20, 40);
        chatTextArea.setEditable(false);  // Can't get changed
        chatScrollPane = new JScrollPane(chatTextArea);  // for scroll function
        chatTextArea.setLineWrap(true);
        chatTextArea.setWrapStyleWord(true);

        // Layout setup
        chatAreaPanel = new JPanel();  // middle panel for text
        chatAreaPanel.setLayout(new BorderLayout());
        chatAreaPanel.add(chatScrollPane, BorderLayout.CENTER);  // Scroll panel for chat

        mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(chatAreaPanel, BorderLayout.CENTER);  // Add chat area panel to main panel

        // Bottom panel with input field and send button
        southPanel = new JPanel();

        messageTextField = new JTextField(30);
        sendButton = new JButton("Send");

        // define chatroom buttons
        westPanel = new JPanel();
        chat1Button = new JButton("Chatroom 1");
        chat2Button = new JButton("Chatroom 2");
        chat3Button = new JButton("Chatroom 3");
        chat4Button = new JButton("Chatroom 4");
        chat5Button = new JButton("Chatroom 5");
        //isAvailable = new JComboBox<>(new String[]{"Available", "Unavailable"});
        // attributes of southPanel
        southPanel.add(isAvailable);
        southPanel.add(messageTextField);
        southPanel.add(sendButton);

        // attributes of westPanel
        westPanel.setLayout(new GridLayout(5, 1)); // 5 rows, 1 column

        westPanel.add(chat1Button);
        westPanel.add(chat2Button);
        westPanel.add(chat3Button);
        westPanel.add(chat4Button);
        westPanel.add(chat5Button);


        mainPanel.add(southPanel, BorderLayout.SOUTH);  // Add input area to the bottom of the window
        mainPanel.add(westPanel, BorderLayout.WEST);

        chat1Button.addActionListener(e -> switchChat(1));
        chat2Button.addActionListener(e -> switchChat(2));
        chat3Button.addActionListener(e -> switchChat(3));
        chat4Button.addActionListener(e -> switchChat(4));
        chat5Button.addActionListener(e -> switchChat(5));





        // Action Listeners
        sendButton.addActionListener(e -> {
            try {
                sendMessage();
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        }); // sends message
        messageTextField.addActionListener(e -> {
            try {
                sendMessage();
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        });  // sends with hitting enter

        // Connect to server
        connectToServer(serverAddress, port);

        // Create JFrame
        JFrame frame = new JFrame("Chat Room - " + username);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                System.out.println("User closed chatroom. cleaning up");
                out.println(username + " : exit"); // sends message to server to remove that client
            }
        });
        frame.add(mainPanel);
        frame.pack();
        frame.setLocationRelativeTo(null);  // Center window on screen
        frame.setVisible(true);
    }

    private void connectToServer(String serverAddress, int port) {
        try {
            socket = new Socket(serverAddress, port);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            out.println(username);  //Sends name to server
            chatTextArea.append("Welcome to the DISORD chatroom.\nYou have been automatically placed in chatroom 1. \nTo change chatroom, please use the buttons provided, or if using terminal, type //->CHATROOMNUMBER.\nTo send private messages please type @username before your message.\nPrivate messages display only to the target user.\nYou do not need to be in the same chatroom as the recipient.\n");
            new Thread(this::listenForMessages).start(); // thread for listening

        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Unable to connect to server!", "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1); // fail care incorect port or host
        }
    }

    private void sendMessage() throws IOException {
        String message = messageTextField.getText().trim();
        System.out.println("sent" + message);

        if(message.contains("debug")){
            System.out.println("WebcamBusy : " + webcamBusy);
            System.out.println("file sharing busy: " + fileServiceBusy);
            System.out.println("file sharing fields are " + fileTarget + " " +  filename + " " + filetype + " filereceiver : " + isFileReceiver);
            System.out.println("webcam fields are " + webcamTarget + " " + webcamAddress + "initiated: " + initiatedWebcamRequest);

            messageTextField.setText("");
            return;
        }

        if(message.contains("@RejectWebcamRequest")){
            resetWebcamRecords();
        }

        if(message.contains("@RejectFileRequest")){
            resetFileRecords();
        }


        if(message.contains("@receiveFile")){ // if the client sends a message asking to recieve a file, we need to
            if (!message.split(" : ")[1].equals(fileTarget) || !isFileReceiver){
                chatTextArea.append(message + "\n");
                chatTextArea.append("you do not have an active send request from this user\n");
                messageTextField.setText("");
                return;
            }
            chatTextArea.append(message + "\n"); // add on their ip address and a port number before sending it out
            System.out.println("recieving file"); // and also start the socketserver to recieve the file
            recieveFile(message);
            message = addFileDetails(message);
            out.println(username + ": " + message);
            messageTextField.setText("");  // Clear text field
            System.out.println(message);
            return;
        }


        if(message.contains("@webcamReceive")){ // very similar to file recieve request
            if (!message.split(" : ")[1].equals(webcamTarget) || initiatedWebcamRequest){
                chatTextArea.append(message + "\n");
                chatTextArea.append("you do not have an active send request from this user\n");
                messageTextField.setText("");
                return;
            }
            if(helper.isValidWebcamRecieveRequest(message)) { // we need to add one their ip address
                chatTextArea.append(message + "\n"); // and set a flag to know who initiated the webcam call
                initiatedWebcamRequest = false; // flag is used to determine who gets which port number
                System.out.println("sent webcam recieve request, starting webcam");
                message = addWebcamDetails(message); // add on the ip address and sent the request
                updateWebcamRecieveDetails(message);
                startWebcam(webcamAddress);
                out.println(username + ": " + message);
                messageTextField.setText("");  // Clear text field
                return;
            }
            chatTextArea.append("Invalid request recieved: " + message + "\n");
            return;
        }
        if(message.contains("@webcamSend")){ // if a client initiates a webcam call
            if (message.split(" : ")[1].trim().equals(username)){
                chatTextArea.append(message + "\n");
                chatTextArea.append("you cannot send a send request to yourself. \n");
                messageTextField.setText("");
                return;
            }
            if(webcamBusy){
                chatTextArea.append(message + "\n");
                chatTextArea.append("your request has not been sent to server as you have an active webcam request. \n");
                messageTextField.setText("");
                return;
            }
            webcamBusy = true; // user is now unavailable for webcam requests
            if(helper.isValidWebcamSendRequest(message)) {
                chatTextArea.append(message + "\n");
                initiatedWebcamRequest = true; // set the flag so we know which port numbers to use for the call
                System.out.println("sent webcam send request, starting webcam");
                message = addWebcamDetails(message); // add on their ip address and send the message
                updateWebcamRecieveDetails(message);
                out.println(username + ": " + message);
                messageTextField.setText("");  // Clear text field
                return;
            }
            chatTextArea.append("Invalid request recieved: " + message + "\n");
            return;
        }
        if(message.contains("@sendFile")){
            if (message.split(" : ")[1].trim().equals(username)){
                chatTextArea.append(message + "\n");
                chatTextArea.append("you cannot send a send request to yourself. \n");
                messageTextField.setText("");
                return;
            }
            if(fileServiceBusy){
                chatTextArea.append(message + "\n");
                chatTextArea.append("your request has not been sent to server as you have an active file request. \n");
                return;
            }
            if(message.split(" : ").length == 3){ // if user does not specify to play video or livevideo just send with nooptionsspecified - image is detected automatically
                message = message + " : NoOptionsSpecified";
            }
            if(!updateFileDetails(message)){
                chatTextArea.append("File not valid, received message:" + message + "\n");
                messageTextField.setText("");
                return; // update file details also checks if file exists. if no, the request will not be sent to the server
            }


        }
        if (!message.isEmpty()) {
            out.println(username + ": " + message);
            messageTextField.setText("");  // Clear text field
        }
        chatTextArea.append(message + "\n");
    }

    private String addWebcamDetails(String message) {
        String output = message + " : " + hostAddress;
        return output; // adds on the ip address to the message before sending to server
    }

    private String addFileDetails(String message) {
        String[] messages = message.split(" : ");
        String target  = messages[1];
        String portNumber = "5321";
        String output = "@receiveFile : " + target + " : " + hostAddress + " : " + portNumber;
        return output; // adds on the portnumber, ip address.
    }


    private void updateWebcamRecieveDetails(String message) {
        String[] messageSplit = message.split(":");
        System.out.println("updating webcam target as " + messageSplit[1].trim());
        webcamTarget = messageSplit[1].trim(); // stores the name of the client we wish to web call with, not used currently
    }

    private void startWebcam(String address) {
        webcam w = new webcam(initiatedWebcamRequest, address); // start the webcam call, called when the user sends a reicevewebcamrequest or sends a recievewebcam request
    }

    private boolean updateFileDetails(String message) {
        String[] messages = message.split(" : ");
        File file = new File(messages[2]);
        if (!file.exists()){
            return false;
        }
        fileTarget = messages[1].trim();
        filename = messages[2];
        filetype = messages[3];
        fileServiceBusy = true;
        isFileReceiver = false;
        System.out.println("file details updated"); // updates the filename and filetype if we recieve a send request for a file
        return true;
    }

    private void recieveFile(String message) throws IOException {
        String port = "5321"; // change this to modify port used for file recieving (file sender  port would also need updated)
        Thread t = new Thread(new src.FileReciever(Integer.parseInt(port), filename, filetype));
        t.start(); // this is called when the user enters a filerecieverequest, starts the socketserver
    }


    private void listenForMessages() {
        try {
            String message;
            while ((message = in.readLine()) != null) {
                final String receivedMessage = message;
                String[] messageParts = message.split( " : ");
                System.out.println("recieved: " + message);
                if(message.contains("@RejectFileRequest")){
                    if (messageParts[1].trim().equals(fileTarget)){
                        resetFileRecords();
                    }else{
                        System.out.println("received reject file request from user who is not in the active request. odd.");
                    }

                }
                if(message.contains("@RejectWebcamRequest")){
                    if (messageParts[1].trim().equals(webcamTarget)){
                        resetWebcamRecords();
                    }
                    else{
                        System.out.println(messageParts[1].trim());
                        System.out.println(webcamTarget);
                        System.out.println("received reject file request from user who is not in the active request. odd.");
                    }
                }
                if (message.substring(0, 3).equals("//c")) {
                    handleColorChange(message);
                }
                if(message.contains("@sendFile")){
                    if(!fileServiceBusy){
                        System.out.println("filetarget is met");
                        fileServiceBusy = true; // user has received a request and is now unavailable for file services until services have been concluded or response is rejected
                        isFileReceiver = true;
                        System.out.println("handling send request");
                        handleIncomingSendRequest(message);
                    }else{
                        out.println(username + " : @RejectFileRequest : " + messageParts[0].trim());
                        continue;
                    }

                }
                if(message.contains("@receiveFile")){
                    if(!messageParts[0].trim().equals(fileTarget)){
                        out.println(username + " : @RejectFileRequest : " + messageParts[0].trim());
                        System.out.println("received a file receive request from a user who is not in the active request. odd.");
                        continue;
                    }else{
                        handleIncomingRecieveRequest(message);
                    }
                }if(message.contains("@webcamReceive")){
                    if(!messageParts[1].trim().equals(webcamTarget)){
                        out.println(username + " : @RejectWebcamRequest : " + messageParts[1].trim());
                        System.out.println("received a webcam receive request from a user who is not in the active request. odd.");
                        continue;
                    }else{
                        System.out.println("recieved webcam recieve request, starting webcam");
                        webcamAddress  = message.split(":")[2].trim();
                        startWebcam(webcamAddress);
                    }

                }if(message.contains("@webcamSend")){
                    if(!webcamBusy){
                        webcamBusy = true; // user has received a request and is now unavailable for webcam until services have been concluded or response is rejected
                        webcamAddress  = message.split(":")[2].trim();
                        webcamTarget = message.split(":")[1].trim();
                        initiatedWebcamRequest = false;
                    }else{
                        out.println(username + " : @RejectWebcamRequest : " + messageParts[1].trim());
                        continue;
                    }


                }
                SwingUtilities.invokeLater(() -> chatTextArea.append(receivedMessage + "\n"));
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
            SwingUtilities.invokeLater(() -> chatTextArea.append("[SYSTEM]: Connection lost...\n"));
        }
    }

    private void handleIncomingSendRequest(String message) {
        String[] messageParts = message.split(" : ");
        fileTarget = messageParts[0].trim();
        filename = messageParts[2].trim();
        filetype = messageParts[3].trim();
        chatTextArea.append("Debug message: recieved filename as " + filename + "\n");

    }

    private void handleIncomingRecieveRequest(String message) throws IOException {
        System.out.println("starting thread to recieve messages");
        String[] messageParts = message.split(" : ");
        String address = messageParts[2].trim();
        String port = messageParts[3].trim();
        System.out.println(address);
        System.out.println(port);
        System.out.println(filetype);
        Thread t = new Thread(new src.FileSender(address, Integer.parseInt(port), filename, filetype));
        t.start();
    }



    private void handleColorChange(String message) {
        String colorName = message.split(":")[1];

        chatTextArea.setForeground(colorMap.get(colorName));

    }


    private void switchChat(int chatNum){
        if(availability.equals("Available")){
            out.println(username + ": @availability : " + "0" ); // if user is available in the current chatroom, decrease availability by 1
        }

        chatTextArea.setText("");
        out.println(username + ": //->" + chatNum);

        if(availability.equals("Available")){
            out.println(username + ": @availability : " + "1" ); // if user is available, increase availability by 1
        }

    }

    public static void main(String[] args) {
        String username = args[0];
        String serverAddress = args[1];
        SwingUtilities.invokeLater(() -> new chatRoom(username, serverAddress, 1234));

    }

    public static void resetFileRecords(){
        filename = "";
        filetype = "";
        fileServiceBusy = false;
        fileTarget = "";
    }

    public static void resetWebcamRecords(){
        webcamTarget = "";
        webcamAddress = "";
        webcamBusy = false;
    }

}

