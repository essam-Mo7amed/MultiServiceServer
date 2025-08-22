import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private Socket socket;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    private void showMenu(PrintWriter out) {
        out.println("Choose a service:");
        out.println("1) Validate Email");
        out.println("2) Get Current Time");
        out.println("3) Reverse a String");
        out.println("4) Check Palindrome");
        out.println("0) Exit");
        out.print("Your choice: ");
    }

    private void handleRequest(String choice, BufferedReader in, PrintWriter out) throws IOException {
        switch (choice) {
            case "1":
                out.print("Enter email: ");
                String email = in.readLine();
                if (email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                    out.println("Valid email ✔");
                } else {
                    out.println("Invalid email ✘");
                }
                break;

            case "2":
                out.println("Current time: " + java.time.LocalTime.now());
                break;

            case "3":
                out.print("Enter string: ");
                String str = in.readLine();
                out.println("Reversed: " + new StringBuilder(str).reverse());
                break;

            case "4": // Palindrome
                out.print("Enter word or sentence: ");
                String text = in.readLine().replaceAll("\\s+", "").toLowerCase();
                String reversed = new StringBuilder(text).reverse().toString();
                if (text.equals(reversed)) {
                    out.println("Yes, it's a palindrome! 🚀");
                } else {
                    out.println("No, it's not a palindrome.");
                }
                break;

            case "0":
                out.println("Goodbye!");
                break;

            default:
                out.println("Invalid choice, try again.");
        }
    }

    @Override
    public void run() {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            String choice = "";
            while (!choice.equals("0")) {
                showMenu(out);
                choice = in.readLine();
                handleRequest(choice, in, out);
            }
            socket.close();
            System.out.println("Client disconnected.");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
