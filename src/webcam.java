package src;

import java.util.concurrent.atomic.AtomicBoolean;

public class webcam {
    // sender is on port 6000
    // reciever on port 6001
    int sendPort = 6001 ;
    int recievePort = 6002;
    AtomicBoolean webcamBusy;
    public webcam(boolean isInitiator, String address, AtomicBoolean webcamBusy){ // class which spawns a webcamsend process and a webcamrecieve process using opposite ports depending on who initiated the call
        System.out.println("webcam class has been called");
        this.webcamBusy = webcamBusy;
        AtomicBoolean running = new AtomicBoolean(true);
        if (isInitiator){
            this.sendPort = 6001;
            this.recievePort = 6002;
        }else{
            this.sendPort = 6002;
            this.recievePort = 6001;
        }
        System.out.println("starting webcam request using sendport : " + sendPort + " recievePort : " + recievePort + " address : " + address);
        System.out.println("value of running variable is" + running.get());
        Thread r = new Thread(new src.webcamReciever(running, recievePort, webcamBusy));
        r.start();
        Thread s = new Thread(new src.webcamSender(running, sendPort, address));
        s.start();

    }

    public static void main(String[] args){
        new webcam(args[0].trim().equals("1"), args[1], new AtomicBoolean(true));
    }
}
