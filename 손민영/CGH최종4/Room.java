//package gomokuNet.copy;

import java.util.ArrayList;

public class Room {
	// 방 정보 필드
	private int roomNo;
	
	private boolean isRoomReady;
	private boolean isPlaying;
	
	private RoomManager manager;

	// 도메인(유저, 게임) 정보 필드
	private ArrayList<Player> playerList = new ArrayList<Player>();
	GomokuGame game = null;
	
	public Room() { }
	
	// 방 번호와 방의 유저 수를 초기화하는 생성자
	public Room(int no, RoomManager manager) {
		this.roomNo = no;
		this.manager = manager;
		this.isRoomReady = false;
		this.isPlaying = false;
	}
	
	// 방에 유저를 추가
	public void addUser(Player player) {
		playerList.add(player);
		if(playerList.size() == 1) {
			player.setStone('●');
		}
		else if(playerList.size() == 2) {
			player.setStone('○');
			isRoomReady = true;
		}
		
		broadcastAll(player.getName() + "님이 입장하셨습니다.");
	}
	
	// 유저가 퇴장했을때
	public void outUser(Player player) {
		isRoomReady = false;
		
		broadcastAll(player.getName() + "님이 퇴장하셨습니다.");
		for(Player p : playerList) {
			if(p.getId() != player.getId()) {	// 남은 유저는
				UserHandler uh = manager.getHandler(p);
				
				if(isPlaying) {		// 게임 중이라면
					game = null;
					isPlaying = false;
					
					// 게임 승리 메시지
					uh.send("축하드립니다! 승리하셨습니다!");
					uh.send("종료 : /Exit");
				}
				else {
					uh.send("상대 플레이어를 기다리는중...");
					uh.send("종료 : /Exit");
				}
				p.setStone('●');
			}
		}
		
		playerList.remove(player);
	}
	
	// 게임 시작
	public void startGame() {
		game = new GomokuGame();
		isPlaying = true;
		
		// 전체 유저에게 broadcastAll
		broadcastAll("GAME START!");
		
		// 전체 유저에게 보드판을 다시 broadcastAll
		broadcastAll(game.getBoard());
		
		// 흑돌을 현재 턴으로 지정
		for(Player p : playerList) {
			if(p.getStone() == '●') {
				game.setCurrTurn(p);
				UserHandler uh = manager.getHandler(p);
				uh.send("당신의 차례입니다. 좌표를 입력하세요 ex) 5h || 5 H || 5, h");
			}
		}
	}
	
	// 유저핸들러 스레드에서 동시에 접근할 수 있으니 synchronized
	public synchronized void broadcastAll(String outMsg) {
		for(Player p : playerList) {
			UserHandler uh = manager.getHandler(p);
			uh.send(outMsg);
		}
	}
	
	// 방장에게 메시지 전달
	public void broadcastHost(String outMsg) {
		for(Player p : playerList) {
			if(p.getStone() == '●') {
				// 게임 승리 메시지
				UserHandler uh = manager.getHandler(p);
				uh.send(outMsg);
			}
		}
	}
	
	public String inputXY(Player player, String x, String y) {
		String moveResult = game.handleMove(player, x, y);
		
		if(moveResult.equalsIgnoreCase("NOT")) {	// 본인 차례가 아닌 사람이라면
			// 당신의 차례가 아닙니다 보내기
			return "당신의 차례가 아닙니다";
		}
		else if(moveResult.equalsIgnoreCase("ERR_POSITION")) {	// 좌표가 어긋났다면
			return "좌표가 잘못 되었습니다.";
		}
		else if(moveResult.equalsIgnoreCase("CONTINUE")) {	// 결과가 나지 않았다면
			////////////////
			//  보드판 출력  // broadcastAll
			////////////////
			broadcastAll(game.getBoard());
			for(Player p : playerList) {
				if(p.getId() != player.getId()) {
					game.setCurrTurn(p);	//턴을 다른 유저에게 변경
					
					// 상대 유저에게 좌표 입력을 안내
					UserHandler uh = manager.getHandler(p);
					uh.send("당신의 차례입니다. 좌표를 입력하세요 ex) 5h || 5 H || 5, h");
					
					return "CONTINUE";
				}
			}
		}
		else if(moveResult.equalsIgnoreCase("DRAW")) {	// 무승부라면
			////////////////
			//  보드판 출력  // broadcastAll
			////////////////
			broadcastAll(game.getBoard());
			// 전체 플레이어들에게 무승부 메시지 보내기
			broadcastAll("무승부 입니다!");
			
			isPlaying = false;
			return "END";
		}
		else {	// 승부가 났다면
			////////////////
			//  보드판 출력  // broadcastAll
			////////////////
			broadcastAll(game.getBoard());
			for(Player p : playerList) {
				UserHandler uh = manager.getHandler(p);
				if(p.getId() == Integer.parseInt(moveResult)) { 
					// 게임 승리 메시지
					uh.send("축하드립니다! 승리하셨습니다!");
				}
				else {
					// 게임 패배 메시지
					uh.send("안타깝군요! 패배하셨습니다!");
				}
				
				if(p.getStone() == '●') {
					uh.send("게임 시작 : /Play");
				}
				else {
					uh.send("게임 시작 대기중...");
				}
				
				uh.send("종료 : /Exit");
			}
			isPlaying = false;
			return "END";
		}
		
		isPlaying = false;
		return "ERROR";
	}
	
	

	// getter/setter
	public int getRoomNo() {
		return roomNo;
	}

	public void setRoomNo(int roomNo) {
		this.roomNo = roomNo;
	}

	public int getPlayerCnt() {
		return playerList.size();
	}
	public boolean isRoomReady() {
		return isRoomReady;
	}

	public void setRoomReady(boolean isRoomReady) {
		this.isRoomReady = isRoomReady;
	}
	
	public boolean isPlaying() {
		return isPlaying;
	}

	public void setPlaying(boolean isPlaying) {
		this.isPlaying = isPlaying;
	}

	public GomokuGame getGame() {
		return game;
	}
}
