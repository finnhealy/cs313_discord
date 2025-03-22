package src;

import java.util.concurrent.atomic.AtomicInteger;

public class BrokenAvailabilityDetails { // see comments for availabilityDetails class, very similar just not atomic
    private int usersAvailable;
    public BrokenAvailabilityDetails() {
        usersAvailable = 0;
    }

    public void availabilityIncrease(){

        usersAvailable++; // this is actually 2 operations
    }

    public void availabilityDecrease(){
        try {
            Thread.sleep(1);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        usersAvailable--;
    }
    public int getAvailability(){

        return usersAvailable;
    }
}
