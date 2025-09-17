package cgh;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Set;
import java.util.List;

/**
 * ==========================
 *  View / 출력 전담 클래스
 * ==========================
 * - navyField : 출력용 11x11 문자열 필드
 * - bs_Board  : 참조할 보드 객체
 * - shotHist  : 각 플레이어의 공격 기록
 * - battleLog : 전투 로그
 */
public class Bs_ViewField {
    // ================= [필드] =================
    protected String[][] navyField;   // 화면 출력용 2D 배열
    private Bs_Board bs_Board;        // 참조 대상 보드
    private List<Set<Bs_Coord>> shotHist; // 공격 기록 (플레이어별)
    private List<String> battleLog = new ArrayList<>();   // 전투 로그 기록
    private PrintWriter out;
    
    // ================= [생성자] =================
    public Bs_ViewField(PrintWriter out) {
    	this.out = out;
        setNavyField();  // 초기화
    }
    public Bs_ViewField(Bs_Board bs_Board, PrintWriter out) {
        this.bs_Board = bs_Board;
        this.out = out;
        setNavyField();  // 초기화
    }
    
    // navyField getter
    public String[][] getNavyField() {
        return navyField;
    }
    
    // 좌표를 A1, B3 등 라벨로 변환
    public String toLabel(Bs_Coord p) {
        return "" + (char)('A' + p.col) + (p.row + 1);
    }
    
    
    // ================= [출력 메소드] =================
    
    /** 필드 전체 출력 */
    public void dispNavyField(PrintWriter out) {
        for (int i = 0; i < navyField.length; i++) {
            for (int j = 0; j < navyField[i].length; j++) {
            	out.print(navyField[i][j]);
            }
            out.println(); // 줄바꿈
        }
    }
    
    /** 출력용 바다 배열 초기화 (~ 물결) */
    public void setNavyField() {
        this.navyField = new String[11][11];
        navyField[0][10] = " ";
        for (int i = 0; i < navyField.length - 1; i++) {
            navyField[0][i] = " " + String.format("%-2s", (char)('A' + i));
        }
        for (int i = 1; i < navyField.length; i++) {
            navyField[i][10] = " " + String.format("%-2s", i);
        }
        for (int i = 1; i < navyField.length; i++) {
            for (int j = 0; j < navyField[i].length - 1; j++) {
                navyField[i][j] = " ~ ";
            }
        }
    }
    
    
    // ================= [보드 리프레시/배치 출력] =================
    
    /** 바다 초기화 후, 보드에 배 다시 그리기 */
    public void refreshField(PrintWriter out) {
        for (int i = 1; i < navyField.length; i++) {
            for (int j = 0; j < navyField[i].length - 1; j++) {
                navyField[i][j] = " ~ ";
            }
        }
        for (Bs_Ship bs_Ship : bs_Board.getShips()) {
            fieldDepShip(bs_Ship);
        }
        dispNavyField(out);
    }
    
    /** 배의 모양(■)을 사이즈만큼 반환 */
    public String[] shipShape(Bs_Ship bs_Ship) {
        String[] shipShape = new String[bs_Ship.getSize()];
        Arrays.setAll(shipShape, i -> " ■ ");
        return shipShape;
    }
    
    /** 배치된 배를 navyField에 그려줌 */
    public void fieldDepShip(Bs_Ship bs_Ship) {
        Bs_Coord[] pos = bs_Ship.getPositions();
        String[] spr  = shipShape(bs_Ship);
        for (int i = 0; i < pos.length; i++) {
            Bs_Coord p = pos[i];
            navyField[p.row + 1][p.col] = spr[i];
        }
    }
    
    /** 보드와 출력 필드를 모두 리셋 */
    public void resetBoardAndField(PrintWriter out) {
        ArrayList<Bs_Ship> copy = new ArrayList<>(bs_Board.getShips());
        for (Bs_Ship bs_Ship : copy) {
            bs_Board.removeShip(bs_Ship);
        }
        for (int i = 1; i < navyField.length; i++) {
            for (int j = 0; j < navyField[i].length - 1; j++) {
                navyField[i][j] = " ~ ";
            }
        }
        dispNavyField(out);
    }
    
    
    // ================= [전투 로그 / 필드 출력] =================
    
    /** 공격 로그 1줄 출력 */
    public void printShotLogLine(String attackerName, ShotResult r, Bs_Coord shot, PrintWriter out) {
        String msg;
        switch(r.type){
            case HIT  -> msg = attackerName + " HIT! (" + toLabel(shot) + ")";
            case MISS -> msg = attackerName + " MISS… (" + toLabel(shot) + ")";
            case SUNK -> msg = attackerName + " 가 [" + r.sunkShipName + "] 격침! (" + toLabel(shot) + ")";
            default   -> msg = attackerName + "가 이미 맞춘 칸 재공격 (" + toLabel(shot) + ")";
        }
        out.println();
        out.println(msg);
        battleLog.add(msg);
        out.println();
    }
    
    /** 라벨 붙은 기본 필드 생성 */
    public String[][] makeLabeledField() {
        String[][] f = new String[11][11];
        f[0][10] = " ";
        for (int i = 0; i < 10; i++) f[0][i]  = " " + String.format("%-2s",(char)('A' + i));
        for (int i = 1; i <= 10; i++) f[i][10] = " " + String.format("%-2s",i);
        for (int i = 1; i <= 10; i++) 
            for (int j = 0; j < 10; j++) 
                f[i][j] = " ~ ";
        return f;
    }
    
    /** 필드 출력 (제목 포함) */
    public void printField(String title, String[][] f, PrintWriter out) {
        out.println("\n[" + title + "]");
        for (int i = 0; i < f.length; i++) {
            for (int j = 0; j < f[i].length; j++) out.print(f[i][j]);
            out.println();
        }
    }
    
    /** 내가 쏜 기록으로 만들어진 상대 필드 */
    public void printAttackField(int a, Bs_Board[] boards, List<Set<Bs_Coord>> shotHist,PrintWriter out) {
        int d = 1 - a;
        Bs_Board enemy = boards[d];
        var myShots = shotHist.get(a);

        String[][] f = makeLabeledField();
        for (int r = 0; r < 10; r++) {
            for (int c = 0; c < 10; c++) {
                Bs_Coord p = new Bs_Coord(r,c);
                if (myShots.contains(p)) {
                    if (wasHitAt(enemy, r, c)) f[r+1][c] = " ☼ ";
                    else                       f[r+1][c] = "   ";
                }
            }
        }
        printField("상대 필드", f, out);
    }
    
    /** 상대가 쏜 기록으로 내 필드 출력 */
    public void printDefenseField(int a, Bs_Board[] boards, List<Set<Bs_Coord>> shotHist, PrintWriter out) {
        int opp = 1 - a;
        Bs_Board mine = boards[a];
        var oppShots = shotHist.get(opp);

        String[][] f = makeLabeledField();
        for (int r = 0; r < 10; r++) {
            for (int c = 0; c < 10; c++) {
                boolean ship = hasShipAt(mine, r, c);
                boolean hit  = wasHitAt(mine, r, c);
                boolean oppShotHere = oppShots.contains(new Bs_Coord(r,c));

                if (ship) {
                    if (hit) f[r+1][c] = " ☼ ";
                    else     f[r+1][c] = " ■ ";
                } else {
                    if (oppShotHere) f[r+1][c] = "   ";
                }
            }
        }
        printField("내 필드", f, out);
    }
    
    
    public void printAndLog(String msg, PrintWriter out){
        out.println(msg);
        battleLog.add(msg);
    }
    
    
    // ================= [조회 유틸] =================
    public boolean hasShipAt(Bs_Board b, int r, int c) {
        for (Bs_Ship s : b.getShips()) {
            for (Bs_Coord p : s.getPositions()) {
                if (p.row == r && p.col == c) return true;
            }
        }
        return false;
    }
    
    public boolean wasHitAt(Bs_Board b, int r, int c) {
        for (Bs_Ship s : b.getShips()) {
            if (s.wasHit(r, c)) return true;
        }
        return false;
    }
}
