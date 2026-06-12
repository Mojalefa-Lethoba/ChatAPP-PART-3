package com.globalconnectchats1;

import java.util.Scanner;
import java.io.FileWriter;
import java.io.FileReader;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;

//  LOGIN CLASS (Part 1) 
class Login {
    String username;
    String password;
    String phoneNumber;
    String firstName;
    String lastName;
    
    public Login() {
        username = "";
        password = "";
        phoneNumber = "";
        firstName = "";
        lastName = "";
    }
    
    boolean checkUserName(String un) {
        if(un.contains("_") && un.length() <= 5) return true;
        return false;
    }
    
    boolean checkPasswordComplexity(String pw) {
        if(pw.length() < 8) return false;
        boolean hasBig = false, hasNum = false, hasSpecial = false;
        String specials = "!@#$%^&*()_+=-[]{};:'\",.<>/?|";
        for(int i=0; i<pw.length(); i++) {
            char c = pw.charAt(i);
            if(c>='A' && c<='Z') hasBig = true;
            if(c>='0' && c<='9') hasNum = true;
            if(specials.indexOf(c)>=0) hasSpecial = true;
        }
        return hasBig && hasNum && hasSpecial;
    }
    
    boolean checkCellPhoneNumber(String ph) {
        if(ph==null || !ph.startsWith("+27")) return false;
        String rest = ph.substring(3);
        if(rest.length()<9 || rest.length()>10) return false;
        for(int i=0; i<rest.length(); i++) {
            char c = rest.charAt(i);
            if(c<'0' || c>'9') return false;
        }
        return true;
    }
    
    String registerUser(String un, String pw, String ph, String fn, String ln) {
        if(!checkUserName(un)) {
            return "USERNAME IS NOT CORRECT FORMATTED; PLEASE ENSURE THAT YOUR USERNAME CONTAINS AN UNDERSCORE AND IS NO MORE THAN FIVE CHARACTERS IN LENGTH.";
        }
        if(!checkPasswordComplexity(pw)) {
            return "PASSWORD IS NOT CORRECTLY FORMATTED; PLEASE ENSURE THAT THE PASSWORD CONTAINS AT LEAST EIGHT CHARACTERS, A CAPITAL LETTER, A NUMBER AND A SPECIAL CHARACTER.";
        }
        if(!checkCellPhoneNumber(ph)) {
            return "CELL PHONE NUMBER INCORRECTLY FORMATTED OR DOES NOT CONTAIN INTERNATIONAL CODE.";
        }
        this.username = un;
        this.password = pw;
        this.phoneNumber = ph;
        this.firstName = fn;
        this.lastName = ln;
        return "USERNAME SUCCESSFULLY CAPTURED.\nPASSWORD SUCCESSFULLY CAPTURED.\nCELL PHONE NUMBER SUCCESSFULLY ADDED.\nWelcome " + fn + " " + ln + ", your account has been created!";
    }
    
    String loginUser(String un, String pw, String fn, String ln) {
        if(this.username.equals(un) && this.password.equals(pw)) {
            return "WELCOME " + fn + " " + ln + ", IT IS GREAT TO SEE YOU AGAIN.";
        } else {
            return "USERNAME OR PASSWORD INCORRECT, PLEASE TRY AGAIN.";
        }
    }
    
    String getUsername() { return username; }
}

//  MESSAGE CLASS (Part 2 + Part 3 extensions) 

class Message {
    String messageID;
    int messageNumber;
    String recipient;
    String messageText;
    String messageHash;
    Scanner scanner;
    
    // Part 2 arrays
    static ArrayList<String> allSentMessages = new ArrayList<String>();
    static int totalMessagesSent = 0;
    
    // Part 3 arrays
    static ArrayList<String> disregardedMessages = new ArrayList<String>();   // messages that were discarded
    static ArrayList<String> storedMessagesList = new ArrayList<String>();    // loaded from JSON file (each entry is a string with all details)
    static ArrayList<String> manageList = new ArrayList<String>();            // for manage operations (like IDs)
    static ArrayList<String> manageID = new ArrayList<String>();              // for manage IDs
    
    public Message(int num, Scanner s) {
        messageNumber = num;
        scanner = s;
        long id = (long)(Math.random() * 9000000000L) + 1000000000L;
        messageID = "" + id;
    }
    
    String checkRecipientCell(String cell) {
        if(cell.startsWith("+") && cell.length() <= 12) return "Cell number accepted.";
        return "Invalid cell number. Must start with + and be no more than 12 characters.";
    }
    
    String createMessageHash() {
        String firstTwo = messageID.substring(0,2);
        String[] words = messageText.trim().split("\\s+");
        String firstWord = words[0];
        String lastWord = words[words.length-1];
        messageHash = (firstTwo + ":" + messageNumber + ":" + firstWord + lastWord).toUpperCase();
        return messageHash;
    }
    
    String sentMessage() {
        System.out.println("\nWhat would you like to do?");
        System.out.println("1) Send Message");
        System.out.println("2) Discard Message");
        System.out.println("3) Store Message to send later");
        System.out.print("Your choice: ");
        String choice = scanner.nextLine();
        
        if(choice.equals("1")) {
            totalMessagesSent++;
            String record = "ID: " + messageID + "  |  Hash: " + messageHash +
                    "  |  To: " + recipient + "  |  Msg: " + messageText;
            allSentMessages.add(record);
            return "Message successfully sent.";
        }
        else if(choice.equals("2")) {
            // add to disregarded messages array
            String discardedRec = "Discarded: " + messageID + " - " + messageText;
            disregardedMessages.add(discardedRec);
            return "Press 0 to delete the message.";
        }
        else if(choice.equals("3")) {
            storeMessage();
            return "Message successfully stored.";
        }
        else {
            return "Invalid choice.";
        }
    }
    
    void storeMessage() {
        String json = "{\n";
        json = json + "  \"messageID\": \"" + messageID + "\",\n";
        json = json + "  \"messageNumber\": " + messageNumber + ",\n";
        json = json + "  \"recipient\": \"" + recipient + "\",\n";
        json = json + "  \"message\": \"" + messageText + "\",\n";
        json = json + "  \"hash\": \"" + messageHash + "\"\n}\n";
        FileWriter fw = null;
        try {
            fw = new FileWriter("stored_messages.json", true);
            fw.write(json);
            fw.close();
            System.out.println("Saved to stored_messages.json");
        } catch(IOException e) {
            System.out.println("Could not save: " + e.getMessage());
        }
    }
    
    //  PART 3 METHODS 
    
    // load stored messages from JSON file into storedMessagesList array
    static void loadStoredMessagesFromFile() {
        storedMessagesList.clear(); // refresh
        try {
            BufferedReader reader = new BufferedReader(new FileReader("stored_messages.json"));
            String line;
            String currentMsg = "";
            boolean inside = false;
            while((line = reader.readLine()) != null) {
                if(line.startsWith("{")) {
                    inside = true;
                    currentMsg = "";
                }
                if(inside) {
                    currentMsg = currentMsg + line + "\n";
                }
                if(line.startsWith("}")) {
                    inside = false;
                    // parse the JSON manually (very simple)
                    String id = extractField(currentMsg, "messageID");
                    String recip = extractField(currentMsg, "recipient");
                    String msg = extractField(currentMsg, "message");
                    String hash = extractField(currentMsg, "hash");
                    storedMessagesList.add("ID: " + id + " | Recipient: " + recip + " | Message: " + msg + " | Hash: " + hash);
                    manageID.add(id);
                    manageList.add("Stored message: " + id);
                }
            }
            reader.close();
        } catch(IOException e) {
            System.out.println("No stored messages file yet.");
        }
    }
    
    // helper to extract a value from JSON string
    static String extractField(String json, String field) {
        String search = "\"" + field + "\": \"";
        int start = json.indexOf(search);
        if(start == -1) return "?";
        start = start + search.length();
        int end = json.indexOf("\"", start);
        if(end == -1) return "?";
        return json.substring(start, end);
    }
    
    // a) Display sender (recipient) and message of all stored messages
    static void displayStoredMessagesSenderAndRecipient() {
        if(storedMessagesList.isEmpty()) {
            System.out.println("No stored messages found.");
            return;
        }
        System.out.println("\n STORED MESSAGES (Recipient & Message) ");
        for(String msg : storedMessagesList) {
            // each stored message string format: "ID: xxx | Recipient: yyy | Message: zzz | Hash: hhh"
            String[] parts = msg.split(" \\| ");
            for(String part : parts) {
                if(part.contains("Recipient")) {
                    System.out.print(part);
                }
                if(part.contains("Message")) {
                    System.out.println(" -> " + part);
                }
            }
        }
    }
    
    // b) Display longest stored message
    static void displayLongestStoredMessage() {
        if(storedMessagesList.isEmpty()) {
            System.out.println("No stored messages.");
            return;
        }
        String longest = "";
        for(String msg : storedMessagesList) {
            // extract message text after "Message: "
            int idx = msg.indexOf("Message: ");
            if(idx != -1) {
                String text = msg.substring(idx + 9);
                if(text.length() > longest.length()) {
                    longest = text;
                }
            }
        }
        System.out.println("\nLongest stored message: " + longest);
    }
    
    // c) Search for a message ID and display recipient and message
    static void searchByMessageID(String id) {
        boolean found = false;
        for(String msg : storedMessagesList) {
            if(msg.contains("ID: " + id)) {
                System.out.println("\nFound: " + msg);
                found = true;
                break;
            }
        }
        if(!found) System.out.println("No message with ID: " + id);
    }
    
    // d) Search all messages for a particular recipient
    static void searchByRecipient(String recip) {
        boolean found = false;
        System.out.println("\nMessages for recipient " + recip + ":");
        for(String msg : storedMessagesList) {
            if(msg.contains("Recipient: " + recip)) {
                System.out.println(msg);
                found = true;
            }
        }
        if(!found) System.out.println("None found.");
    }
    
    // e) Delete a message using the message hash (removes from file)
    static void deleteByMessageHash(String hash) {
        boolean deleted = false;
        ArrayList<String> newList = new ArrayList<String>();
        try {
            BufferedReader reader = new BufferedReader(new FileReader("stored_messages.json"));
            String line;
            String currentObj = "";
            boolean inside = false;
            while((line = reader.readLine()) != null) {
                if(line.startsWith("{")) {
                    inside = true;
                    currentObj = "";
                }
                if(inside) {
                    currentObj = currentObj + line + "\n";
                }
                if(line.startsWith("}")) {
                    inside = false;
                    String h = extractField(currentObj, "hash");
                    if(!h.equals(hash)) {
                        newList.add(currentObj);
                    } else {
                        deleted = true;
                    }
                }
            }
            reader.close();
            // rewrite file without deleted message
            FileWriter fw = new FileWriter("stored_messages.json");
            for(String obj : newList) {
                fw.write(obj);
            }
            fw.close();
            if(deleted) System.out.println("Message with hash " + hash + " successfully deleted.");
            else System.out.println("Hash not found.");
        } catch(IOException e) {
            System.out.println("Error reading file.");
        }
        // reload the storedMessagesList
        loadStoredMessagesFromFile();
    }
    
    // f) Display report of all stored messages (full details)
    static void displayStoredMessagesReport() {
        if(storedMessagesList.isEmpty()) {
            System.out.println("No stored messages.");
            return;
        }
        System.out.println("\n STORED MESSAGES REPORT ");
        for(String msg : storedMessagesList) {
            System.out.println(msg);
        }
    }
    
    //  GETTERS & SETTERS 
    void setRecipient(String r) { recipient = r; }
    void setMessageText(String m) { messageText = m; }
    String getMessageID() { return messageID; }
    String getMessageHash() { return messageHash; }
    String getRecipient() { return recipient; }
    String getMessageText() { return messageText; }
    
    static String printMessages() {
        if(allSentMessages.isEmpty()) return "No messages were sent this session.";
        String result = "\n ALL SENT MESSAGES \n";
        for(int i=0; i<allSentMessages.size(); i++) {
            result = result + "→ " + allSentMessages.get(i) + "\n";
        }
        return result;
    }
    
    static int returnTotalMessages() { return totalMessagesSent; }
}

//  MAIN APPLICATION 
public class GlobalConnectChats {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Login myLogin = new Login();
        
        System.out.println("  WELCOME TO GLOBAL CONNECT CHATS!");
        
        boolean exitProgram = false;
        while(!exitProgram) {
            System.out.println("\n MAIN MENU ");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose: ");
            int option = sc.nextInt();
            sc.nextLine();
            
            if(option == 1) {
                System.out.println("\n REGISTRATION ");
                System.out.print("First name: "); String f = sc.nextLine();
                System.out.print("Last name: "); String l = sc.nextLine();
                System.out.print("Username (underscore, max 5): "); String u = sc.nextLine();
                System.out.print("Password (8+, one capital, one number, one special): "); String p = sc.nextLine();
                System.out.print("Cell phone (+27 then 9-10 digits): "); String ph = sc.nextLine();
                String msg = myLogin.registerUser(u, p, ph, f, l);
                System.out.println("\n" + msg);
            }
            else if(option == 2) {
                System.out.println("\n LOGIN ");
                if(myLogin.getUsername().equals("")) {
                    System.out.println("No account! Register first.");
                } else {
                    System.out.print("First name: "); String f = sc.nextLine();
                    System.out.print("Last name: "); String l = sc.nextLine();
                    System.out.print("Username: "); String u = sc.nextLine();
                    System.out.print("Password: "); String p = sc.nextLine();
                    String result = myLogin.loginUser(u, p, f, l);
                    System.out.println("\n" + result);
                    
                    if(result.contains("WELCOME")) {
                        // load existing stored messages from file
                        Message.loadStoredMessagesFromFile();
                        
                        System.out.println("\nWelcome to GlobalChatsConnect.");
                        System.out.print("How many messages do you want to send? ");
                        int howMany = 0;
                        try {
                            howMany = Integer.parseInt(sc.nextLine());
                        } catch(Exception e) {
                            System.out.println("Invalid number. Back to menu.");
                            continue;
                        }
                        
                        boolean chatLoop = true;
                        int sentCount = 0;
                        
                        while(chatLoop) {
                            System.out.println("\n GLOBAL CHATS CONNECT ");
                            System.out.println("1) Send Messages");
                            System.out.println("2) Show recently sent messages");
                            System.out.println("3) Manage Stored Messages (Part 3)");
                            System.out.println("4) Quit");
                            System.out.print("Choice: ");
                            String chatChoice = sc.nextLine();
                            
                            if(chatChoice.equals("1")) {
                                while(sentCount < howMany) {
                                    sentCount++;
                                    System.out.println("\n MESSAGE " + sentCount + " of " + howMany + " ");
                                    Message myMsg = new Message(sentCount, sc);
                                    
                                    String phoneRecip = "";
                                    while(true) {
                                        System.out.print("Recipient cell (+27... max 12 chars): ");
                                        phoneRecip = sc.nextLine();
                                        String check = myMsg.checkRecipientCell(phoneRecip);
                                        System.out.println(check);
                                        if(check.equals("Cell number accepted.")) break;
                                    }
                                    myMsg.setRecipient(phoneRecip);
                                    
                                    String txt = "";
                                    while(true) {
                                        System.out.print("Message (max 250 chars): ");
                                        txt = sc.nextLine();
                                        if(txt.length() > 250) System.out.println("Too long! Must be ≤250.");
                                        else { System.out.println("Message received."); break; }
                                    }
                                    myMsg.setMessageText(txt);
                                    String hashValue = myMsg.createMessageHash();
                                    System.out.println("\n MESSAGE DETAILS ");
                                    System.out.println("Message ID   : " + myMsg.getMessageID());
                                    System.out.println("Message Hash : " + hashValue);
                                    System.out.println("Recipient    : " + myMsg.getRecipient());
                                    System.out.println("Message      : " + myMsg.getMessageText());
                                    String actionResult = myMsg.sentMessage();
                                    System.out.println(actionResult);
                                }
                                System.out.println("\nAll messages entered.");
                                System.out.println(Message.printMessages());
                                System.out.println("Total messages sent: " + Message.returnTotalMessages());
                                chatLoop = false;
                            }
                            else if(chatChoice.equals("2")) {
                                System.out.println(Message.printMessages());
                            }
                            else if(chatChoice.equals("3")) {
                                // Manage Stored Messages submenu
                                boolean manageLoop = true;
                                while(manageLoop) {
                                    System.out.println("\n MANAGE STORED MESSAGES ");
                                    System.out.println("a) Display sender & recipient of all stored messages");
                                    System.out.println("b) Display longest stored message");
                                    System.out.println("c) Search by message ID");
                                    System.out.println("d) Search all messages for a recipient");
                                    System.out.println("e) Delete a message by hash");
                                    System.out.println("f) Display full report");
                                    System.out.println("g) Back to QuickChat");
                                    System.out.print("Choice: ");
                                    String manageChoice = sc.nextLine();
                                    
                                    if(manageChoice.equals("a")) {
                                        Message.displayStoredMessagesSenderAndRecipient();
                                    } else if(manageChoice.equals("b")) {
                                        Message.displayLongestStoredMessage();
                                    } else if(manageChoice.equals("c")) {
                                        System.out.print("Enter message ID: ");
                                        String id = sc.nextLine();
                                        Message.searchByMessageID(id);
                                    } else if(manageChoice.equals("d")) {
                                        System.out.print("Enter recipient (full number): ");
                                        String recip = sc.nextLine();
                                        Message.searchByRecipient(recip);
                                    } else if(manageChoice.equals("e")) {
                                        System.out.print("Enter message hash: ");
                                        String hash = sc.nextLine();
                                        Message.deleteByMessageHash(hash);
                                        System.out.println("Stored messages refreshed after deletion.");
                                    } else if(manageChoice.equals("f")) {
                                        Message.displayStoredMessagesReport();
                                    } else if(manageChoice.equals("g")) {
                                        manageLoop = false;
                                    } else {
                                        System.out.println("Invalid option.");
                                    }
                                }
                            }
                            else if(chatChoice.equals("4")) {
                                System.out.println(Message.printMessages());
                                System.out.println("Total messages sent: " + Message.returnTotalMessages());
                                chatLoop = false;
                            }
                            else {
                                System.out.println("Enter 1,2,3 or 4.");
                            }
                        }
                    }
                }
            }
            else if(option == 3) {
                System.out.println("\nGoodbye!");
                exitProgram = true;
            }
            else {
                System.out.println("Invalid choice.");
            }
        }
        sc.close();
    }
}