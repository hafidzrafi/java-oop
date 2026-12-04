package assignment.quiz2;

public class Robot extends Karakter {
    int armor;

    public Robot(String nama, int armor) {
        this.armor = armor;
        this.nama = nama;
    }

    @Override
    public void hancurkan(DestroyAble da) {
        da.hancur();
        System.out.println(" Oleh " + this.nama);
    }
}
