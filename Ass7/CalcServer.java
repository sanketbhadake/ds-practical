package Ass7;

import java.io.*;
import java.net.*;

public class CalcServer {
    public static void main(String[] args) {
        try {
            ServerSocket server = new ServerSocket(5000);
            System.out.println("Server started... Waiting for client");

            Socket socket = server.accept();
            System.out.println("Client connected");

            DataInputStream in = new DataInputStream(socket.getInputStream());
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());

            double num1 = in.readDouble();
            double num2 = in.readDouble();
            char op = in.readChar();

            double result = 0;

            switch (op) {
                case '+': result = num1 + num2; break;
                case '-': result = num1 - num2; break;
                case '*': result = num1 * num2; break;
                case '/':
                    if (num2 != 0)
                        result = num1 / num2;
                    else {
                        out.writeUTF("Error: Division by zero");
                        socket.close();
                        return;  
                    }
                    break;
                default:
                    out.writeUTF("Invalid operator");
                    socket.close();
                    return;
            }

            out.writeUTF("Result = " + result);

            socket.close();
            server.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}