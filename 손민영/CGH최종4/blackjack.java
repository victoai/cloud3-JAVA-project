//package main2;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.*;

public class blackjack {
    private static final Map<String, List<String>> playerCards = new HashMap<>();
    private static final Map<String, List<String>> dealerCards = new HashMap<>();
    private static final Random rand = new Random();

    // 게임 참여
    public static void joinGame(String clientId) {
        Socket client = Players.getClient(clientId);
        if (client != null) {
            try {
                PrintWriter out = new PrintWriter(client.getOutputStream(), true);
                out.println("[블랙잭] 게임 참여 완료!");
                dealInitialCards(clientId, out);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // 초기 카드 지급
    private static void dealInitialCards(String clientId, PrintWriter out) {
        List<String> player = new ArrayList<>();
        List<String> dealer = new ArrayList<>();

        player.add(drawCard());
        player.add(drawCard());
        dealer.add(drawCard());
        dealer.add(drawCard());

        playerCards.put(clientId, player);
        dealerCards.put(clientId, dealer);

        out.println("[블랙잭] 당신의 카드: " + player);
        out.println("[블랙잭] 총합: " + sumCards(player));
        out.println("[블랙잭] 딜러의 첫 카드: " + dealer.get(0));
        out.println("[블랙잭] 히트(H) 또는 스탠드(S)를 입력하세요.");
    }

    // 히트: 사용자 카드 추가
    public static boolean playerHit(String clientId) {
        Socket client = Players.getClient(clientId);
        if (client != null) {
            try {
                PrintWriter out = new PrintWriter(client.getOutputStream(), true);
                List<String> cards = playerCards.get(clientId);
                String newCard = drawCard();
                cards.add(newCard);
                out.println("[블랙잭] 새 카드: " + newCard);
                out.println("[블랙잭] 총합: " + sumCards(cards));
                if (sumCards(cards) > 21) {
                    out.println("[블랙잭] 버스트! 당신의 패배입니다.");
                    playerCards.remove(clientId);
                    dealerCards.remove(clientId);
                    return true;
                } else {
                    out.println("[블랙잭] 히트(H) 또는 스탠드(S)를 입력하세요.");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    // 스탠드: 사용자 확정 후 딜러와 비교
    public static void playerStand(String clientId) {
        Socket client = Players.getClient(clientId);
        if (client != null) {
            try {
                PrintWriter out = new PrintWriter(client.getOutputStream(), true);
                out.println("[블랙잭] 당신은 스탠드를 선택했습니다. 더 이상 카드를 받지 않습니다.");
                out.println("[블랙잭] 당신의 최종 카드: " + playerCards.get(clientId));
                out.println("[블랙잭] 총합: " + sumCards(playerCards.get(clientId)));

                playDealerTurn(clientId, out);
                determineWinner(clientId, out);
                playerCards.remove(clientId);
                dealerCards.remove(clientId);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // 딜러 턴: 17 이상 될 때까지 카드 추가
    private static void playDealerTurn(String clientId, PrintWriter out) {
        List<String> dealer = dealerCards.get(clientId);
        out.println("[블랙잭] 딜러의 카드: " + dealer + " (총합: " + sumCards(dealer) + ")");
        while (sumCards(dealer) < 17) {
            String newCard = drawCard();
            dealer.add(newCard);
            out.println("[블랙잭] 딜러가 카드를 받았습니다: " + newCard);
            out.println("[블랙잭] 딜러 총합: " + sumCards(dealer));
        }
    }

    // 승패 결정
    private static void determineWinner(String clientId, PrintWriter out) {
        int playerSum = sumCards(playerCards.get(clientId));
        int dealerSum = sumCards(dealerCards.get(clientId));

        if (dealerSum > 21) {
            out.println("[블랙잭] 딜러 버스트! 당신의 승리입니다.");
        } else if (playerSum > dealerSum) {
            out.println("[블랙잭] 당신의 승리입니다! (" + playerSum + " vs " + dealerSum + ")");
        } else if (playerSum < dealerSum) {
            out.println("[블랙잭] 딜러의 승리입니다. (" + playerSum + " vs " + dealerSum + ")");
        } else {
            out.println("[블랙잭] 무승부입니다. (" + playerSum + " vs " + dealerSum + ")");
        }
    }

    // 카드 생성
    private static String drawCard() {
        String[] suits = {"♠","♥","♦","♣"};
        String[] ranks = {"A","2","3","4","5","6","7","8","9","10","J","Q","K"};
        return suits[rand.nextInt(4)] + ranks[rand.nextInt(13)];
    }

    // 카드 총합 계산
    private static int sumCards(List<String> cards) {
        int sum = 0;
        int aceCount = 0;
        for (String card : cards) {
            String rank = card.substring(1);
            switch (rank) {
                case "A": sum += 11; aceCount++; break;
                case "J": case "Q": case "K": sum += 10; break;
                default: sum += Integer.parseInt(rank); break;
            }
        }
        while (sum > 21 && aceCount > 0) {
            sum -= 10;
            aceCount--;
        }
        return sum;
    }
}
