import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

public class ProjectContact {
    static Scanner input = new Scanner(System.in);
    // file where all accounts and their contacts are saved between runs
    // kept in the user's home folder so it's the same file no matter where the program is run from
    static final String DATA_FILE = System.getProperty("user.home") + File.separator + "contacts_data.txt";
    // kept contacts here in case of reuse? replaced with personalList depending on account
    static ArrayList<Contact> contacts = new ArrayList<>();
    // holds every account; filled from DATA_FILE by loadData() when the program starts
    static AccountsList accountList = new AccountsList();
    // the account that is logged in (set during login / sign up)
    static Account currentAccount = new Account();
    // account's own contact list to add to and remove from
    static ArrayList<Contact> currentContactList = currentAccount.getPersonalList();

    public static void main(String[] args) {

        // load saved accounts and contacts from the file (if it exists)
        loadData();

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
                    // look up the account (use .equals() to compare Strings, not ==)
                    Account found = findAccount(usernameInput);
                    if (found != null && found.getPassword().equals(passwordInput)) {
                        // switch to the real saved account so its contacts are used
                        currentAccount = found;
                        currentContactList = found.getPersonalList();
                        System.out.println("Login successful!");
                        validOption = true;
                    } else {
                        System.out.println("Incorrect username or password. Try again or create an account.");
                        System.out.println("1. Log in");
                        System.out.println("2. Sign up");
                        userInput = input.nextLine();
                    }
                    break;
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
                    if (findAccount(username) != null) {
                        System.out.println("That username is already taken. Please try again.");
                    } else if (!password.equals(confirmedPassword)) {
                        System.out.println("Passwords do not match. Please try again.");
                    } else {
                        // create new account (Account class provides an empty contact list)
                        Account newAccount = new Account();
                        newAccount.setUsername(username);
                        newAccount.setPassword(password);
                        accountList.existingAccounts.add(newAccount);
                        currentAccount = newAccount;
                        currentContactList = newAccount.getPersonalList();
                        // save right away so the new account exists next time
                        saveData();
                        System.out.println("Created a new account successfully! Logging in...");
                        validOption = true;
                    }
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

            System.out.print("\nChoose an option: ");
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
                    saveData();
                    System.out.println("Logging out...");
                    break;

                default:
                    System.out.println("\nInvalid choice. Try again.");
            }
        }

        System.out.println("Program closed.");
    }


    // SAVE / LOAD
    // File format (one item per line, fields separated by "|"):
    //   ACCOUNT|username|password
    //   CONTACT|name|phone|email     <- belongs to the ACCOUNT line above it

    // writes every account and its contacts to DATA_FILE (overwrites the old file)
    static void saveData() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_FILE))) {
            for (Account account : accountList.existingAccounts) {
                writer.println("ACCOUNT|" + clean(account.getUsername()) + "|" + clean(account.getPassword()));
                for (Contact c : account.getPersonalList()) {
                    writer.println("CONTACT|" + clean(c.name) + "|" + clean(c.phone) + "|" + clean(c.email));
                }
            }
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }

    // reads DATA_FILE and rebuilds the accounts and their contact lists
    static void loadData() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return; // first run, nothing saved yet
        }
        try (Scanner reader = new Scanner(file)) {
            Account account = null; // the account that CONTACT lines are added to
            while (reader.hasNextLine()) {
                // -1 keeps empty fields (e.g. a contact with no email)
                String[] parts = reader.nextLine().split("\\|", -1);
                if (parts[0].equals("ACCOUNT") && parts.length == 3) {
                    account = new Account();
                    account.setUsername(parts[1]);
                    account.setPassword(parts[2]);
                    accountList.existingAccounts.add(account);
                } else if (parts[0].equals("CONTACT") && parts.length == 4 && account != null) {
                    account.getPersonalList().add(new Contact(parts[1], parts[2], parts[3]));
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Could not load data: " + e.getMessage());
        }
    }

    // removes "|" from text so it can't break the file format
    static String clean(String text) {
        return text.replace("|", "");
    }

    // returns the account with this username, or null if none exists
    static Account findAccount(String username) {
        for (Account account : accountList.existingAccounts) {
            if (account.getUsername().equals(username)) {
                return account;
            }
        }
        return null;
    }


    // REQUIRED INPUT
    // keeps asking until the user enters something that isn't blank
    static String readRequired(String prompt) {
        while (true) {
            System.out.print(prompt);
            // clean() first, so an entry of only "|" also counts as blank
            String text = clean(input.nextLine()).trim();
            if (!text.isEmpty()) {
                return text;
            }
            System.out.println("This field cannot be left blank. Please try again.");
        }
    }


    // EMAIL VALIDATION
    // checks that the email has an @ with text before it, and a period after the @
    // with text on both sides of it (e.g. name@example.com)
    static boolean isValidEmail(String email) {
        int atIndex = email.indexOf('@');
        // must have exactly one @, and it can't be the first character
        if (atIndex <= 0 || atIndex != email.lastIndexOf('@')) {
            return false;
        }
        // must have a period after the @ (not right after it) and not at the very end
        int dotIndex = email.lastIndexOf('.');
        return dotIndex > atIndex + 1 && dotIndex < email.length() - 1;
    }

    // keeps asking for an email until the user enters a valid one
    static String readValidEmail(String prompt) {
        while (true) {
            System.out.print(prompt);
            String email = input.nextLine().trim();
            if (isValidEmail(email)) {
                return email;
            }
            System.out.println("Invalid email. It must include an @ symbol and a period (example: name@example.com). Please try again.");
        }
    }


    // ADD CONTACT
    static void addContact() {
        System.out.println("\n--- ADD CONTACT ---");

        String name = readRequired("Name: ");

        String phone = readRequired("Phone Number: ");

        String email = readValidEmail("Email: ");

        currentContactList.add(new Contact(name, phone, email));
        saveData();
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
                saveData();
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

                contact.name = readRequired("New Name: ");

                contact.phone = readRequired("New Phone Number: ");

                contact.email = readValidEmail("New Email: ");

                saveData();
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
    public static class AccountsList {
        // attributes
        private ArrayList<Account> existingAccounts = new ArrayList<>();
        // make a toString() method instead to be properly written to file?
        private ArrayList<String> stringsAccountsList;
    }
}