//package gomokuNet.copy;

public class GomokuGame {
	private Player currTurn;	// 현재 턴
	private Board board;
	
	public GomokuGame() {
		board = new Board();
	}
	
	public String handleMove(Player player, String x, String y) {
		// 현재 턴인 유저가 맞다면
		if(!(player.getId() == currTurn.getId())) {
			return "NOT";
		}
		else {
			int xPosition = checkValidationX(x);
	        int yPosition = checkValidationY(y);
	        
	        // 좌표가 보드를 벗어났는지 판단
	        if(xPosition == -1 || yPosition == -1)
	        	return "ERR_POSITION";
	        
			char result = board.placeStone(xPosition, yPosition, currTurn.getStone());
			
			switch(result) {
			case 'R':
				return "ERR_POSITION";
			case '●': case '○':	// 승부가 났다면
				return String.valueOf(currTurn.getId());
			case 'D':
				return "DRAW";
			default:	// 승부가 나지 않음
				return "CONTINUE";
			}
		}
	}
	
	public String getBoard() {
		return board.dispBoard();
	}
	
	public int checkValidationY(String y) {
		if (y.matches("^[A-L]$")) {			// A - L
            return (int)y.charAt(0) - 65;
        }
		else if (y.matches("^[a-l]$")) {	// a - l
            return (int)y.charAt(0) - 97;
        }
		else {
			return -1;
        }
	}
	
	public int checkValidationX(String x) {
		if (x.matches("^[A-C]$")) {			// A B C
            return (int)x.charAt(0) - 56;
        }
		else if (x.matches("^[a-c]$")) {	// a b c
            return (int)x.charAt(0) - 88;
        }
		else if (x.matches("^[0-9]$")) {	// 0 ~ 9
            return Integer.parseInt(x) - 1;
        }
		else {
            return -1;
        }
	}

	public Player getCurrTurn() {
		return currTurn;
	}

	public void setCurrTurn(Player currTurn) {
		this.currTurn = currTurn;
	}
}
