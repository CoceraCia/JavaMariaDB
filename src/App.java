import java.util.InputMismatchException;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        options();
    }

    public static void menu() {
        System.out.println("1. Perform Transactional Sale");
        System.out.println("2. See Products");
        System.out.println("3. Exit");
    }

    public static void options() {
        Scanner sc = new Scanner(System.in);
        DataBaseController db = new DataBaseController();

        try {
            while (true) {
                menu();
                System.out.print("Enter your option: ");
                int option = sc.nextInt();
                sc.nextLine();
                switch (option) {
                    case 1:
                        System.out.print("Enter Product ID: ");
                        int productId = sc.nextInt();
                        sc.nextLine();
                        System.out.print("Enter Units to Sell: ");
                        int units = sc.nextInt();
                        sc.nextLine();

                        db.transactionSale(productId, units);
                        break;
                    case 2:
                        db.showProducts();
                        break;
                    case 3:
                        return;
                    default:
                        System.out.println("Invalid range");
                }
            }
        } catch (InputMismatchException e) {
            System.out.println("Please enter a valid format");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        } finally {
            System.out.println("Exiting...");
            sc.close();
            db.closeConnection();
        }
    }
}