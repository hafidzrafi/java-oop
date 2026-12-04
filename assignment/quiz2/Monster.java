package assignment.quiz2;

public class Monster extends Karakter {
    public int tenaga;

    public Monster(String nama, int tenaga) {
        this.tenaga = tenaga;
        this.nama = nama;
    }

    @Override
    public void hancurkan(DestroyAble da) {
        da.hancur();
        System.out.println(" Oleh " + this.nama);
    }
}
