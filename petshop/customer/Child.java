package petshop.customer;

import petshop.pet.Pet;

import java.util.concurrent.ThreadLocalRandom;

public class Child extends Customer {
    private Parent parent;

    public Child(String name, Parent parent) {
        super(name, parent.getPetShop());
        this.parent = parent;
    }

    @Override
    public void run() {
        petShop.enterShop();
        try {
            Thread.sleep(ThreadLocalRandom.current().nextInt(1000, 3001));

            Pet selectedPet = null;
            while (selectedPet == null && !Thread.currentThread().isInterrupted()) {
                Pet candidate = petShop.getRandomPet();
                if (candidate == null) {
                    break; 
                }
                if (candidate.select()) {
                    selectedPet = candidate;
                }
            }

            if (selectedPet != null) {
                parent.addSelectedPet(selectedPet);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            parent.childFinishedChoosing();
            try {
                parent.awaitFamilyFinished();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                petShop.leaveShop();
            }
        }
    }
}
