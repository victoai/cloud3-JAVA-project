//package gomokuNet.copy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class RoomManager {
	private int no = 0;	// 새로운 방을 생성할때의 방 번호
	private ArrayList<Room> rooms = new ArrayList<Room>();
	private Map<Player, UserHandler> playerHandlerMap = Collections.synchronizedMap(new HashMap<Player, UserHandler>());
	
	// 유저 삭제
	public int delUser(Player p, Room r) {
		r.outUser(p);
		
		// 해당 방의 유저 퇴장 메소드 실행 후 방의 유저 숫자가 0명이면 방을 삭제
		if(r.getPlayerCnt() == 0) {
			for(int i = 0; i < rooms.size(); i++) {
				if(r.getRoomNo() == rooms.get(i).getRoomNo()) {
					rooms.remove(r);
				}
			}
		}
		
		// 매핑 삭제
		playerHandlerMap.remove(p);
		
		return 0;
	}
	
	// 해당 플레이어의 매핑된 유저 핸들러 반환
	public UserHandler getHandler(Player p) {
        return playerHandlerMap.get(p);
    }
	
	public synchronized Room assignToRoom(Player p, UserHandler handler) {
		// 유저와 유저핸들러 매핑 (쓸 일이 있을까?)
		playerHandlerMap.put(p, handler);
		
        // 1. 인원이 2명 미만인 방 검색
        for (Room r : rooms) {
            if (r.getPlayerCnt() < 2) {
                r.addUser(p);
                return r;
            }
        }
        // 2. 없으면 새 방 생성
        Room newRoom = new Room(++no, this);
        newRoom.addUser(p);
        rooms.add(newRoom);
        return newRoom;
    }
}
