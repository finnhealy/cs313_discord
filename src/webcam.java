package src;

public class webcam {
    // sender is on port 6000
    // reciever on port 6001
    int sendPort;
    int recievePort;
    public webcam(int sendPort, int recievePort){
        this.sendPort = sendPort;
        this.recievePort = recievePort;
        Thread r = new Thread(new src.webcamReciever(recievePort));
        r.start();
        Thread s = new Thread(new src.webcamSender(sendPort, "localhost"));
        s.start();
    }

    public static void main(String[] args){
        new webcam(6001, 6000);
    }
}
