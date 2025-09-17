package cgh;
import java.util.Objects;

//객체별 row, col를 한 공간에서 사용하기 위해 주소값을 사용하는 Set, Map을 사용.
//이를 위해 equals, hashCode Object로 오버라이딩 하여 재선언한 클래스


// Battleship 게임 좌표 클래스
// row, col(0부터 시작) 값을 가지는 상수
// 보드 내 위치를 나타낼 때 사용
// equals/hashCode를 구현해 Set, Map 등에 Key로 안전하게 활용
public class Bs_Coord {
	
	  public final int row; //행 번호 (0~N-1, 위→아래 방향)
	  public final int col; //열 번호 (0~N-1, 왼쪽→오른쪽 방향)
	  
	    public Bs_Coord(int row, int col){ 
	    	this.row=row; this.col=col; 
	    	}
	    
	    @Override //컬렉션 사용을 위해 Object 자료형으로 오버라이딩
	    public boolean equals(Object object){ 
	        if(this==object) 
	        	return true;
	        
	        //변수 object가 Bs_Coord를 상속 받지 !않을 경우 false
	        if(!(object instanceof Bs_Coord))
	        	return false;
	        Bs_Coord bs_Coord=(Bs_Coord)object; 
	        return row==bs_Coord.row && col==bs_Coord.col;
	    }
	    
	    @Override 
	    public int hashCode(){
	    	return Objects.hash(row,col); 
	    	}
}

/*
 . row, col로 좌표 표현
Battleship 보드에서 좌표는 (row, col).
변수 두 개로 관리할 수도 있지만 매번 비교할 때 row == ? && col == ? 같은 중복 코드가 필요.
그래서 Bs_Coord라는 클래스로 묶어서 하나의 객체로 표현.

Map,Set등 좌표를 키 값으로 쓸 수 있으면 깔끔
자바 컬렉션(HashMap, HashSet)은 내부적으로 hashCode()로 버킷 선택,
같은 해시 버킷 안에서는 equals()로 최종 동등성 판별

따라서 equals와 hashCode를 좌표 값 기반으로 재정의하지 않으면,
같은 좌표(3,5)인데 다른 객체라서 중복으로 취급될 수 있음.
 
 */
