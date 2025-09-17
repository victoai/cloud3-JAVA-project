// 파일명: Bs_Controller.java
package cgh;
import java.io.PrintWriter;
import java.util.*;

// =================1. 공통 인터페이스=======================
public interface Bs_Controller {
    String name();
    Bs_Coord nextShot(TurnView view, PrintWriter out);
    public void onShotResult(ShotResult result);
}

//=================2. 턴 뷰=======================
class TurnView {
    private final Set<Bs_Coord> myShots;//
    private final ShotResult lastResult;

    public TurnView(Set<Bs_Coord> myShots, ShotResult lastResult) {
        this.myShots = Collections.unmodifiableSet(myShots);
        this.lastResult = lastResult;
    }
    public Set<Bs_Coord> myShots(){
    	return myShots;
    	}
    public ShotResult lastResult(){
    	return lastResult;
    	}
}

//=================3. 사격 결과=======================
class ShotResult {
    public enum Type { HIT, MISS, SUNK, REPEAT }//열거형 데이터 type선언.
    public final Type type;
    public final String sunkShipName;
    public final int row, col;

    public ShotResult(Type type, int row, int col, String sunkShipName) {
        this.type = type;
        this.row = row;
        this.col = col;
        this.sunkShipName = sunkShipName;
    }
}

// ==================4. 사용자 컨트롤러====================

class HumanController implements Bs_Controller {
    private final String name;
    private final Scanner sc;
    private PrintWriter out;

    public HumanController(String name, Scanner sc, PrintWriter out) {
        this.name = name;
        this.sc = sc;
        this.out = out;
    }
    @Override public String name() { return name; }

    @Override
    public Bs_Coord nextShot(TurnView view, PrintWriter out) {
        while (true) {
            out.println(name+"의 공격 좌표 입력 (예: A5): ");
            String shot = sc.next().trim().toUpperCase();

            if (shot.length() < 2) continue;
            char c = shot.charAt(0);
            if (c<'A'||c>'J') continue;

            int col = c-'A';
            try {
                int r = Integer.parseInt(shot.substring(1));
                if (r>=1 && r<=10) return new Bs_Coord(r-1,col);
            } catch(Exception ignore) {}

            out.println("잘못된 좌표. A1~J10");
        }
    }

    @Override
    public void onShotResult(ShotResult result) {
        // 사용자: 학습 없음
    }
}





// ========================
// 5. AI 컨트롤러
// ========================
class SmartTargetAIController implements Bs_Controller {
    private final String name;
    private final Random rnd = new Random();

    // 내부 상태
    private final List<Bs_Coord> clusterHits = new ArrayList<>();
    private final Deque<Bs_Coord> targetQueue = new ArrayDeque<>();
    private Orientation orientation = Orientation.UNKNOWN;
    private ShotResult last;
    private static final int N = 10;

    private enum Orientation { UNKNOWN, HORIZONTAL, VERTICAL }

    public SmartTargetAIController(String name){ this.name = name; }
    @Override public String name(){ return name; }

    @Override
    public Bs_Coord nextShot(TurnView view, PrintWriter out) {
        // (1) 큐 먼저 확인
        while(!targetQueue.isEmpty()){
            Bs_Coord p = targetQueue.pollFirst();
            if(!view.myShots().contains(p)) return p;
        }

        // (2) 직선 연장
        if(orientation != Orientation.UNKNOWN && !clusterHits.isEmpty()){
            Bs_Coord next = pickExtendShot(view);
            if(next!=null) return next;
        }

        // (3) 헌트 모드
        for(int t=0;t<200;t++){
            int r=rnd.nextInt(N), c=rnd.nextInt(N);
            if((r+c)%2!=0 && rnd.nextDouble()<0.8) continue;
            Bs_Coord p=new Bs_Coord(r,c);
            if(!view.myShots().contains(p)) return p;
        }

        // (4) 최후 수단
        for(int r=0;r<N;r++){
            for(int c=0;c<N;c++){
                Bs_Coord p=new Bs_Coord(r,c);
                if(!view.myShots().contains(p)) return p;
            }
        }
        return new Bs_Coord(0,0);
    }

    @Override
    public void onShotResult(ShotResult r){
        last = r;
        if(r.type==ShotResult.Type.MISS || r.type==ShotResult.Type.REPEAT) return;

        Bs_Coord hit=new Bs_Coord(r.row,r.col);

        if(r.type==ShotResult.Type.HIT){
            clusterHits.add(hit);
            if(clusterHits.size()>=2 && orientation==Orientation.UNKNOWN){
                if(clusterHits.get(0).row==clusterHits.get(1).row) orientation=Orientation.HORIZONTAL;
                else if(clusterHits.get(0).col==clusterHits.get(1).col) orientation=Orientation.VERTICAL;
            }
            if(orientation==Orientation.UNKNOWN) pushNeighbors(hit);
            else pushLineEnds();
            return;
        }

        if(r.type==ShotResult.Type.SUNK){
            clusterHits.add(hit);
            pushRingAroundSunkClusterRandom();
            clusterHits.clear();
            targetQueue.clear();
            orientation=Orientation.UNKNOWN;
        }
    }

    // === 보조 메서드 ===
    private boolean inBounds(int r,int c){ return 0<=r && r<N && 0<=c && c<N; }

    private void pushIfValid(Collection<Bs_Coord> bag,int r,int c){
        if(inBounds(r,c)) bag.add(new Bs_Coord(r,c));
    }

    private void pushNeighbors(Bs_Coord p){
        List<Bs_Coord> cand=new ArrayList<>(4);
        pushIfValid(cand,p.row-1,p.col);
        pushIfValid(cand,p.row+1,p.col);
        pushIfValid(cand,p.row,p.col-1);
        pushIfValid(cand,p.row,p.col+1);
        Collections.shuffle(cand,rnd);
        for(Bs_Coord c:cand) targetQueue.addFirst(c);
    }

    private void pushLineEnds(){
        if(clusterHits.isEmpty()) return;
        if(orientation==Orientation.HORIZONTAL){
            clusterHits.sort(Comparator.comparingInt(a->a.col));
            Bs_Coord left=clusterHits.get(0), right=clusterHits.get(clusterHits.size()-1);
            if(inBounds(left.row,left.col-1)) targetQueue.addFirst(new Bs_Coord(left.row,left.col-1));
            if(inBounds(right.row,right.col+1)) targetQueue.addFirst(new Bs_Coord(right.row,right.col+1));
        } else if(orientation==Orientation.VERTICAL){
            clusterHits.sort(Comparator.comparingInt(a->a.row));
            Bs_Coord top=clusterHits.get(0), bottom=clusterHits.get(clusterHits.size()-1);
            if(inBounds(top.row-1,top.col)) targetQueue.addFirst(new Bs_Coord(top.row-1,top.col));
            if(inBounds(bottom.row+1,bottom.col)) targetQueue.addFirst(new Bs_Coord(bottom.row+1,bottom.col));
        }
    }

    private Bs_Coord pickExtendShot(TurnView view){
        while(!targetQueue.isEmpty()){
            Bs_Coord p=targetQueue.peekFirst();
            if(!view.myShots().contains(p)) return targetQueue.pollFirst();
            targetQueue.pollFirst();
        }
        pushLineEnds();
        while(!targetQueue.isEmpty()){
            Bs_Coord p=targetQueue.peekFirst();
            if(!view.myShots().contains(p)) return targetQueue.pollFirst();
            targetQueue.pollFirst();
        }
        return null;
    }

    private void pushRingAroundSunkClusterRandom(){
        Set<Bs_Coord> ring=new HashSet<>();
        for(Bs_Coord h:clusterHits){
            pushIfValid(ring,h.row-1,h.col);
            pushIfValid(ring,h.row+1,h.col);
            pushIfValid(ring,h.row,h.col-1);
            pushIfValid(ring,h.row,h.col+1);
        }
        List<Bs_Coord> list=new ArrayList<>(ring);
        Collections.shuffle(list,rnd);
        for(Bs_Coord p:list) targetQueue.addFirst(p);
    }
}
