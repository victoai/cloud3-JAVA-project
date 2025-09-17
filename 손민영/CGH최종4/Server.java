//package gomokuNet.copy;

import java.net.ServerSocket;
import java.net.Socket;

public class Server {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		ServerSocket serverSocket = null;
		RoomManager roomManager = new RoomManager();
		
		try {
			serverSocket = new ServerSocket(9004);
			System.out.println("게임 서버 대기중--------");
			
			while(true) {
				Socket socket = serverSocket.accept();
				
				new UserHandler(socket, roomManager).start();
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

}
