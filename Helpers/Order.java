package Helpers;

public class Order {
    private String clientName;
    private int teas;
    private int coffees;
    private boolean isDiscarded;


    public Order(String clientName, int teas, int coffees) {
        this.clientName = clientName;
        this.teas = teas;
        this.coffees = coffees;
    }

    public String getClientName() {
        return clientName;
    }

    public int getTeas() {
        return teas;
    }

    public int getCoffees() {
        return coffees;
    }

    public boolean isDiscarded() {
        return isDiscarded;
    }

    public void setDiscarded(boolean discarded) {
        isDiscarded = discarded;
    }

    public void setTeas(int teas) {
        this.teas = teas;
    }

    public void setCoffees(int coffees) {
        this.coffees = coffees;
    }
}
