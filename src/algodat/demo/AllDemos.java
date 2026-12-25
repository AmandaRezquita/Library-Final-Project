package algodat.demo;

/** Runs every demo in sequence and exits with code 1 if any check fails. */
public final class AllDemos {

    private AllDemos() {
    }

    /**
     * Runs all demos.
     *
     * @param args ignored
     */
    public static void main(String[] args) {
        LinkedListDemo.run();
        SortingDemo.run();
        StackDemo.run();
        QueueDemo.run();
        TreeDemo.run();
        GraphDemo.run();
        TripPlannerDemo.run();
        Check.finish();
        System.out.println("ALL ALGODAT DEMOS COMPLETED SUCCESSFULLY");
    }
}
