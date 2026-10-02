import java.util.ArrayList;
import java.util.Scanner;

public class ProjectContact {

    static Scanner input = new Scanner(System.in);
    static ArrayList<Contact> contacts = new ArrayList<>();

    public static void main(String[] args) {

        System.out.println("========================");
        System.out.println("     PROJECT CONTACT");
        System.out.println("========================");

        System.out.print("Enter username: ");
        String username = input.nextLine();

        System.out.print("Enter password: ");
        String password = input.nextLine();

        System.out.println("\nWelcome, " + username + "!");

        boolean running = true;

        while (running) {

            System.out.println("\n----- MAIN MENU -----");
            System.out.println("1. View Contacts");
            System.out.println("2. Add Contact");
            System.out.println("3. Remove Contact");
            System.out.println("4. Edit Contact");
            System.out.println("5. Search Contacts");
            System.out.println("6. Log Out");

            System.out.print("Choose an option: ");
            String choice = input.nextLine();

            switch (choice) {

                case "1":
                    viewContacts();
                    break;

                case "2":
                    addContact();
                    break;

                case "3":
                    removeContact();
                    break;

                case "4":
                    editContact();
                    break;

                case "5":
                    searchContact();
                    break;

                case "6":
                    running = false;
                    System.out.println("Logging out...");
                    break;

                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }

        System.out.println("Program closed.");
    }


    // ADD CONTACT
    static void addContact() {

        System.out.println("\n--- ADD CONTACT ---");

        System.out.print("Name: ");
        String name = input.nextLine();

        System.out.print("Phone Number: ");
        String phone = input.nextLine();

        System.out.print("Email: ");
        String email = input.nextLine();

        contacts.add(new Contact(name, phone, email));

        System.out.println("Contact added successfully.");
    }


    // VIEW CONTACTS
    static void viewContacts() {

        System.out.println("\n--- CONTACT LIST ---");

        if (contacts.isEmpty()) {
            System.out.println("No contacts found.");
            return;
        }

        for (int i = 0; i < contacts.size(); i++) {

            System.out.println((i + 1) + ". " + contacts.get(i));
        }
    }


    // REMOVE CONTACT
    static void removeContact() {

        viewContacts();

        if (contacts.isEmpty()) {
            return;
        }

        System.out.print("\nEnter contact number to remove: ");

        try {

            int number = Integer.parseInt(input.nextLine());

            if (number >= 1 && number <= contacts.size()) {

                Contact removed = contacts.remove(number - 1);

                System.out.println(
                        removed.name + " was removed."
                );

            } else {

                System.out.println("Invalid contact number.");
            }

        } catch (Exception e) {

            System.out.println("Please enter a valid number.");
        }
    }


    // EDIT CONTACT
    static void editContact() {

        viewContacts();

        if (contacts.isEmpty()) {
            return;
        }

        System.out.print("\nEnter contact number to edit: ");

        try {

            int number = Integer.parseInt(input.nextLine());

            if (number >= 1 && number <= contacts.size()) {

                Contact contact = contacts.get(number - 1);

                System.out.print("New Name: ");
                contact.name = input.nextLine();

                System.out.print("New Phone Number: ");
                contact.phone = input.nextLine();

                System.out.print("New Email: ");
                contact.email = input.nextLine();

                System.out.println("Contact updated.");

            } else {

                System.out.println("Invalid contact number.");
            }

        } catch (Exception e) {

            System.out.println("Please enter a valid number.");
        }
    }


    // SEARCH CONTACT
    static void searchContact() {

        System.out.print("\nEnter name to search: ");

        String search = input.nextLine();

        boolean found = false;

        for (Contact contact : contacts) {

            if (contact.name.toLowerCase()
                    .contains(search.toLowerCase())) {

                System.out.println(contact);

                found = true;
            }
        }

        if (!found) {
            System.out.println("No matching contacts found.");
        }
    }


    // CONTACT CLASS
    static class Contact {

        String name;
        String phone;
        String email;

        Contact(String name, String phone, String email) {

            this.name = name;
            this.phone = phone;
            this.email = email;
        }

        public String toString() {

            return "Name: " + name
                    + " | Phone: " + phone
                    + " | Email: " + email;
        }
    }
}