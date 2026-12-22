# Concurrent-Pet-Shop-Simulation

A multithreaded Java simulation of a busy pet shop. Pets change mood on their own, children browse and pick pets, parents pay for them, and a cashier processes the payments, all running as concurrent tasks on an `ExecutorService`.

## Overview

| Actor | Class | Behaviour |
|---|---|---|
| Pet | `Pet` + 5 subclasses | Randomly changes state, hunger and thirst every 2-5 s until interrupted. |
| Child | `Child` | Browses for 1-3 s, picks a random unselected pet (retrying on failure), then waits until the family may leave. |
| Parent | `Parent` | Waits for all children to choose, sends one checkout request per pet, then releases the family. |
| Cashier | `Cashier` | Takes checkout requests from a blocking queue and processes them until interrupted. |
| Shop | `PetShop` | Holds the pets, visitor count, checkout queue and revenue. |

Pet prices: `CornSnake` 30000, `ChineseHamster` 5000, `GuineaPig` 12000, `SenegalParrot` 75000, `TurkishAngora` 120000.

## Project structure

```
Main.java
petshop/
├── Cashier.java
├── CheckoutRequest.java
├── PetShop.java
├── State.java
├── pet/        Pet, CornSnake, ChineseHamster, GuineaPig, SenegalParrot, TurkishAngora
└── customer/   Customer, Parent, Child
```

## Concurrency design

- **No double sales:** `Pet.select()` is synchronized and returns `true` only for the first caller.
- **Pet storage:** the shop keeps pets in a `ConcurrentLinkedQueue` and counts visitors with an `AtomicInteger`.
- **Child-to-parent coordination:** selected pets travel through a `BlockingQueue`. A `CountDownLatch` tells the parent when every child has finished choosing. A second `BlockingQueue` of tokens releases the children once the parent has paid.
- **Payments:** parents put requests into a `LinkedBlockingQueue`; the cashier blocks on `take()`. `processCheckout()` and `getRevenue()` are synchronized, so the revenue is always consistent.
- **Shutdown:** `Main` waits for all customer futures, waits (up to 5 s) until the cashier has processed every purchase, then calls `shutdownNow()` and `awaitTermination()`. Every blocking call handles `InterruptedException` and restores the interrupt flag, so no task runs forever.
- **Thread pool:** it has one thread per task (pets + cashier + parents + children). Every task blocks or sleeps, so a smaller pool could deadlock.

## Requirements

JDK 11 or newer (`javac -version` to check).

## Build and run

From the project root:

macOS / Linux:
```bash
javac -d out Main.java $(find petshop -name '*.java')
java -cp out Main
```

Windows (PowerShell):
```powershell
javac -d out Main.java (Get-ChildItem petshop -Recurse -Filter *.java).FullName
java -cp out Main
```

## Example output

The order and the pets bought vary from run to run.

```
Balazs bought Cocoa (3) for 12000 Ft
Anna bought Pip (1) for 5000 Ft
Anna bought Rio (4) for 75000 Ft
Csilla bought Mishka (3) for 120000 Ft
Csilla bought Biscuit (2) for 12000 Ft
Csilla bought Kaa (2) for 30000 Ft
Daily revenue: 254000 Ft
```

The simulation takes about 3-4 seconds and then exits on its own. There is one purchase per child, and no pet is ever sold twice.

## Configuration

Edit the pets, parents and children in `Main.java`. The shop must have at least as many pets as there are children in total, otherwise `Main` refuses to start.
