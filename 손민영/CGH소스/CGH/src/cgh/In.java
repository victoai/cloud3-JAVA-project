package cgh;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.ConcurrentHashMap;


public class In {

	// 게임에 참여할 모든 클라이언트의 ID 목록
	private List<String> playerIds;
	
	// 클아이언트 ID와 해당 클라이언트의 PrintWriter를 연결하는 맴
	private Map<String, PrintWriter> clientWriters = new ConcurrentHashMap<>();
	
	public In(List<String> playerIds) {
		this.playerIds = playerIds;
		for(String id : playerIds) {
			try {
				//Players 클래스에서 ID로 소켓을 가져와서 PrintWriter를 생성
				Socket client = Players.getClient(id);
				clientWriters.put(id, new PrintWriter(client.getOutputStream(),true ));
				
				
			}catch(Exception e) {
				e.printStackTrace();
			}						
		}		
	}
	


	// 이 메서드를 호출하면 게임이 시작됩니다.
	public void com31_2() {
	    int Number = 0;
	    int maxPlayers = playerIds.size();
	    int currentPlayerIndex = 0;

	 // 게임 방법 설명



	    broadcastMessage("-----  31 게임 시작! -------");
	    broadcastMessage("규칙 : 1부터 31까지의 숫자를 순서대로 입력. 31을 말한 사람이 패.");
	    broadcastMessage("반드시 현재 숫자 다음 숫자만 입력 가능함. ");
	    broadcastMessage("한 번 입력시 한개의 숫자만 입력 가능하고 한 턴에 1개에서 최대 3개까지의 수를 입력할 수 있음"); 
	    broadcastMessage("입력은 무조건 한개 이상 입력해야 다음 플레이어로 넘어감");
	    broadcastMessage("첫번째 입력을 제외하고 두번째 입력부터 0 입력시 다음 플레이어에게 순서가 넘어감");
	    

	    try {
	        while (Number < 31) {
	            String currentClientId = playerIds.get(currentPlayerIndex);
	            Socket currentClient = Players.getClient(currentClientId);
	            PrintWriter currentPlayerOut = clientWriters.get(currentClientId);
	            Scanner currentPlayerIn = new Scanner(currentClient.getInputStream());

	            currentPlayerOut.println("\n[플레이어 " + (currentPlayerIndex + 1) + " 차례] 현재 숫자: " + Number);

	            int numbersCalledThisTurn = 0;
	            while (numbersCalledThisTurn < 3) {
	                currentPlayerOut.print("숫자를 입력하세요: ");
	                String inputLine = currentPlayerIn.nextLine().trim();

	                if (inputLine.isEmpty()) {
	                    currentPlayerOut.println("⚠️ 입력이 없습니다. 다시 입력해주세요.");
	                    continue;
	                }

	                int userNumber;
	                
	                try {
	                    userNumber = Integer.parseInt(inputLine);
	                } catch (NumberFormatException e) {
	                    currentPlayerOut.println("⚠️ 잘못된 입력입니다. 숫자를 입력해주세요.");
	                    continue;
	                }

	                if (numbersCalledThisTurn > 0 && userNumber == 0) {
	                    broadcastMessage("플레이어 " + (currentPlayerIndex + 1) + "이(가) 턴을 넘겼습니다.");
	                    break;
	                }

	                if (userNumber == Number + 1) {
	                    Number = userNumber;
	                    broadcastMessage("플레이어 " + (currentPlayerIndex + 1) + "이(가) " + Number + "을(를) 말했습니다.");
	                    numbersCalledThisTurn++;
	                    if (Number >= 31) {
	                        break;
	                    }
	                } else {
	                    currentPlayerOut.println("⚠️ 잘못된 숫자입니다. 순서에 맞는 숫자를 입력해야 합니다." + " 현재 숫자: " + Number);
	                }
	            }

	            if (Number >= 31) {
	                broadcastMessage("\n플레이어 " + (currentPlayerIndex + 1) + "이(가) 31을 외쳤습니다. 게임 종료!");
	                broadcastMessage("패배자: 플레이어 " + (currentPlayerIndex + 1));
	                String winners = "";
	                for(int i = 0; i < maxPlayers; i++) {
	                    if(i != currentPlayerIndex) {
	                        winners += "플레이어 " + (i + 1) + " ";
	                    }
	                }
	                broadcastMessage("승자: " + winners.trim());
	                return;
	            }

	            currentPlayerIndex = (currentPlayerIndex + 1) % maxPlayers;
	        }
	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	}

	private void broadcastMessage(String message) {
	    for (PrintWriter writer : clientWriters.values()) {
	        writer.println(message);
	    }
	}

}
