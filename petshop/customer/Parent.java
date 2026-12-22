package petshop.customer;

import petshop.CheckoutRequest;
import petshop.PetShop;
import petshop.pet.Pet;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;

public class Parent extends Customer {
    private int numberOfChildren;
    private BlockingQueue<Pet> selectedPets;
    private BlockingQueue<Boolean> familyFinished;
    private CountDownLatch choosingFinished;

    public Parent(String name, PetShop petShop, int numberOfChildren) {
        super(name, petShop);
        this.numberOfChildren = numberOfChildren;
        this.selectedPets = new LinkedBlockingQueue<>();
        this.familyFinished = new LinkedBlockingQueue<>();
        this.choosingFinished = new CountDownLatch(numberOfChildren);
    }

    public void addSelectedPet(Pet pet) throws InterruptedException {
        selectedPets.put(pet);
    }

    public void childFinishedChoosing() {
        choosingFinished.countDown();
    }

    public void awaitFamilyFinished() throws InterruptedException {
        familyFinished.take();
    }

    @Override
    public void run() {
        petShop.enterShop();
        try {
            choosingFinished.await();

            List<Pet> pets = new ArrayList<>();
            selectedPets.drainTo(pets);

            for (Pet pet : pets) {
                petShop.goToCheckout(new CheckoutRequest(this, pet));
            }

            for (int i = 0; i < numberOfChildren; i++) {
                familyFinished.put(Boolean.TRUE);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            petShop.leaveShop();
        }
    }
}
