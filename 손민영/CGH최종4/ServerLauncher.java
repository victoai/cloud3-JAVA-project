//package main2;


public class ServerLauncher {
    public static void main(String[] args) throws Exception {
        MainServer mainServer = new MainServer(2222);
        mainServer.start();

        System.out.println("서버 실행 완료! 클라이언트를 기다립니다...");
    }
}
