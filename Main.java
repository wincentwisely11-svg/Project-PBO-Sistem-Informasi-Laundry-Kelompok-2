import java.util.Scanner;
import dao.*;

public class Main {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        int pilihan;

        do {
            // ===== Tampilan menu =====
            System.out.println("==================================");
            System.out.println("        SISTEM INFORMASI LAUNDRY  ");
            System.out.println("==================================");
            System.out.println("1. Menu Pelanggan");
            System.out.println("2. Menu Layanan");
            System.out.println("3. Menu Transaksi");
            System.out.println("0. Keluar");
            System.out.println("----------------------------------");
            System.out.print("Pilih menu : ");
            pilihan = input.nextInt();
            System.out.println();

            // ===== Proses pilihan =====
            switch (pilihan) {
                case 1:
                    customerdao.menuPelanggan(input);
                    break;
                case 2:
                    layanandao.menuLayanan(input); 
                    break;
                case 3:
                    transaksidao.menuTransaksi(input);
                    break;
                case 0:
                    System.out.println("Terima kasih, program selesai.");
                    break;
                default:
                    System.out.println("Pilihan tidak valid, coba lagi.");
            }
            System.out.println();

        } while (pilihan != 0);

        input.close();
    }
}
