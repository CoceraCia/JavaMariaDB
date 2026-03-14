import java.util.InputMismatchException;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        options();
    }

    public static void menu() {
        System.out.println("1. Insert Client");
        System.out.println("2. Read Clients");
        System.out.println("3. Update Client");
        System.out.println("4. Delete Client");
        System.out.println("5. Exit");
    }

    public static void options() {
        Scanner sc = new Scanner(System.in);
        DataBaseController db = new DataBaseController();
        db.initDataBase();
        int id;
        String name;
        String city;
        try {
            while (true) {
                menu();
                System.out.print("Enter your option: ");
                int option = sc.nextInt();
                sc.nextLine();
                switch (option) {
                    case 1:
                        System.out.print("Enter client name: ");
                        name = sc.nextLine();
                        System.out.print("Enter client city: ");
                        city = sc.nextLine();
                        db.insertClient(name, city);
                        break;
                    case 2:
                        System.out.println("-----------Clients-----------");
                        db.readClients();
                        System.out.println("-----------------------------");
                        break;
                    case 3:
                        System.out.print("Enter client id to update: ");
                        id = sc.nextInt();
                        sc.nextLine();
                        System.out.print("Enter new client name: ");
                        name = sc.nextLine();
                        System.out.print("Enter new client city: ");
                        city = sc.nextLine();
                        db.updateClient(id, name, city);
                        break;
                    case 4:
                        System.out.print("Enter client id to delete: ");
                        id = sc.nextInt();
                        sc.nextLine();
                        db.deleteClient(id);
                        break;
                    case 5:
                        System.exit(0);
                        break;
                    default:
                        System.out.println("Invalid range");
                }
            }
        } catch (InputMismatchException e) {
            System.out.println("Please enter a valid format");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        } finally {
            sc.close();
        }

    }

}