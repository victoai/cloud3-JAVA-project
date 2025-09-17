//package gomokuNet.copy;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;

public class UserHandler extends Thread {
	// 네트워크 필드
	private Socket socket;
	private PrintWriter pw;
	private BufferedReader br;
	
	// 룸 관련 필드
	private Room room;
	private RoomManager roomManager;
	
	// 유저 필드
	private Player player;
	
	private volatile boolean running = true;   // 종료 플래그
	private volatile String data = null;   // 유저 입력 데이터
	
	public UserHandler() { }
	
	public UserHandler(Socket socket, RoomManager roomManager) {
		this.socket = socket;
		this.roomManager = roomManager;
		try {
			this.pw = new PrintWriter(new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()), 512));
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	public void userInit(String nickName) {
		send("========오 목 게 임========");
		
		player = new Player(nickName);
		room = roomManager.assignToRoom(player, this);
		
		if(room.getPlayerCnt() == 1) {
			send("상대 플레이어를 기다리는중...");
			send("종료 : /Exit");
		}
		else {
			send("게임 시작 대기중...");
			send("종료 : /Exit");
			// 방 인원수가 다 찼으니 room에서 방장에게 선택지 송신
	         room.broadcastHost("=========================");
	         room.broadcastHost("게임 시작 : /Play");
	         room.broadcastHost("종료 : /Exit");
	         room.broadcastHost("=========================");
		}
	}
	
	// 메시지 송신
	public void send(String outMsg) {
		pw.println(outMsg);
		pw.flush();
	}
	
	// 문자열 좌표 판단
	public boolean isPosition(String msg) {
		// 정규식으로 좌표 형식인지 판단	5g || 5 G || 5, g
		if(msg.matches("^[0-9a-c][a-l]$") || 
		   msg.matches("^[0-9A-C][A-L]$")) {
			return true;
		}
		else if(msg.matches("^[0-9a-c] [a-l]$") || 
				msg.matches("^[0-9A-C] [A-L]$")) {
			return true;
		}
		else if(msg.matches("^[0-9a-c], [a-l]$") || 
			    msg.matches("^[0-9A-C], [A-L]$")) {
			return true;
		}
		return false;
	}
	
	public void inputData(String d) {
		data = d;
		running = false;
	}

	@Override
	public void run() {
		
		try {
			br = new BufferedReader(new InputStreamReader(socket.getInputStream()), 512);
			// 첫 수신 메시지는 유저의 닉네임으로 고정
//			userInit(br.readLine());
			while(running) { }	// readLine대신 무한루프로 대기 구현
			userInit(data);
			running = true;
			
			while(true) {
				while(running) { }	// readLine대신 무한루프로 대기 구현
				running = true;
//				String inMsg = br.readLine();
				String inMsg = data;
				
				// 수신 문자열 판별 후 로직 실행
//				input.matches("^[A-C]$")
				if(inMsg.startsWith("/Exit")) {		// 종료 명령어를 입력
					// 유저 퇴장 처리
					roomManager.delUser(player, room);
					break;
				}
				else if(inMsg.startsWith("/Play")) {	// 시작 명령어를 입력
					if(room.isRoomReady())	// 방이 준비 됬다면
						room.startGame();
				}
				else if(isPosition(inMsg)) {	// 좌표 형식의 입력이 맞다면
					if(room.isPlaying()) {		// 게임 시작 체크
						String moveResult = null;
						// 유저가 입력한 좌표의 형식에 따라서 x좌표와 y좌표를 분리
						if(inMsg.contains(",")) // 좌표에 ,가 있는지 체크
							moveResult = room.inputXY(player, inMsg.split(", ")[0], inMsg.split(", ")[1]);
						else if(inMsg.contains(" "))
							moveResult = room.inputXY(player, inMsg.split(" ")[0], inMsg.split(" ")[1]);
						else
							moveResult = room.inputXY(player, inMsg.substring(0, 1), inMsg.substring(1));
						
						if(!moveResult.equalsIgnoreCase("CONTINUE") &&
						   !moveResult.equalsIgnoreCase("END") 		&&
						   !moveResult.equalsIgnoreCase("ERROR")) {
							send(moveResult);
						}
					}
					else {	// 게임이 시작된 상태가 아니면 채팅으로 처리
						room.broadcastAll(player.getName() + " >> " + inMsg);
					}
				}
				else {		// 명령어가 아니라는 뜻이니 채팅으로 처리
					room.broadcastAll(player.getName() + " >> " + inMsg);
				}
			}
			
		} catch (Exception e) {
			System.out.println(player.getName() + " disconnected");
			roomManager.delUser(player, room);
			try {
				if (br != null) br.close();
				if (pw != null) pw.close();
				if (socket != null) socket.close();
			} catch (Exception e2) {
				e2.printStackTrace();
			}
			e.printStackTrace();
		} finally {
			try {
				if (br != null) br.close();
				if (pw != null) pw.close();
				if (socket != null) socket.close();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}
	
	public Room getRoom() {
		return room;
	}
}

























