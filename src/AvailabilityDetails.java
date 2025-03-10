package src;

import java.util.concurrent.atomic.AtomicInteger;

public class AvailabilityDetails {
    private AtomicInteger usersAvailable;
    public AvailabilityDetails() {
        usersAvailable = new AtomicInteger(0);
    }

    public void availabilityIncrease(){
        usersAvailable.incrementAndGet();
    }

    public void availabilityDecrease(){
        usersAvailable.decrementAndGet();
    }
    public int getAvailability(){
        return usersAvailable.get();
    }
}
