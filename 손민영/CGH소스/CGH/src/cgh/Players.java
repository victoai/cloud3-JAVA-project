package cgh;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


public class Players {
	
    private static final Map<String, Socket> clientSockets = new ConcurrentHashMap<>();
    private static final Map<String, String> nicknames = new ConcurrentHashMap<>();
    private static final List<String> waitingClients = new ArrayList<>();
    
    
    
    
    public synchronized static void addClient(String clientId, Socket socket, String nickname) {
        clientSockets.put(clientId, socket);
        nicknames.put(clientId, nickname);
        // 새로운 클라이언트가 접속했음을 알립니다.
        Players.class.notifyAll();
    }
    
    

    public static Socket getClient(String clientId) {
        return clientSockets.get(clientId);
    }

    public static String getNickname(String clientId) {
        return nicknames.get(clientId);
    }

    public static Map<String, Socket> getAllClients() {
        return clientSockets;
    }
    public static Collection<String> getAllNicknames() {
        return nicknames.values();
    }

    public static void removeClient(String clientId) {
        clientSockets.remove(clientId);
        nicknames.remove(clientId);
    }
    

    
    
  
    
 // 게임 대기열에 클라이언트를 추가합니다.
    public synchronized static void addClientToWaitingList(String clientId) {
        if (!waitingClients.contains(clientId)) {
            waitingClients.add(clientId);
        }
    }
    
    // 현재 대기 중인 클라이언트 수를 반환합니다.
    public synchronized static int getWaitingCount() {
        return waitingClients.size();
    }
    
    // 필요한 인원만큼 플레이어를 모아 반환하고, 대기열에서 제거합니다.
    public synchronized static List<String> getAndRemoveWaitingPlayers(int count) {
        List<String> gamePlayers = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            if (!waitingClients.isEmpty()) {
                gamePlayers.add(waitingClients.remove(0)); // 대기열의 첫 번째 플레이어를 가져옵니다.
            } else {
                // 대기열이 비었을 경우 예외 처리
                break;
            }
        }
        return gamePlayers;
    }
    
    
    
    
}
