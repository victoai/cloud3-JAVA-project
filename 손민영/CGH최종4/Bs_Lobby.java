//package battleship;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class Bs_Lobby {
	
	public Bs_Lobby() {}
	
	
	public void lobby(String clientId) {
		Socket client = Players.getClient(clientId);

		while(true) {
			try {
				Scanner sc = new Scanner(client.getInputStream());
				PrintWriter out = new PrintWriter(client.getOutputStream(), true);
				out.println("=====Battle Ship=====");
				out.println("1. 게임시작");
				out.println("2. 게임방법 설명");
				out.println("3. 게임종료");
				out.println("\n메뉴를 선택하세요.");
		
			
	            int select = sc.nextInt();
	            String test = sc.nextLine();
	            boolean stayInLobby = lobbySelect(select, test, out, sc);
	
	            if (!stayInLobby) {
	                break;
	            }
        } catch (IOException e) {
        	e.printStackTrace();
//            System.out.println("잘못된 입력입니다. 메뉴에 있는 번호를 입력해주세요.");
//            sc.next();
		}
	  }
	}
	
	public boolean lobbySelect(int select, String clientId, PrintWriter out, Scanner sc) {
			switch (select) {
			 	case 1:{
		            Bs_Game bs_Game = new Bs_Game(clientId,sc,out);
		            Bs_ViewField bs_ViewField =new Bs_ViewField(out);
		            out.println("lb1");
		            bs_ViewField.setNavyField();	//필드 출력
		            bs_ViewField.dispNavyField(out);   // 필드 출력
                    boolean ready = bs_Game.deployShip(sc);      //함선 배치 단계
                    out.println("lb2");
                    if(!ready) {
                    	return true;
                    }
                    bs_Game.startVsAI(sc,out);     //전투 단계 메소드
                    return true;
			 		}
		        case 2:
		            gameInfo(out);
		            return true;
		        case 3:
		            out.println("게임을 종료합니다.");
		            return false;
		        default:
		            out.println("선택할 수 없는 항목입니다.");
		            return true;
			}
	}
	
	
	private void gameInfo(PrintWriter out) {
			out.println("▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬\r\n"
					+ " Battle Ship \r\n"
					+ "▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬\r\n"
					+ "\r\n"
					+ "안녕, 사령관!   \r\n"
					+ "너의 임무는 바다에 숨어 있는 적의 전함을\r\n"
					+ "모두 찾아서 침몰시키는 거야! \r\n"
					+ "\r\n"
					+ " 게임판은 10칸 × 10칸 바다야.\r\n"
					+ " 네가 직접 전함들을 숨길 수 있어.\r\n"
					+ "   (길쭉한 배는 가로←→ 또는 세로↕로 놓을 수 있지!)\r\n"
					+ "\r\n"
					+ "네 전함들은 이렇게 있어:\r\n"
					+ " - 항공모함 (5칸짜리)■■■■■ \r\n"  
					+ " - 전함 (4칸짜리)  ■■■■\r\n" 
					+ " - 순양함 (3칸짜리) ■■■\r\n" 
					+ " - 잠수함 (3칸짜리) ■■■\r\n" 
					+ " - 구축함 (2칸짜리) ■■\r\n"
					+ "\r\n"
					+ "▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬\r\n"
					+ "\r\n"
					+ "게임은 이렇게 진행돼!  \r\n"
					+ "1. 먼저, 너랑 상대가 차례대로 전함을 숨겨.  \r\n"
					+ "2. 이제 차례대로 좌표를 골라서 “여기다! 쾅!” 하고 공격해!   \r\n"
					+ "   - 맞추면 “ HIT! ”   \r\n"
					+ "   - 빗나가면 “ MISS… ”  \r\n"
					+ "3. 누군가의 모든 전함이 다 침몰하면… 게임 끝! \r\n"
					+ "\r\n"
					+ "▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬\r\n"
					+ "\r\n"
					+ " 팁:\r\n"
					+ "- 함선을 모아서 두지 말고 흩어놓으면 찾기 어려워!\r\n"
					+ "- 집중해서 좌표를 기억하면 명중률이 쑥쑥 올라간다!\r\n"
					+ "\r\n"
					+ "그럼 준비됐지?  \r\n"
					+ "자, 바다 위 전투를 시작하자! "
					+ "\r\n"
					+ "\r\n");
	};
	
}
