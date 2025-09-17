//package gomokuNet.copy;

public class Board {
	private final int X_LENGTH = 12;
	private final int Y_LENGTH = 12;
	private char board[][] = new char[X_LENGTH][Y_LENGTH];// 12*12 바둑판 배열
	private int su = 0;
	private int total = X_LENGTH * Y_LENGTH;

	// ----------------------------------------------------초기 바둑판 양식 배열에 저장
    public Board() {
        for (int x = 0; x < 12; x++) {
            for (int y = 0; y < 12; y++) {
                if (x == 0 && y == 0)// 왼쪽 위 모서리막기
                    board[x][y] = '┌';
                else if (x == 11 && y == 11)// 오른쪽 아래 모서리막
                    board[x][y] = '┘';
                else if (x == 11 && y == 0)// 왼쪽 아래 모서리막기
                    board[x][y] = '└';
                else if (x == 0 && y == 11)// 오른쪽 위 모서리막기
                    board[x][y] = '┐';
                else if (x == 0)// 위에 막기
                    board[x][y] = '┬';
                else if (x == 11)// 아래 막기
                    board[x][y] = '┴';
                else if (y == 0)// 왼쪽 막기
                    board[x][y] = '├';
                else if (y == 11)// 오른쪽 막기
                    board[x][y] = '┤';
                else
                    board[x][y] = '┼';
            }
        }
	}
    
    // 바둑돌 두기
 	public char placeStone(int y, int x, char stone) {
//    public char placeStone(int x, int y, char stone) {
    	// 좌표가 보드를 벗어났는지 판단
    	if((x < 0 || x > X_LENGTH) || (y < 0 || y > Y_LENGTH))
    		return 'R';
    	
    	// 좌표가 비었는지 판단
 		if(board[x][y] == '●' || board[x][y] == '○')
 			return 'R';
 		board[x][y] = stone;
 		int cnt = 1;
 		
 		// 1. 현재 좌표를 기준으로 상하, 좌우, 양 대각으로 4방향을 검색
 		// 2. 지금 방향에서 현재 돌과 다음 돌이 같으면 cnt 개수 증가
 		// 3. 현재 돌과 다음 돌이 다르면 반대 방향으로 검색 시작
 		// 4. 반대 방향의 검색도 끝났는데도 cnt가 5가 안되면 cnt를 1로 초기화
 		// 5. 다음 방향으로 다시 탐색 진행(총 4개의 방향을 검색)
 		
 		// 무승부 검사
    	if(su < total)
    		su++;
    	else
    		return 'D';
 		
 		// 좌우 방향
 		// 왼쪽
 		for(int i = 1; i < 5; i++) {
 			if(x - i >= 0 && board[x - i][y] == stone)
 				cnt++;
 			else 
 				break;
 		}
 		// 오른쪽
 		for(int i = 1; i < 5; i++) {
 			if(x + i <= 11 && board[x + i][y] == stone)
 				cnt++;
 			else 
 				break;
 		}
 		if(cnt == 5) return stone;
 		else cnt = 1;
 		
 		// 상하 방향
 		// 위쪽
 		for(int i = 1; i < 5; i++) {
 			if(y - i >= 0 && board[x][y - i] == stone)
 				cnt++;
 			else 
 				break;
 		}
 		// 아래쪽
 		for(int i = 1; i < 5; i++) {
 			if(y + i <= 11 && board[x][y + i] == stone)
 				cnt++;
 			else 
 				break;
 		}
 		if(cnt == 5) return stone;
 		else cnt = 1;
 		
 		// 좌상 대각 방향
 		// 좌상
 		for(int i = 1; i < 5; i++) {
 			if(x - i >= 0 && y - i >= 0 && board[x - i][y - i] == stone)
 				cnt++;
 			else 
 				break;
 		}
 		// 우하
 		for(int i = 1; i < 5; i++) {
 			if(x + i <= 11 && y + i <= 11 && board[x + i][y + i] == stone)
 				cnt++;
 			else 
 				break;
 		}
 		if(cnt == 5) return stone;
 		else cnt = 1;
 		
 		// 우상 대각 방향
 		// 우상
 		for(int i = 1; i < 5; i++) {
 			if(x + i <= 11 && y - i >= 0 && board[x + i][y - i] == stone)
 				cnt++;
 			else 
 				break;
 		}
 		// 좌하
 		for(int i = 1; i < 5; i++) {
 			if(x - i >= 0 && y + i <= 11 && board[x - i][y + i] == stone)
 				cnt++;
 			else 
 				break;
 		}
 		if(cnt == 5) return stone;
 		else cnt = 1;
 		
 		return '~';
 	}
    
    public String dispBoard() {
    	String boardStr = "\n 123456789ABC";
    	for (int i = 0; i < 12; i++) {
//    		System.out.print((char)(65 + i));
    		boardStr += "\n" + (char)(65 + i);
            for (int j = 0; j < 12; j++) {
//                System.out.print(board[i][j]);
                boardStr += board[i][j];
            }
//            System.out.println();
        }
    	boardStr += "\n";
    	return boardStr;
    }
}
