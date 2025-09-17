package cgh;

import java.io.PrintWriter;
import java.net.Socket;
import java.util.InputMismatchException;
import java.util.Random;
import java.util.Scanner;

public class com31{

    public static void run(String clientId  )  {
    	Socket client = Players.getClient(clientId);
    	
    	
    	try {
        	PrintWriter out = new PrintWriter(client.getOutputStream(), true);
        	Scanner in = new Scanner(client.getInputStream()); // 클라이언트 입력 스트림
        	 
	         int Number = 0;
	         int playerTurn; // 1: 사용자, 2: 컴퓨터
	         int maxPlayers = 2; // 플레이어는 사용자 1명, 컴퓨터 1명으로 고정
	         
	         // 게임 방법 설명
	         out.println("-----  31 게임 시작! -------");
	         out.println("규칙 : 1부터 31까지의 숫자를 순서대로 입력하다. 31을 말한 사람이 패");
	         out.println("단, 한번에 1개에서 최대 3개까지의 수를 입력할 수 있음");
	         out.println("첫번째 입력을 제외하고 두번째 입력부터 0 입력시 다음 플레이어에게 순서가 넘어감");
	         out.println();
	         
	         // 순서 랜덤으로 정하기
	         Random random = new Random();
	         int firstTurn = random.nextInt(2); // 0 또는 1
             
            if(firstTurn == 0) {
                playerTurn = 1;
                out.println("플레이어가 먼저 시작합니다!");
            } else {
                playerTurn = 2;
                out.println("컴퓨터가 먼저 시작합니다!");
            }
         
             while (Number < 31) {
                 out.println("\n[플레이어 " + (playerTurn == 1 ? "사용자" : "컴퓨터") + " 차례] 현재 숫자: " + Number);
             
                 if (playerTurn == 2) { // 컴퓨터 턴
                    int count = computerTurn(Number);
                
                    
                    for(int i = 0; i < count; i++) {
                        Number++;
                        out.println("말한 숫자: " + Number);
                    }
                 } else { // 사용자 턴
                     for(int i = 0; i < 3; i++) {
                        int expectedNumber = Number + 1;
                        int userNumber =   Integer.parseInt( in.nextLine().trim());
                        boolean isValidInput = false;
                         
                        while(!isValidInput) {
                             out.print("숫자를 입력하세요: ");
                             try {
                                 
                                 
                                 if (i > 0 && userNumber == 0) {
                                     out.println("턴을 넘깁니다.");
                                     i = 3; 
                                     isValidInput=true;
                                 } else if (userNumber == expectedNumber) {
                                     Number = userNumber;
                                     out.println("현재숫자: " + Number);
                                     isValidInput = true;
                                 } else {
                                     out.println("⚠️ 잘못된 숫자입니다. 순서에 맞는 숫자를 입력해야 합니다.");
                                     i--;
                                     break;
                                 }
                                 
                                }catch (InputMismatchException e) {
                                 out.println("⚠️ 잘못된 입력입니다. 숫자를 입력해주세요.");

                                }
                            }  
                      
                       
                         // 여기로 위치를 옮겨서 숫자를 입력할 때마다 게임 종료 조건을 확인합니다.
                         if (Number >= 31) {
                              out.println("\n플레이어 " + (playerTurn == 1 ? "사용자" : "컴퓨터") + "이(가) 31을 외쳤습니다. 게임 종료!");
                              out.println("패배자: " + (playerTurn == 1 ? "사용자" : "컴퓨터"));
                              out.println("승자: " + (playerTurn == 1 ? "컴퓨터" : "사용자"));
                             
                              return;
                         }
                         
                         if (i == 3) {
                             break;
                         }
                     }
                 }
                 
                 // 턴 변경
                 playerTurn = (playerTurn % maxPlayers) + 1;
                 
             }

    	}catch(Exception e) {
    		e.printStackTrace();
    	} 
    }
   
    // 컴퓨터 턴 로직(필승 전략)
    public static int computerTurn(int currentNumber) {
        int targetNum = 0;
        for(int i = 1; i <= 8; i++) {
            if (4 * i - 2 > currentNumber) {
                targetNum = 4 * i - 2;
                break;
            }
        }
        
        int count = targetNum - currentNumber;

        if (targetNum == 0 || count > 3 || count < 1) {
             Random random = new Random();
             return random.nextInt(3) + 1;
        }
        
        return count;
    } 
}
