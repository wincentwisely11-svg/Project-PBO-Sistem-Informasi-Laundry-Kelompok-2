import java.util.Scanner;
import dao.*;
import model.User;

public class Main {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        int pilihan;

        User userLogin = null;
        System.out.println("==================================");
        System.out.println("               LOGIN              ");
        System.out.println("==================================");
        while (userLogin == null) {
            System.out.print("Username : ");
            String username = input.nextLine();
            System.out.print("Password : ");
            String password = input.nextLine();

            userLogin = userdao.loginUser(username, password);
            if (userLogin == null) {
                System.out.println("Username atau password salah");
                System.out.println();
            }
        }

        System.out.println();
        System.out.println("Selamat datang, " + userLogin.getNama() + "!");
        System.out.println();

        do {
            // ===== Tampilan menu =====
            System.out.println("==================================");
            System.out.println("        SISTEM INFORMASI LAUNDRY  ");
            System.out.println("==================================");
            System.out.println("Login sebagai : " + userLogin.getNama());
            System.out.println("----------------------------------");
            System.out.println("1. Menu Pelanggan");
            System.out.println("2. Menu Layanan");
            System.out.println("3. Menu Transaksi");
            System.out.println("4. Menu User");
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
                case 4:
                    // Hanya admin (USR001) yang boleh masuk ke userdao
                    if (userdao.isAdmin(userLogin)) {
                        userdao.menuUser(input);
                    } else {
                        System.out.println("maaf, menu ini hanya bisa digunakan admin");
                    }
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
