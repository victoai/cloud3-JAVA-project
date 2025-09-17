package cgh;

import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;
import java.util.Random;

/**
 * BattleShip 게임의 핵심 로직 클래스.
 * - Phase1: 함선 배치 (수동 / 자동)
 * - Phase2: 전투 (플레이어 vs AI)
 * - Phase3: 결과 판정
 *
 * View(출력) → Bs_ViewField
 * Controller(입력/전략) → HumanController, SmartTargetAIController
 * Model(데이터) → Bs_Board, Bs_Ship
 */

public class Bs_Game {
	//----------------------------필드---------------------
	private Bs_Board bs_Board = new Bs_Board(10);    // 플레이어 보드
	private Bs_Board[] boards = { new Bs_Board(10), new Bs_Board(10) }; //플레이어, ai보드
	private String clientId;
	private Scanner sc;
	private PrintWriter out;
	
	private boolean shipDirection = true;         // true=가로, false=세로
	private final Random rndP = new Random(); //랜덤 객체 생성 
	
	
	private final java.util.List<String> battleLog = new ArrayList<>();//전투로그
	private final java.util.List<Set<Bs_Coord>> shotHist =
		    Arrays.asList(new HashSet<>(), new HashSet<>());//각 플레이어 사격 기록

	public Bs_Game(String clientId, Scanner sc, PrintWriter out ) {
		this.clientId = clientId;
		this.sc = sc;
		this.out = out;
	}
	// 입출력/뷰/컨트롤러
//	Socket client = Players.getClient(clientId);
//	Scanner sc = new Scanner(client.getInputStream());
//	PrintWriter out = new PrintWriter(client.getOutputStream(), true);
	
	Bs_ViewField bs_ViewField = new Bs_ViewField(bs_Board, out);
	String[][] navyField = bs_ViewField.getNavyField();
	
	Bs_Controller human = new HumanController("플레이어", sc, out);
	Bs_Controller ai    = new SmartTargetAIController("AI");
	


//===================================[Phase1 함선 배치 단계]=================================
		
	public boolean deployShip(Scanner sc) {
		out.println("\n"+"Phase 1 함선배치");
		out.println(
				"배를 배치해주세요"+"\n"+
				"🌟좌표 입력시 가로기준 가장 왼쪽, 세로기준 상단을 기준으로 배가 배치됩니다."
				+"\t"+"[R]를 입력하면 배의 뱡향을 전환할 수 있습니다."
				+"\t"+"배치완료시 [E]키를 눌러주세요");
		
		//전체 배 객체 생성.
		 Bs_Ship[] fleet = {
			        new Bs_Ship_Carrier(),     // 1 항공모함(5)
			        new Bs_Ship_battleShip(),  // 2 전함(4)
			        new Bs_Ship_cruiser(),     // 3 순양함(3)
			        new Bs_Ship_submarine(),   // 4 잠수함(3)
			        new Bs_Ship_destroyer()    // 5 구축함(2)
			    };
		 
		 
		// 각 함선(항공모함~구축함)의 배치 여부를 기록하는 배열
		// 인덱스 0~4가 각각 fleet[0]~fleet[4] 함선에 대응
		// 기본값 false = 미배치, true = 배치 완료
		 
	    boolean[] deployed = new boolean[fleet.length];
	    
	    // 메인 루프(메뉴 → 선택 → 배치)

	    //------------------------------------------------------------------------------
	    while (true) {
	        // 메뉴 출력 (배치된 것만 [배치완료] 표시)
    		out.println("[0번 전체 자동배치]"); //아래는 삼항 연산
	        out.println("[1번 항공모함] ■■■■■ " + (deployed[0] ? "[배치완료]" : ""));
	        out.println("[2번 전함]  ■■■■ " + (deployed[1] ? "[배치완료]" : ""));
	        out.println("[3번 순양함] ■■■ " + (deployed[2] ? "[배치완료]" : ""));
	        out.println("[4번 잠수함] ■■■ " + (deployed[3] ? "[배치완료]" : ""));
	        out.println("[5번 구축함] ■■ " + (deployed[4] ? "[배치완료]" : ""));
	        out.println("[6번 총함 배치완료(게임 시작)]");
	        out.println("[7번 메인 화면으로]");
	        out.print("메뉴 선택: ");
	        
	        
	        //배치 번호 입력 변수 
	        int inputDeployed;
	        
	      //---------------------예외처리--------------------------
	        //배치 목록 번호 입력 값 예외처리 
	        try { 
	        	inputDeployed = sc.nextInt(); 
	        	
	        	} 
	        catch (Exception e) {//int가 아닐경우
	        		sc.nextLine(); 
	        		out.println("숫자를 입력하세요."); 
	        		continue; 
	        	}
	        
	        //음수 값 처리
	        if (inputDeployed < 0) {
	            out.println("음수는 입력할 수 없습니다.");
	            continue; // 다시 메뉴로
	        }
	      //------------------------------------------------------	        
	        
	      //---------------------[0번 함선 자동배치]------------------
	        //함성 자동 배치
	        if (inputDeployed == 0) {
	            // 보드판 초기화
	        	bs_ViewField.resetBoardAndField(out);
	            // 함선 객체 초기화 
	            Arrays.fill(deployed, false); //모든 deployed를 false로 채움. [배치완료]=>"";

	            // 전체 자동 배치
	            if (autoPlaceAll(fleet, deployed)) {
	            	bs_ViewField.refreshField(out); // 한 번만 출력
	                out.println("자동 배치 완료.");
	            } else {
	                out.println("자동 배치 실패. 다시 시도하세요.");
	            }
	            continue;
	        }
	        
	        //---------------------[1~5번 함선 배치]----------------
	        if (inputDeployed >= 1 && inputDeployed <= 5) {
	            int index = inputDeployed - 1;
	            Bs_Ship bs_Ship = fleet[index];

	            boolean wasDeployed = deployed[index];
	            
	            // 기존 위치/방향 백업
	            int oldRow = bs_Ship.row;
	            int oldCol = bs_Ship.col;
	            boolean oldDir = bs_Ship.direction;


	            // 좌표 입력 루프 (R=방향전환, E=취소)
	            while (true) {
	                out.println("현재 방향: " + (shipDirection ? "가로 →" : "세로 ↓"));
	                out.println(bs_Ship.getShipName() + " (" + bs_Ship.getSize() + "칸) 배치 좌표 입력 (예: E5) / R=방향전환 / E=취소: ");
	                String input = sc.next().trim().toUpperCase();//trim공백제거, toUpperCase대문자로 변환
	                
	                
	                //--------------------좌표 입력-------------------

	                if ("R".equals(input)) { // 방향 토글
	                    shipDirection = !shipDirection;//true를 false로 false를 true로
	                    continue;
	                }
	                
	                if ("E".equals(input)) { // 취소
	                    if (wasDeployed) { 
	                        // 원위치 복구
	                    	bs_Ship.setPlacement(oldRow, oldCol, oldDir); //기존 위치, 방향 
	                        bs_Board.placeShip(bs_Ship); // 원래 기존자리로 원위치
	                        out.println("원위치로 복구했습니다.");
	                        bs_ViewField.refreshField(out);
	                    } else {
	                        out.println("배치 취소");// (미배치 상태였으므로 아무것도 하지 않음)
	                    }
	                    break; // 메뉴로 복귀
	                }
	                
	                int[] inputCoord = parseCoord(input);
	                if (inputCoord == null) {
	                    out.println("좌표 형식이 잘못되었습니다. 예: A1 ~ J10");
	                    continue;
	                }
	                
	                int row = inputCoord[0];
	                int col = inputCoord[1];
	                
	                //------------------------------------------------
	                //---------------------[함선 배치]------------------
	        
	                // 함선의 방향과 좌표를 bs_Ship의.setPlacement메소드에 전달
	                bs_Ship.setPlacement(row, col, shipDirection);
	                if (bs_Board.placeShip(bs_Ship)) {
	                	bs_ViewField.refreshField(out);     // 전체 리프레시(겹침/표시 꼬임 방지)
	                		
	                    out.println("\n"+bs_Ship.getShipName() + " 배치 완료!"+"\n");
	                    deployed[index] = true;
	                    break;              // 이 함선 완료 → 메뉴로
	                } else {
	                    out.println("배치 실패(경계/겹침/인접 위반). 다른 위치를 입력하세요.");
	                    // 실패 시 ship은 여전히 새 좌표를 들고 있지만 보드에 추가되지 않았음.
	                }
	                //----------------------[함선 재배치]-----------------
	                if (wasDeployed) {
		                // 재배치를 위해 보드에서 잠시 제거 후 화면 리프레시
		            	bs_Board.removeShip(bs_Ship);
		                out.println(bs_Ship.getShipName() + " 재배치 모드입니다. (R: 방향전환, E: 취소=원위치)");
		                bs_ViewField.refreshField(out);
		            } else {
		                out.println(bs_Ship.getShipName() + " 배치 모드입니다. (R: 방향전환, E: 취소)");
		            }
	            }
	           
 
	         //---------------------[6번 게임 시작]------------------    
	        }else if (inputDeployed == 6) {
	        	boolean allDeployed = true;
	            for (boolean dep : deployed) {
	                if (!dep) { 
	                	allDeployed = false; 
	                	break; 
	                	}
	            }
	            if (allDeployed) {
	                out.println("출격준비 완료! 잠시만 기다려주세요.");
	                return true; // Phase1 종료(로비로 복귀 or 다음 단계로 넘어가면 여기를 변경)
	            }else {
	            	out.println();
	                out.println("아직 배치되지 않은 함선이 있습니다.");
	                out.println();
	            }
			}else if (inputDeployed == 7) {
			    out.println("메인 화면으로 돌아갑니다.");
			    return false; // ← 루프 종료 (로비 복귀)
			}

	        
        }
    }
	
	
	
//========================================전함 자동 배치 관련 메소드 ======================================================================
	// 배 1척을 무작위로 배치
	private boolean randomPlaceShip(Bs_Board bs_Board, Bs_Ship bs_ship) {
	    final int bdSize = bs_Board.size();     // 10
	    final int limit = bdSize*bdSize;  // 시도 상한 (무한루프 방지)

	    for (int t = 0; t < limit; t++) {
	        // 방향 랜덤
	        boolean direction = rndP.nextBoolean(); // true=가로, false=세로
	        
	        int maxRow; 
	        int maxCol;
	        
	        //저장할 보드 사이즈 지정
	        if (direction) { // 가로 배치
	            maxRow = bdSize - 1;                   // 배치가능한 범위는 보드사이즈 행 끝 -1까지 
	            maxCol = bdSize - bs_ship.getSize();   // 열은 배 크기만큼 여유 있어야 함
	        } else { // 세로 배치
	            maxRow = bdSize - bs_ship.getSize();   // 행은 배 크기만큼 여유 있어야 함
	            maxCol = bdSize - 1;                   // 배치가능한 범위는 보드사이즈 열 끝 -1까지 
	        }
	       

	        int rowRange = maxRow + 1; //배의 시작 행 좌표가 가질 수 있는 랜덤 범위 크기
	        if (rowRange < 1) {
	        	rowRange = 1;   // 최소값
	        }
	        
	        int row = rndP.nextInt(rowRange);

	        int colRange = maxCol + 1; //배의 시작 열 좌표가 가질 수 있는 랜덤 범위 크기
	        if (colRange < 1) {
	        	colRange = 1;   // 최소값
	        }
	        
	        int col = rndP.nextInt(colRange);
	        
	        //위 처리를 통해 최종적으로 얻어낸 값을 배치시도.
	        bs_ship.setPlacement(row, col, direction);
	        if (bs_Board.placeShip(bs_ship)) {
	            return true; // 성공
	        }
	    }
	    return false; // 실패(공간 부족 등)
	}
	
	//전 함선 자동 배치 (아직 배치되지 않은 것만)
	private boolean autoPlaceAll(Bs_Ship[] fleet, boolean[] deployed) {
	    // 1. 전체 함선 순회
	    for (int i = 0; i < fleet.length; i++) {
	        Bs_Ship ship = fleet[i];
	        // 2. 이미 배치된 배는 건너뜀
	        if (deployed != null) {
	            if (deployed[i]) {
	                continue;
	            }
	        }
	        // 3. 재배치 모드일 경우 기존 위치에서 제거 시도
	            bs_Board.removeShip(ship);
	   
	        // 4. 랜덤 배치 시도
	        boolean placed = randomPlaceShip(bs_Board, ship);
	        if (!placed) {
	            out.println("자동 배치 실패: " + ship.getShipName());
	            return false;   // 하나라도 실패하면 전체 자동배치 실패 처리
	        }

	        // 5. 배치 성공 시 플래그 갱신
	        if (deployed != null) {
	            deployed[i] = true;
	        }
	    }

	    // 6. 모든 배 배치 성공
	    out.println("자동 배치 완료.");
	    return true;
	}
	
//=================================================================================
	

//==========================Phase2 전투 단계===========================
	
	// ================ AI와 대전 시작 ========================
    public void startVsAI(Scanner sc, PrintWriter out){
        // 1) 플레이어 보드(boards[0])는 Phase1에서 배치 완료된 bs_Board 그대로 사용
        boards[0] = bs_Board;

        // 2) AI 보드(boards[1]) 새로 만들고 자동배치
        boards[1] = new Bs_Board(10);
        Bs_Ship[] aiFleet = {
            new Bs_Ship_Carrier(),
            new Bs_Ship_battleShip(),
            new Bs_Ship_cruiser(),
            new Bs_Ship_submarine(),
            new Bs_Ship_destroyer()
        };
        if (!autoPlaceAllOnBoard(boards[1], aiFleet)) {
            out.println("AI 자동 배치 실패");
            return;
        }

        // 3) 전투 기록 초기화
        shotHist.get(0).clear();
        shotHist.get(1).clear();
        battleLog.clear();
        
        // 4) 내 필드 → 상대 필드(공격판) 출력
        bs_ViewField.printAttackField(0, boards, shotHist, out);    // 상대 필드(아직 사격 전이라 전부 ~)
        bs_ViewField.printDefenseField(0, boards, shotHist, out);   // 내 필드(내 함대 포함)

        // 5) 컨트롤러 준비 후 전투 시작
        human = new HumanController("플레이어", sc, out);
        ai    = new SmartTargetAIController("AI");
        int winner = battlePhase(human, ai, out);

        // 요청 포맷: “승자!플레이어!” / “승자!AI!”
        out.println("승자!" + (winner == 0 ? "플레이어" : "AI") + "!");
    }
    
  //------------------------------------------------

	// AI 전체 함선 자동 배치
	private boolean autoPlaceAllOnBoard(Bs_Board bs_Board, Bs_Ship[] bs_Ship) {
	    for (Bs_Ship ship : bs_Ship) {
	        if (!randomPlaceShip(bs_Board, ship)) {
	            return false; // 하나라도 실패하면 전체 실패
	        }
	    }
	    return true; // 전부 성공
	}
	
	//------------------------------------------------
	   
	public int battlePhase(Bs_Controller p1, Bs_Controller p2, PrintWriter out) {
	    out.println("\n=== Phase 2 전투 시작 ===");

	    // 선공 랜덤 결정
	    int turn;
	    if (rndP.nextBoolean()) {
	        turn = 0; // p1 선공
	    } else {
	        turn = 1; // p2 선공
	    }

	    if (turn == 0) {
	    	out.println("선공: " + p1.name());
	    } else {
	        out.println("선공: " + p2.name());
	    }

	    ShotResult lastResultP1 = null;
	    ShotResult lastResultP2 = null;

	    while (true) {
	        // 현재 공격자 선택
	        Bs_Controller atk;
	        if (turn == 0) {
	            atk = p1;
	        } else {
	            atk = p2;
	        }

	        int a = turn;       // 공격자 인덱스
	        int d = 1 - turn;   // 수비자 인덱스

	        // 현재 턴 뷰 제공
	        TurnView view;
	        if (turn == 0) {
	            view = new TurnView(shotHist.get(a), lastResultP1);
	        } else {
	            view = new TurnView(shotHist.get(a), lastResultP2);
	        }
	        Bs_Coord shot = atk.nextShot(view,out);

	        // 중복 체크
	        if (shotHist.get(a).contains(shot)) {
	            String msg = atk.name() + "가 이미 쏜 좌표(" + bs_ViewField.toLabel(shot) + ")입니다. 턴 유지, 다시 입력!";
	            bs_ViewField.printAndLog(msg, out);
	            continue;
	        }

	        // 사격 처리
	        ShotResult result = resolveShot(boards[d], shot.row, shot.col);

	        // 기록/피드백
	        shotHist.get(a).add(shot);
	        atk.onShotResult(result);

	        // P1(사람) 기준으로만 렌더링
	        bs_ViewField.printAttackField(0, boards, shotHist, out);
	        bs_ViewField.printDefenseField(0, boards, shotHist, out);
	        bs_ViewField.printShotLogLine(atk.name(), result, shot, out);

	        // 마지막 결과 캐시
	        if (turn == 0) {
	            lastResultP1 = result;
	        } else {
	            lastResultP2 = result;
	        }

	        // 승패 체크
	        if (allSunk(boards[d])) {
	            bs_ViewField.printAndLog("승리: " + atk.name(), out);
	            return a; // 0 또는 1 (승자 인덱스)
	        }

	        // 다음 턴
	        if (turn == 0) {
	            turn = 1;
	        } else {
	            turn = 0;
	        }
	    }
	}


	    // 사격 결과를 판정하여 적용
	    private ShotResult resolveShot(Bs_Board bs_Board, int row, int col){
	    	 // 1. 이미 이전에 맞춘 좌표인지 확인
	        //   - 특정 배의 wasHit()가 true라면 이미 맞은 칸이므로 REPEAT 반환
	        for (Bs_Ship bs_Ship : bs_Board.getShips()) {
	            if (bs_Ship.wasHit(row, col)) {
	                return new ShotResult(ShotResult.Type.REPEAT, row, col, null);
	            }
	        }

	        // 2. 실제 타격 판정
	        //   - 각 배에 대해 hit(row, col)을 시도
	        //   - 해당 좌표가 이 배에 속하면 true를 반환하며 HP를 감소시킴
	        for (Bs_Ship bs_Ship : bs_Board.getShips()) {
	            if (bs_Ship.hit(row, col)) {
	                // 2-1. 방금 맞춘 배가 격침되었는지 체크
	                if (bs_Ship.isSunk()) {
	                    return new ShotResult(ShotResult.Type.SUNK, row, col, bs_Ship.getShipName()); // 격침된 배 이름 전달);
	                }
	                // 2-2. 격침은 아니고 맞추기만 한 경우
	                return new ShotResult(ShotResult.Type.HIT, row, col, null);
	            }
	        }

	        // 3. 위 두 경우에 해당하지 않으면 빗나감 (MISS)
	        return new ShotResult(ShotResult.Type.MISS, row, col, null);
	    }
	    
	
	    private boolean allSunk(Bs_Board bs_Board){
	    		List<Bs_Ship> ships = bs_Board.getShips();
	        
	        if (ships.isEmpty()) {//배 객체가 비어있는 상태에서는 모두 침몰 판정 x.
	        	return false; // ← 안전장치
	        }
	        for (Bs_Ship bs_Ship : ships) {
		        	if (!bs_Ship.isSunk()) {
		        		return false;
		        	}
	        }
	        return true;
	    }

	    
	    
	  //===================================입력 String 변환 메소드============================================
		
		// 입력 받은 좌표 문자열을 두개의 int index로 반환
			private int[] parseCoord(String str) {
				
			    if (str == null || str.length() < 2) {
			    	return null;//
			    }
			    
			    str = str.trim().toUpperCase();//앞뒤 공백을 제거해서 리턴
			    
			    char colCh = str.charAt(0); //첫번째 문자열을 col에 저장
			    if (colCh < 'A' || colCh > 'J') {
			    	return null;
			    }
			    
			    int col = colCh - 'A'; // A=65. 만약 좌표 B(66)를 입력했다면 66-65=1. 로 int 1을 저장.
			    String num = str.substring(1); //두번째 문자열을 '잘라서'num에 저장
			    
			    int rowNum;
			    try { 
			    	rowNum = Integer.parseInt(num); 
			    	//'String'자료형 num을 integer api를 이용해 int 자료형으로 변환
			    } catch (Exception e) {
			    	return null; 
			    }
			    if (rowNum < 1 || rowNum > 10) 
			    	return null;
			    
			    return new int[]{rowNum - 1, col};//최종적으로 해당 좌표 값인 {int row,int col} 반환
			}
			
			
	//========================================================================================
	
}
