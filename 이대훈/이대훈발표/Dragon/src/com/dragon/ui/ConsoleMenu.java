package com.dragon.ui;

import java.util.Scanner;
//이미지
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.stream.Collectors;
//저장
import java.nio.file.Paths;
import com.dragon.repository.DragonRepository;

import com.dragon.model.Dragon;
import com.dragon.model.Elements;
import com.dragon.model.Stages;
import com.dragon.service.DragonService;
import com.dragon.service.EvolutionPolicy;


public class ConsoleMenu {

    private final Scanner sc = new Scanner(System.in);
    private final DragonService svc = new DragonService();
    private final DragonRepository repo = new DragonRepository(Paths.get("save/dragon.properties"));
    private Dragon d = new Dragon("드래곤"); 		
    private boolean running = true;

    
    /**진입 메서드**/
    public void run() {
        header();
        askName();
        renderDragonArt();
        renderExpGauge(); 

        while (running) {
            printMenu();
            String sel = prompt("선택 >> ");
            handleSelection(sel);
        }
    }
   
    ///////////////////콘솔 
    	//헤더
    private void header() {
        println("""
                ===================================================================
                 			🐲  드래곤 키우기  🐲
                ===================================================================
        		                     			                  H: 도움말  Q: 종료
                """);
    }
    	//이름 입력
    private void askName() {
        String name = prompt("드래곤의 이름을 지어주세요: ");
        println("");
        if (!name.isBlank()) d.setName(name.trim());
        println("🐲 " + d.getName() + " 🐲 키우기를 시작합니다!");
        println("");
    }
    	//메뉴
    private void printMenu() {
        println("""
               ======================================================================
                1) 밥주기    2) 탐험하기    3) 놀아주기   4) 상태보기    5) 저장    6) 스킬사용
                                                   L) 불러오기    H) 도움말   Q) 종료
               ======================================================================
               """);
    }
    	//입력
    private String prompt(String label) {
        System.out.print(label);
        return sc.nextLine();
    }
    	//출력
    private void println(String s) { System.out.println(s); }
    
    
    ///////////////////선택 메뉴
    private void handleSelection(String sel) {
        switch (sel) {
            case "1" -> doAction("밥주기", svc.feed(d));
            case "2" -> doAction("탐험하기", svc.explore(d));
            case "3" -> doAction("놀아주기", svc.playWith(d));
            case "4" -> showStatus();
            case "5" -> saveGame();
            case "6" -> doSkill();
            case "q", "Q" -> { println("종료합니다."); running = false; }
            case "h", "H" -> showHelp();
            case "l", "L" -> reGame();

            default -> println("잘못된 입력입니다. 1~6 또는  Q(종료), H(도움말) 중에서 선택해주세요.");
        }
    }
    	//액션처리
    private void doAction(String title, String log) {
        println(" ▶ " + log);            // 경험치,감정 메시지
        checkAndEvolve();                // 액션 후 진화 체크
        renderDragonArt();               // 이미지
        renderExpGauge();                // 게이지
    }
    	//스킬처리
    private void doSkill() {
        println("▶ 스킬 사용");

        if (d.getStage() >= Stages.ADULT) {			
            String skillFile = skillFileByStageAndElement(d.getStage(), d.getElement());
            String art = loadAscii(skillFile);       //스킬이미지 출력
            art = paint(art, colorByElement(d.getElement()));
            println(art);
        }
        String msg = svc.useSkillIfAny(d);
        println(msg);
        renderExpGauge();				   			//게이지
    }

    	//진화처리
    private void checkAndEvolve() {
        while (true) {
            int next = svc.peekNextStage(d);       //  svc.peekNextStage(d)로 “현재 stage와 exp 기준 다음 단계 가능한가?”를 확인하고, 가능하면
            if (next == -1) break; 					// 더 이상 진화 없음

            StringBuilder msg = new StringBuilder();

            if (next == Stages.ADULT) {             // 새끼→성체: 속성 선택
            	println("");
                println(" ※ 성체[ADULT]로 진화 가능합니다!");
                println("   속성을 선택해주세요.");
                println("   1) FIRE🔥  2) WATER💧  3) EARTH🌱  4) WIND🌪 ");
                println("");
                String choice = prompt("속성 선택 >> ").trim();
                Integer selected = switch (choice) {
                    case "1" -> Elements.FIRE;
                    case "2" -> Elements.WATER;
                    case "3" -> Elements.EARTH;
                    case "4" -> Elements.WIND;
                    case ""  -> null;			 // 랜덤
                    default  -> null; 		     // 잘못 입력 시 랜덤
                };
               d= svc.evolveIfReady(d, selected, msg);
            } else {
                svc.evolveIfReady(d, msg);       // 알→새끼, 성체→최종
            }
            printDots(10, 100);	                 //(...)
            println("");
            println(" ▶ " + msg);
				
        }
    }
    
    private void printDots(int count, long intervalMs) {
        for (int i = 0; i < count; i++) {
            System.out.print("  .");
            try {
                Thread.sleep(intervalMs);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
        }
        System.out.println();
    }
    
    //저장처리
    private void saveGame() {
        try {
            repo.save(d);
            println("✅ 저장 완료! (" + d.getName() + ")");
        } catch (Exception e) {
            println("❌ 저장 실패: " + e.getMessage());
        }
    }
    
  //불러오기 처리
    private void reGame() {
    	try {
    		 d = repo.load();                   // 저장 상태로 교체  repo.load()는 exp와 stage를 그대로 복원해. 
    		                                  //그런데 저장 시점에 stage가 ADULT로 남아 있고 exp만 ELDER 컷을 넘어간 상태일 수 있어.
    		                                   //이 때는 화면에선 여전히 ADULT로 보임. 
    	                                      //  불러온 뒤 즉시 자동 진화 돌리기 (여러 단계도 처리)
    	        checkAndEvolve();
    	        println(" :흰색_확인_표시: 불러오기 완료 :흰색_확인_표시: ");
    	        renderDragonArt();
    	        renderExpGauge();
    	        showStatus();
    	} catch (Exception e) {
        println(" :x: 불러오기 실패 :x: " + e.getMessage());
    	}
    }
    
    
    
    //상태
    private void showStatus() {
    	println("");
        println("------------------상태보기------------------");
        println("이름: " + d.getName());
        println("단계: " + DragonService.stageName(d.getStage()));
        println("경험치: " + d.getExp());
        println("속성: " + DragonService.elementName(d.getElement()));
        println("------------------------------------------");
        println("");
    }
    //도움말
    private void showHelp() {
        println("""
                [도움말]
                 
                드래곤 키우기는 알에서 시작해 새끼, 성체, 최종 드래곤으로 성장시키는 게임입니다.
        		플레이어는 드래곤에게 밥을 주고, 탐험을 시키고, 놀아주면서 경험치(EXP)를 쌓게 됩니다.
        		경험치가 일정량 쌓이면 드래곤은 자동으로 진화합니다.
                
                1. 밥주기 : 경험치 +10
                2. 탐험하기 : 경험치 +10
                3. 놀아주기 : 경험치 +10, 감정=HAPPY
                4. 상태보기 : 현재 상태 출력
                5. 저장 :
                6. 스킬 사용 : ADULT(성체) 이상에서 속성에 맞는 스킬 사용
        		   - 성체 진입 시 속성을 선택할 수 있습니다.
                   - 드래곤이 ELDER가 되면 Skill을 사용할 수 있습니다
                   - ADULT 미만이면 스킬을 사용할 수 없습니다
        		   - 진화 조건: 30/100/200 (알→새끼→성체→최종)

        		 L. 불러오기: 저장된 드래곤 데이터를 불러올 수 있습니다
        		 H. 도움말 : 게임 설명을 볼 수 있습니다
        	     Q. 종료하기 : 게임을 종료합니다
                """);
    }

    
    ////////////리소스 로드 & 렌더링
   
     //클래스패스(/resources/ascii)에서 txt를 읽어 문자열로 반환
    private String loadAscii(String filename) {
        String path = "/resources/ascii/" + filename;
        
        try (InputStream is = getClass().getResourceAsStream(path)) {
            if (is == null) return "[이미지를 불러올 수 없습니다: " + path + "]";
            try (BufferedReader br = new BufferedReader(new InputStreamReader(is, java.nio.charset.StandardCharsets.UTF_8))) {  //이미지 깨짐 방지
                return br.lines().collect(Collectors.joining("\n"));
            }
        } catch (Exception e) {
            return "[이미지를 불러오는 중 오류: " + e.getMessage() + "]";
        }
    }
    
    	//이미지 색 - ANSI 유틸리티
    private static final class ANSI {
    	static final String ESC   = "\u001B[";
    	static final String RESET = ESC + "0m";
    	static final String BOLD  = ESC + "1m";
    	static final String RED   = ESC + "31m";
    	static final String GREEN = ESC + "32m";
    	static final String BLUE  = ESC + "34m";
    	static final String PURPLE  = ESC + "35m";
    	static final String GRAY  = ESC + "95m";
    }
    	//콘솔창에서 ANSI 사용
    private static final boolean ANSI_ON = true;
       
        //
    private String paint(String text, String... codes) {
        if (!ANSI_ON || text == null) return text;
        StringBuilder sb = new StringBuilder();
        for (String c : codes) sb.append(c);
        return sb.append(text).append(ANSI.RESET).toString();
    }
        // 속성 → 색 매핑
    private String colorByElement(int elem) {
        return switch (elem) {
            case Elements.FIRE  -> ANSI.RED;   
            case Elements.WATER -> ANSI.BLUE;  
            case Elements.EARTH -> ANSI.GREEN; 
            case Elements.WIND  -> ANSI.PURPLE;  
            default -> ANSI.GRAY;
        };
    }
    
    		//드래곤 기본 이미지 랜더링
    private void renderDragonArt() {
        println("");

        int stage = d.getStage();
        int elem  = d.getElement();

        String file = switch (stage) {
        case Stages.EGG -> "Egg.txt";
        case Stages.HATCHLING -> "Hatchling.txt";
        case Stages.ADULT -> switch (elem) {
            case Elements.FIRE  -> "Adult_Fire.txt";
            case Elements.WATER -> "Adult_Water.txt";
            case Elements.EARTH -> "Adult_Earth.txt";
            case Elements.WIND  -> "Adult_Wind.txt";
            default -> "Adult.txt";
        };
        case Stages.ELDER -> switch (elem) {
            case Elements.FIRE  -> "Elder_Fire.txt";
            case Elements.WATER -> "Elder_Water.txt";
            case Elements.EARTH -> "Elder_Earth.txt";
            case Elements.WIND  -> "Elder_Wind.txt";
            default -> "Elder.txt";
        };
        default -> "Egg.txt";
    };

    String art = loadAscii(file);
    if (stage >= Stages.ADULT) {
        art = paint(art,ANSI.BOLD,colorByElement(elem));
    }
    println(art);
    println("");
}  
    		//드래곤 스킬 이미지 랜더링
    private String skillFileByStageAndElement(int stage, int elem) {
        return switch (stage) {
            case Stages.ADULT -> switch (elem) {
                case Elements.FIRE  -> "Adult_Fire_Skill.txt";
                case Elements.WATER -> "Adult_Water_Skill.txt";
                case Elements.EARTH -> "Adult_Earth_Skill.txt";
                case Elements.WIND  -> "Adult_Wind_Skill.txt";
                default             -> "Adult.txt";
            };
            case Stages.ELDER -> switch (elem) {
                case Elements.FIRE  -> "Elder_Fire_Skill.txt";
                case Elements.WATER -> "Elder_Water_Skill.txt";
                case Elements.EARTH -> "Elder_Earth_Skill.txt";
                case Elements.WIND  -> "Elder_Wind_Skill.txt";
                default             -> "Elder.txt"; 
            };
            default -> "Elder.txt";
        };
    }
    
  
    //////////경험치 게이지
    private void renderExpGauge() {
        int stage = d.getStage();
        int exp   = d.getExp();

        int lower = 0, upper = 0;		 // 구간 하한/상한 정의
        switch (stage) {
            case Stages.EGG -> { lower = 0;   upper = EvolutionPolicy.EGG_TO_HATCHLING; }
            case Stages.HATCHLING -> { lower = EvolutionPolicy.EGG_TO_HATCHLING; upper = EvolutionPolicy.HATCHLING_TO_ADULT; }
            case Stages.ADULT -> { lower = EvolutionPolicy.HATCHLING_TO_ADULT; upper = EvolutionPolicy.ADULT_TO_ELDER; }
            case Stages.ELDER -> { lower = EvolutionPolicy.HATCHLING_TO_ADULT; upper = EvolutionPolicy.ADULT_TO_ELDER; }
            default -> { lower = 0; upper = EvolutionPolicy.EGG_TO_HATCHLING; }
        }

         ///// 진행도 %
        double ratio;
        if (stage == Stages.ELDER) {
            ratio = 1.0;
        } else {
            int span = Math.max(1, upper - lower);
            int progressed = Math.max(0, exp - lower);
            progressed = Math.min(progressed, span);
            ratio = progressed / (double) span;
        }

         //// 게이지바 (20칸)
        int barLen = 20;
        int filled = (int)Math.round(ratio * barLen);
        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < barLen; i++) {
            bar.append(i < filled ? '█' : '░');
        }

         //// 라벨: [현재경험치 / 구간상한] , % 
        int showUpper = (stage == Stages.ELDER) ? EvolutionPolicy.ADULT_TO_ELDER : upper;
        int percent = (int)Math.round(ratio * 100);

        println(bar.toString() + "  " + percent + "% " + " [" + exp + " / " + showUpper + "]");
        println("");
    }

}