//package main2;
import java.io.*;
import java.net.*;import java.util.ArrayList;
import java.util.List;

public class MainServer extends Thread {
    private ServerSocket serverSocket;
    private List<String> gamePlayers;
    RoomManager roomManager = new RoomManager();

    public MainServer(int port) throws IOException {
        serverSocket = new ServerSocket(port);
        System.out.println("MainServer 시작 (포트: " + port + ")");
    }

    @Override
    public void run() {
        try {
            while (true) {
                Socket client = serverSocket.accept();
                String clientId = "user" + client.getPort();
                
                new Thread(() -> handleClient(client, clientId)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleClient(Socket client, String clientId) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
             PrintWriter out = new PrintWriter(client.getOutputStream(), true)) {

            out.println("닉네임을 입력하세요:");
            String nickname = in.readLine();
            Players.addClient(clientId, client, nickname);

            out.println("환영합니다, " + nickname + "님!\n메뉴 선택를 선택해주세요\n 1. 블랙잭 | 2. 오목 | 3. 31게임 | 4. 배틀쉽 | 5. 회원조회 | 6. 종료");

            String line;
            while ((line = in.readLine()) != null) {
                switch (line.toUpperCase()) {
                    case "1": // 블랙잭
                        out.println("블랙잭 게임 접속 중...");
                        blackjack.joinGame(clientId);
                        
                        while ((line = in.readLine()) != null) {
                            if (line.equalsIgnoreCase("H")) {
                                boolean isBurst = blackjack.playerHit(clientId);
                                if(isBurst) { break; }
                            } else if (line.equalsIgnoreCase("S")) {
                                blackjack.playerStand(clientId);
                                break;
                            } else if(line.equalsIgnoreCase("exit")){
                            	break;
                            } else {
                                out.println("H 또는 S를 입력하세요. / exit입력시 게임 강제종료");
                            }
                        }
                        out.println("게임 종료. 메뉴로 돌아갑니다.");
                        out.println("메뉴 선택를 선택해주세요\n 1. 블랙잭 | 2. 오목 | 3. 31게임 | 4. 배틀쉽 | 5. 회원조회 | 6. 종료 ");
                        break;
                    case "2":
                    	out.println("오목 게임 접속 중...");
                    	UserHandler uh = new UserHandler(client, roomManager); 
                    	uh.start();
                    	uh.inputData(nickname);
                    	while ((line = in.readLine()) != null) {
                    		System.out.println(line);
                    		uh.inputData(line);
                    	}
                        out.println("게임 종료. 메뉴로 돌아갑니다.");
                        out.println("메뉴 선택를 선택해주세요\n 1. 블랙잭 | 2. 오목 | 3. 31게임 | 4. 배틀쉽 | 5. 회원조회 | 6. 종료 ");
                    	break;
                    case "3":
                        out.println("31 게임 모드를 선택해주세요.");
                        out.println("1. 1인용 (컴퓨터와 대결)");
                        out.println("2. 다인용 (2~4인)");
                        //out.print("선택: ");

                        try {
                            
//                           String subOption = in.readLine().trim();
                           String subOption = in.readLine();
                            if (subOption.equals("1")) {
                                // 1인용 게임은 기존 로직을 그대로 사용
                                out.println("1인용 31 게임을 시작합니다.");
                                com31.run(clientId);
                            } else if (subOption.equals("2")) {
                                out.println("선택:게임에 참여할 인원 수를 입력해주세요 (2-4명) ");
                                
                                int maxPlayers = Integer.parseInt(in.readLine().trim());
                                // 인원수가 2~4 인지 확인
                                if (maxPlayers < 2 || maxPlayers > 4) {
                                    out.println("잘못된 인원입니다. 게임이 취소됩니다.");
                                    break;
                                }
                                
                                out.println("게임에 참가했습니다. 다른 플레이어를 기다리는 중...");

                                //-----------------------------------------------------
                                // 대기 로직 시작
                                //-----------------------------------------------------
                                
                                
                                synchronized (Players.class) {
                                    // 현재 클라이언트를 대기열에 추가하고 필요한 인원이 모일 때까지 대기합니다.
                                    Players.addClientToWaitingList(clientId);
                                    
                                    while (Players.getWaitingCount() < maxPlayers) {
                                        try {
                                            Players.class.wait();
                                        } catch (InterruptedException e) {
                                            e.printStackTrace();
                                            out.println("대기 중 오류가 발생했습니다. 메뉴로 돌아갑니다.");
                                            return;
                                        }
                                    }
                                    
                                    // 인원이 모두 모이면 대기열에서 플레이어들을 가져옵니다.
                                    gamePlayers = Players.getAndRemoveWaitingPlayers(maxPlayers);
                                    
                                    // 다른 대기 중인 스레드가 있다면 깨웁니다.
                                    Players.class.notifyAll();
                                }
                                //-----------------------------------------------------
                                // 대기 로직 끝
                                //-----------------------------------------------------
                                
                                out.println("\n모든 플레이어가 모였습니다! 게임을 시작합니다.");
                                
                                // `In` 클래스를 인스턴스화하고 게임을 시작합니다.
                                In game = new In(gamePlayers);
                                game.com31_2();

                            } else {
                                out.println("잘못된 선택입니다. 메뉴로 돌아갑니다.");
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            out.println("잘못된 입력입니다. 메뉴로 돌아갑니다.");
                        }
                        
                        out.println("게임 종료. 메뉴로 돌아갑니다.");
                        out.println("메뉴 선택를 선택해주세요\n 1. 블랙잭 | 2. 오목 | 3. 31게임 | 4. 배틀쉽 | 5. 회원조회 | 6. 종료 ");
                        break;
                    case "4":
                    	out.println("배틀쉽 게임 접속 중...");
                    	Bs_Main.run(clientId);
                        out.println("게임 종료. 메뉴로 돌아갑니다.");
                        out.println("메뉴 선택를 선택해주세요\n 1. 블랙잭 | 2. 오목 | 3. 31게임 | 4. 배틀쉽 | 5. 회원조회 | 6. 종료 ");
                    	break;
                    case "5":
                    	out.println("현재 접속자 목록");
                    	for(String nickName : Players.getAllNicknames()) { out.println(nickName); }
                    	out.println("메뉴 선택를 선택해주세요\n 1. 블랙잭 | 2. 오목 | 3. 31게임 | 4. 배틀쉽 | 5. 회원조회 | 6. 종료 ");
                    	break;
                    case "6":
                        out.println("클라이언트를 종료합니다");
                        client.close();
                        Players.removeClient(clientId);
                        return;
                    default:
                        out.println("잘못된 선택입니다. 다시 메뉴 선택를 선택해주세요 \n 1. 블랙잭 | 2. 오목 | 3. 31게임 | 4. 배틀쉽 | 5. 회원조회 | 6. 종료\n");
                }
            }

        } catch (IOException e) {
            Players.removeClient(clientId);
            e.printStackTrace();
        }
    }
}
