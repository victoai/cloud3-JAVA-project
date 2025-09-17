package cgh;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


/**
 * Bs_Board배치 유효성 검사 + 배 등록/제거
 *
 * 보드 크기 관리
 * 경계/겹침/인접(대각 포함) 검사
 * 배 등록/제거
 *
 *배를 배치하기 전에 반드시 setPlacement(row, col, direction)로 배의 positions가 계산되어 있어야 한다.
 */

public class Bs_Board {
	
	//보드 한 변의 길이
    private final int boardSize;
    // 현재 보드에 놓인 모든 함선
    private final List<Bs_Ship> bs_ships = new ArrayList<>();

    public Bs_Board(int boardSize){
    	this.boardSize=boardSize; 
    	}

    public int size(){ 
    	return boardSize; 
    	}
    
    //현재 Ship List의 읽기 전용 뷰 제공
    public List<Bs_Ship> getShips(){
    	//수정 불가능한 읽기 전용 리스트.
    	return Collections.unmodifiableList(bs_ships); 
    	}

    //좌표가 보드 범위 안인지 범위 안이라면 True 밖이면 False
    public boolean inBounds(int row,int col){
    	return 0<=row && row<boardSize && 0<=col && col<boardSize; 
    	}

    // 선택한 좌표에 배가 있는지 체크.
    //향상된 for문으로 모든 배를 순회하며 선택한 좌표와 해당 배의 좌표가 일치할경우 true. 아니면 false
    private boolean hasShipAt(int row,int col){
        for (Bs_Ship bs_Ship : bs_ships) {
        	if (bs_Ship.occupies(row, col)) {
        	   return true;
        	}
        }
        return false;
    }

    // 모든 position이 보드 안에 있는 지 검사.
    public boolean fits(Bs_Ship bs_Ship){
        for (Bs_Coord bs_Coord: bs_Ship.getPositions()){
            if(!inBounds(bs_Coord.row, bs_Coord.col))
            return false;
        }
        return true;
    }

    // 겹침 검사: 새로 배치할 함선이 기존 함선과 겹치지 않는지 검사
    public boolean overlaps(Bs_Ship bs_Ship){
        for (Bs_Ship bs_ships: bs_ships){
            for (Bs_Coord bs_Coord: bs_Ship.getPositions()){
                if (bs_ships.occupies(bs_Coord.row,bs_Coord.col))
                	return true;
            }
        }
        return false;
    }

    
    //새 배 각 칸의 8방향(자기칸 포함) 중 기존 배가 있으면 실패(대각 포함 근접 금지)
    public boolean tooClose(Bs_Ship bs_Ship){
        for (Bs_Coord bs_Coord: bs_Ship.getPositions()){
            for (int dRow=-1; dRow<=1; dRow++){
                for (int dCol=-1; dCol<=1; dCol++){
                    int nRow=bs_Coord.row+dRow, nCol=bs_Coord.col+dCol;
                    if (!inBounds(nRow,nCol))
                    continue;
                    if (hasShipAt(nRow,nCol)) 
                    return true;
                }
            }
        }
        return false;
    }

   
    //배치 검사 : 위에서 생성한 검사 메서드 통과시 배치완료(함선 매서드 생성해서 배치)하고 true반환
    public boolean placeShip(Bs_Ship bs_Ship){
        if(!fits(bs_Ship)){
            return false;
        }
        if(overlaps(bs_Ship)){
            return false;
        }
        if(tooClose(bs_Ship)){
            return false;
        }
        bs_ships.add(bs_Ship);
        return true;
    }

    //배 제거 (배치 단계에서 배 제거시 사용)
    public void removeShip(Bs_Ship bs_Ship){ 
    	bs_ships.remove(bs_Ship); 
    	}
}

