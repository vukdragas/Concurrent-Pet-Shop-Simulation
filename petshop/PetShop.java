package petshop;

import petshop.pet.Pet;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public class PetShop {
    private AtomicInteger currentVisitors;
    private int revenue;
    private ConcurrentLinkedQueue<Pet> pets;
    private BlockingQueue<CheckoutRequest> checkoutQueue;

    public PetShop() {
        this.currentVisitors = new AtomicInteger(0);
        this.revenue = 0;
        this.pets = new ConcurrentLinkedQueue<>();
        this.checkoutQueue = new LinkedBlockingQueue<>();
    }

    public void addPet(Pet pet) {
        pets.add(pet);
    }

    public Pet getRandomPet() {
        Pet[] snapshot = pets.toArray(new Pet[0]);
        if (snapshot.length == 0) {
            return null;
        }
        return snapshot[ThreadLocalRandom.current().nextInt(snapshot.length)];
    }

    public void enterShop() {
        currentVisitors.incrementAndGet();
    }

    public void leaveShop() {
        currentVisitors.decrementAndGet();
    }

    public int getCurrentVisitors() {
        return currentVisitors.get();
    }

    public void goToCheckout(CheckoutRequest request)
            throws InterruptedException {
        checkoutQueue.put(request);
    }

    public CheckoutRequest getNextCheckout()
            throws InterruptedException {
        return checkoutQueue.take();
    }

    public synchronized void processCheckout(CheckoutRequest request) {
        int price = request.getPet().getPrice();
        revenue += price;
        System.out.println(request.getParent().getName() + " bought "
                + request.getPet() + " for " + price + " Ft");
    }

    public synchronized int getRevenue() {
        return revenue;
    }
}
