package assignment.quiz2;

public class Main {
    public static void main(String[] args) {
        Monster mon = new Monster("T-Rex", 100);
        Robot rbt = new Robot("Macross", 90);

        mon.hancurkan(new Gedung());
        rbt.hancurkan(new Tiang());
    }
}
