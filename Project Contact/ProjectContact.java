import java.util.ArrayList;
import java.util.Scanner;

public class ProjectContact {
    static Scanner input = new Scanner(System.in);
    // kept contacts here in case of reuse? replaced with personalList depending on account
    static ArrayList<Contact> contacts = new ArrayList<>();
    // for now creates new list, but will load all existing accounts eventually
    AccountsList accountList = new AccountsList();
    // creates empty account to fill in and update for session use
    static Account currentAccount = new Account();
    // account's own contact list to add to and remove from
    static ArrayList<Contact> currentContactList = currentAccount.getPersonalList();

    public void main(String[] args) {

        System.out.println("========================");
        System.out.println("     PROJECT CONTACT");
        System.out.println("========================");

        // Login system

        // Prompts to log in to existing account or make a new one
        System.out.println("Please enter an integer to make selections:");
        System.out.println("1. Log in");
        System.out.println("2. Sign up");
        String userInput = input.nextLine();

        // uses switch to check for option
        boolean validOption = false;
        while (!validOption){
            switch(userInput){
                // case 1 - log in with existing
                case "1":
                    // prompt for username
                    System.out.print("Enter username (case sensitive): ");
                    String usernameInput = input.nextLine();
                    // prompt for password
                    System.out.print("Enter password (case sensitive): ");
                    String passwordInput = input.nextLine();
                    // check if account exists, boolean needed or no?
                    boolean existingAccount = false;
                    for (Account account : accountList.existingAccounts){
                        if (usernameInput == account.getUsername()){
                            existingAccount = true;
                            // check if password to existing account is correct
                            if (existingAccount && passwordInput == account.getPassword()){
                                // set currentAccount attributes to logged in account for future use and reference
                                currentAccount.setUsername(usernameInput);
                                currentAccount.setPassword(passwordInput);
                                // notify the user
                                System.out.println("Login succesful!");
                                // end the loop
                                validOption = true;
                                break;
                            // if password is incorrect
                            } else if (passwordInput != account.getPassword()){
                                // notify and close the program to redo login
                                System.out.println("Incorrect username or password.  Please try again.");
                                System.exit(0);
                            }
                        // if account does not exist
                        } else if (usernameInput != account.getUsername()){
                            // notify and attempt the loop again
                            System.out.println("Login failed.  Try again or create an account.");
                            break;
                        }
                    }
                // case 2 - create account
                case "2":
                    // prompt for username
                    System.out.print("Create a username (case sensitive): ");
                    String username = input.nextLine();
                    // prompt for password
                    System.out.print("Create a password (case sensitive): ");
                    String password = input.nextLine();
                    // confirm password, check if it matches
                    System.out.print("Confirm your password: ");
                    String confirmedPassword = input.nextLine();
                    // create new instance of their account including personal contacts list
                    if (password == confirmedPassword){
                        // use previous input to create an account instance
                        // Account class already provides new empty ArrayList to store Contacts
                        currentAccount.setUsername(username);
                        currentAccount.setPassword(password);
                        accountList.existingAccounts.add(currentAccount);
                        // notify
                        System.out.println("Created a new account successfully! Logging in...");
                    }
                    validOption = true;
                    break;
                // default for any invalid inputs
                default:
                    System.out.println("Please select a valid option and try again.");
                    userInput = input.nextLine();
            }
        }

        // main menu
        // the menu and its functions have yet to be updated with account details

        // set which ArrayList to edit based on login account
        String currentUser = currentAccount.getUsername();
        System.out.println("\nWelcome, " + currentUser + "!");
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

        currentContactList.add(new Contact(name, phone, email));
        System.out.println("Contact added successfully.");
    }


    // VIEW CONTACTS
    static void viewContacts() {

        System.out.println("\n--- CONTACT LIST ---");

        if (currentContactList.isEmpty()) {
            System.out.println("No contacts found.");
            return;
        }

        for (int i = 0; i < currentContactList.size(); i++) {

            System.out.println((i + 1) + ". " + currentContactList.get(i));
        }
    }


    // REMOVE CONTACT
    static void removeContact() {
        viewContacts();
        if (currentContactList.isEmpty()) {
            return;
        }
        System.out.print("\nEnter contact number to remove: ");
        try {
            int number = Integer.parseInt(input.nextLine());
            if (number >= 1 && number <= currentContactList.size()) {
                Contact removed = currentContactList.remove(number - 1);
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

        if (currentContactList.isEmpty()) {
            return;
        }
        System.out.print("\nEnter contact number to edit: ");

        try {
            int number = Integer.parseInt(input.nextLine());
            if (number >= 1 && number <= currentContactList.size()) {
                Contact contact = currentContactList.get(number - 1);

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

        for (Contact contact : currentContactList) {
            if (contact.name.toLowerCase().contains(search.toLowerCase())) {
                System.out.println(contact);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No matching contacts found.");
        }
    }


    // CLASSES
    // Contact class
    static class Contact {
        // attributes
        private String name;
        private String phone;
        private String email;

        // constructor
        Contact(String name, String phone, String email) {
            this.name = name;
            this.phone = phone;
            this.email = email;
        }

        // functions
        public String toString() {
            return "Name: " + name
                    + " | Phone: " + phone
                    + " | Email: " + email;
        }
    }

    // Account class
    public static class Account {
        // private attributes
        private String username;
        private String password;
        private ArrayList<Contact> personalList;

        // constructor
        public Account(){
            this.username = "";
            this.password = "";
            this.personalList = new ArrayList<>();
        }

        // getters and setters
        public String getUsername() {
            return username;
        }
        public void setUsername(String username) {
            this.username = username;
        }
        public String getPassword() {
            return password;
        }
        public void setPassword(String password) {
            this.password = password;
        }
        public ArrayList<Contact> getPersonalList() {
            return personalList;
        }
        public void setPersonalList(ArrayList<Contact> personalList) {
            this.personalList = personalList;
        }
    }

//    // ContactList class - I'm not sure if this will be used but I commented it out just in case
//    public class ContactList {
//        // attributes
//        private String name;
//        private ArrayList<Contact> contacts;
//        private ArrayList<String> stringsContactList;
//
//        // constructor
//        public ContactList(){
//            name = "";
//            contacts = new ArrayList<Contact>();
//            String stringsContactList = "";
//        };
//
//        // getters
//        public String getName(){
//            return name;
//        };
//
//    }

    // AccountsList class
    public class AccountsList {
        // attributes
        private ArrayList<Account> existingAccounts;
        // make a toString() method instead to be properly written to file?
        private ArrayList<String> stringsAccountsList;
    }
}