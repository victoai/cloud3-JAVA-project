package cgh;
import java.net.Socket;

public class Bs_Main {
	public static void run(String clientId) {
		Bs_Lobby lobby =new Bs_Lobby();
		lobby.lobby(clientId);
	}

}
