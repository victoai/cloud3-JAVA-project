package cgh;

import java.util.HashSet;
import java.util.Set;

/*Battleship의 함선 정보 클래스
* - 좌표/방향/크기를 보유하고, 배치(setPlacement) 시 내부 좌표 배열(positions)을 재계산한다.
* - 피격(hit) 기록은 Set<Bs_Coord>로 관리하여 중복 피격을 방지.
* - equals/hashCode는 좌표가 아니라 개별 객체 정체성으로 사용(함선은 유일 객체).
*/

public class Bs_Ship {
	
	//함선의 위치/상태 정보 변수는 접근성을 위해 protected 제한자 사용.
	//함선 이름, 길이, 체력 
	protected String shipName;
	protected int size;
	protected int hp;
	
	//배의 시작 좌표
	protected int row; //세로(위->아래)
	protected int col; //가로(왼->오)
	protected boolean direction; //true=가로, false=세로
	
	private Bs_Coord[] positions;//배가 점유하는 모든 좌표(크기rl=size).setPlacement때 재계산
	
	
	//피격 좌표 기록 변수. Bs_Coord를 참조하는 Set레퍼런스를 사용.
	//해쉬셋 생성자 hits변수를 생성
	private final Set<Bs_Coord> hits = new HashSet<>();
	
	public Bs_Ship() {}

	public Bs_Ship(String shipName, int size) {
		this.shipName = shipName;
		this.size = size;
		this.hp=size;
	}
	
	public String getShipName() {
		return shipName; 
		}
	
    public int getSize() {
    	return size;
    	}
    
    public int getHp() {
    	return hp; 
    	}
	
	 /**
     * 배치/재배치.
     * row/col은 '배의 시작점'이며, direction이 가로면 오른쪽으로, 세로면 아래로 size칸 배치.
     * 배치 변경 시 전투 상태(hitSet, hp)를 초기화(재배치 후 전투 시작을 전제로 함).
     */

	public void setPlacement(int row, int col, boolean direction) {
		this.row = row;
		this.col = col;
		this.direction = direction;
		recomputePositions();
		
		// setPlacement 호출로 재배치시 전투 상태 초기화
		this.hp = size;
        this.hits.clear();
	}
	
    /**
     * 내부: size/방향/시작좌표로 positions 재계산.
     * 가로(true): (row, col) → (row, col+size-1)
     * 세로(false): (row, col) → (row+size-1, col)
     */
    
    private void recomputePositions() {
        positions = new Bs_Coord[size];
        for (int i = 0; i < size; i++) {
        	//삼항연산 사용 
            int r = row + (direction ? 0 : i); // direction이 true면 r= 0 false면 변수r=i. size만큼 세로++
            int c = col + (direction ? i : 0); // direction이 false면 c= i false면 변수c=0. size만큼 가로++
            positions[i] = new Bs_Coord(r, c);
        }
    }
	
    //배가 (row,col) 칸을 점유하는지 체크
	public boolean occupies(int row, int col) {
        if (positions == null) recomputePositions();
        for (Bs_Coord bs_Coord : positions) {
            if (bs_Coord.row == row && bs_Coord.col == col)
            	return true;
        }
        return false;
    }


	public Bs_Coord[] getPositions() {
		if (positions == null) {
			recomputePositions();
		}
        return positions;
	}
	
	
	 /**
     * 피격 처리.
     * - 점유하지 않는 칸이면 MISS(false).
     * - 이미 맞은 칸이면 상태 변화 없이 true(명중) 유지.
     * - 처음 맞은 칸이면 hp 1 감소 후 true.
     */
	public boolean hit(int row, int col) {
		 if (!occupies(row, col)) 
			 return false;     // MISS

	        Bs_Coord shot = new Bs_Coord(row, col);
	        if (hits.contains(shot)) 
	        	return true;      // 중복 피격: 변화 없음

	        hits.add(shot);                             // 처음 맞음
	        if (hp > 0) hp--;                           // HP 1 감소
	        return true;                                // HIT
	}
	
	// 재피격 여부 체크
    public boolean wasHit(int row, int col) {
        return hits.contains(new Bs_Coord(row, col));
    }
	
	// 배가 침몰했는지 여부
	 public boolean isSunk() {
	    return hp <= 0;
	}
}


//================각 배 객체====================


class Bs_Ship_Carrier extends Bs_Ship {
	public Bs_Ship_Carrier() {
		super("항공모함",5);
	}
	
}

class Bs_Ship_battleShip extends Bs_Ship {
	public Bs_Ship_battleShip() {
		super("전함",4);
	}
	
}

class Bs_Ship_cruiser extends Bs_Ship {
	public Bs_Ship_cruiser() {
		super("순양함",3);
	}
	
}

class Bs_Ship_submarine extends Bs_Ship {
	public Bs_Ship_submarine() {
		super("잠수함",3);
	}
	
}

class Bs_Ship_destroyer extends Bs_Ship {
	public Bs_Ship_destroyer() {
		super("구축함",2);
	}
	
}

