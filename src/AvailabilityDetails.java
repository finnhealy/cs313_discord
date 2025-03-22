package src;

import java.util.concurrent.atomic.AtomicInteger;

public class AvailabilityDetails { //  this is a class used to store the amount of available users in each chatroom
    private AtomicInteger usersAvailable; // an arraylist of objects of this class exists on the server
    public AvailabilityDetails() {
        usersAvailable = new AtomicInteger(0);
    }

    public void availabilityIncrease(){
        usersAvailable.incrementAndGet();
    } // atomic integers mean that changes are atomic, done in one operation and cannot be interupted
    // if i was to use normal integers then two operations -> getting the value of the integer and then changing it
    // if interrupt happens after you get the value but before updating it, race conditions are caused.
    public void availabilityDecrease(){

        try {
            Thread.sleep(1);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        usersAvailable.decrementAndGet();
    }
    public int getAvailability(){
        return usersAvailable.get();
    }
}
