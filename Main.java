import petshop.Cashier;
import petshop.PetShop;
import petshop.customer.Child;
import petshop.customer.Customer;
import petshop.customer.Parent;
import petshop.pet.ChineseHamster;
import petshop.pet.CornSnake;
import petshop.pet.GuineaPig;
import petshop.pet.Pet;
import petshop.pet.SenegalParrot;
import petshop.pet.TurkishAngora;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        PetShop petShop = new PetShop();

        List<Pet> pets = new ArrayList<>();
        pets.add(new CornSnake("Kaa", 2));
        pets.add(new CornSnake("Nagini", 1));
        pets.add(new ChineseHamster("Pip", 1));
        pets.add(new ChineseHamster("Squeak", 2));
        pets.add(new GuineaPig("Cocoa", 3));
        pets.add(new GuineaPig("Biscuit", 2));
        pets.add(new SenegalParrot("Rio", 4));
        pets.add(new TurkishAngora("Mishka", 3));
        for (Pet pet : pets) {
            petShop.addPet(pet);
        }

        Cashier cashier = new Cashier(petShop);

        String[] parentNames = {"Anna", "Balazs", "Csilla"};
        int[] childCounts = {2, 1, 3};
        String[][] childNames = {
                {"Adam", "Aliz"},
                {"Bence"},
                {"Cili", "Csaba", "Csenge"}
        };

        List<Parent> parents = new ArrayList<>();
        List<Child> children = new ArrayList<>();
        for (int i = 0; i < parentNames.length; i++) {
            Parent parent = new Parent(parentNames[i], petShop, childCounts[i]);
            parents.add(parent);
            for (int j = 0; j < childCounts[i]; j++) {
                children.add(new Child(childNames[i][j], parent));
            }
        }

        if (pets.size() < children.size()) {
            throw new IllegalStateException("There must be at least as many pets as children");
        }

        int totalTasks = pets.size() + 1 + parents.size() + children.size();
        ExecutorService executor = Executors.newFixedThreadPool(totalTasks);

        try {
            for (Pet pet : pets) {
                executor.submit(pet);
            }
            executor.submit(cashier);

            List<Future<?>> customerFutures = new ArrayList<>();
            for (Customer parent : parents) {
                customerFutures.add(executor.submit(parent));
            }
            for (Customer child : children) {
                customerFutures.add(executor.submit(child));
            }

            for (Future<?> future : customerFutures) {
                future.get();
            }

            int expectedRevenue = 0;
            for (Pet pet : pets) {
                if (pet.isSelected()) {
                    expectedRevenue += pet.getPrice();
                }
            }
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
            while (petShop.getRevenue() < expectedRevenue && System.nanoTime() < deadline) {
                Thread.sleep(20);
            }
        } catch (ExecutionException e) {
            System.err.println("A customer task failed: " + e.getCause());
        } finally {
            executor.shutdownNow();
        }

        if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
            System.err.println("Warning: some tasks did not terminate in time");
        }

        System.out.println("Daily revenue: " + petShop.getRevenue() + " Ft");
    }
}
