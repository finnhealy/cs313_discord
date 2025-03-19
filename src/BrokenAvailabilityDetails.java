package src;

import java.util.concurrent.atomic.AtomicInteger;

public class BrokenAvailabilityDetails {
    private int usersAvailable;
    public BrokenAvailabilityDetails() {

        usersAvailable = 0;
    }

    public void availabilityIncrease(){
        usersAvailable++;
    }

    public void availabilityDecrease(){
        usersAvailable--;
    }
    public int getAvailability(){
        return usersAvailable;
    }
}
