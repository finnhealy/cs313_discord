package src;

import java.util.concurrent.atomic.AtomicBoolean;

public class webcam {
    // sender is on port 6000
    // reciever on port 6001
    int sendPort = 6001 ;
    int recievePort = 6002;
    public webcam(boolean isInitiator, String address){
        if (isInitiator){
            this.sendPort = 6001;
            this.recievePort = 6002;
        }else{
            this.sendPort = 6002;
            this.recievePort = 6001;
        }
        System.out.println("starting webcam request using sendport : " + sendPort + " recievePort : " + recievePort + " address : " + address);
        Thread r = new Thread(new src.webcamReciever(recievePort));
        r.start();
        Thread s = new Thread(new src.webcamSender(sendPort, address));
        s.start();
    }

    public static void main(String[] args){
        //new webcam(6001, 6000);
    }
}
