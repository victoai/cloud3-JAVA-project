//package main2;

import java.io.*;
import java.net.*;
import java.util.Scanner;


public class Client {
    public static void main(String[] args) {
        try {
            Socket socket = new Socket("192.168.100.147", 2222);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            Scanner sc = new Scanner(System.in);
            
            new Thread( new Runnable() {

				@Override
				public void run() {
					// TODO Auto-generated method stub
					 try {
		                    String line;
		                    while ((line = in.readLine()) != null) {
		                        System.out.println(line);
		                    }
		                    System.exit(0);
		                } catch (IOException e) {
		                    e.printStackTrace();
		                    System.exit(0);
		                }
					
				}}).start();
            

            // 클라이언트 입력 전송
            while (true) {
                String input = sc.nextLine();
                out.println(input);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
