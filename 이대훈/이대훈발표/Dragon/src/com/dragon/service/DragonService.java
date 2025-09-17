package com.dragon.service;

import java.util.Random;

import com.dragon.model.Dragon;    // getName/getExp/addExp/getStage/setStage/getEmotion/setEmotion/getElement/setElement
import com.dragon.model.EarthDragon;
import com.dragon.model.Elements; // NONE/FIRE/WATER/EARTH/WIND
import com.dragon.model.FireDragon;
import com.dragon.model.Stages;   // EGG/HATCHLING/ADULT/ELDER
import com.dragon.model.WaterDragon;
import com.dragon.model.WindDragon;
import com.dragon.model.Skill;    // 성체 이상 스킬 구현 시

// 게임규칙 적용메서드
public class DragonService {

    private static final int GAIN = 10; // 행동 경험치 +10 고정
    private final EvolutionPolicy policy = new EvolutionPolicy();  // 진화판단 객체생성
    private final Random rnd = new Random();  // 랜덤 객체생성

    /* ---- 출력용 이름 ---- */
    public static String stageName(int s) {
        return switch (s) {
            case Stages.EGG -> "EGG(알)";
            case Stages.HATCHLING -> "HATCHLING(새끼)";
            case Stages.ADULT -> "ADULT(성체)";
            case Stages.ELDER -> "ELDER(최종)";
            default -> "UNKNOWN(에러)";
        };
    }
    // 속성이름 정의
    public static String elementName(int e) {
        return switch (e) {
            case Elements.FIRE -> "FIRE(불)";
            case Elements.WATER -> "WATER(물)";
            case Elements.EARTH -> "EARTH(흙)";
            case Elements.WIND -> "WIND(바람)";
            default -> "NONE(없음)";
        };
    }

    /* ---- 행동: 문자열 로그만 반환 ---- */
    public String feed(Dragon d) {   // 밥주기
        d.addExp(GAIN);
        String[] msgs = {
               "(+" + GAIN + " exp, 배부르니 평화로움 😌)",
                 "(+" + GAIN + " exp, 포만감에 잠이 솔솔~ 😴)",
                 "(+" + GAIN + " exp, 맛있게 먹고 행복해함 🥰)"
               };
        return d.getName() + "에게 밥을 주었습니다. " + msgs[rnd.nextInt(msgs.length)];
    }
    public String explore(Dragon d) {   // 탐험하기
        d.addExp(GAIN);
        String[] msgs = {
                "(+" + GAIN + " exp, 아직 긴장감이 풀리지 않음... 😳)",
                "(+" + GAIN + " exp, 새로운 세상을 보고 두근거림 💓)",
                "(+" + GAIN + " exp, 조금 지쳤지만 성장한 기분! 💪)"
            };
        return d.getName() + "가 탐험을 다녀왔습니다. " + msgs[rnd.nextInt(msgs.length)];
    }
    public String playWith(Dragon d) {   // 놀아주기
        d.addExp(GAIN);
        String[] msgs = {
                "(+" + GAIN + " exp, 즐겁게 뛰놀며 신나함 🤩)",
                "(+" + GAIN + " exp, 함께해서 기분 최고!! 😁)",
                "(+" + GAIN + " exp, 웃음소리가 끊이지 않음 😂)"
            };
        return d.getName() + "와(과) 즐겁게 놀았습니다! " + msgs[rnd.nextInt(msgs.length)];
    }

    /* ---- 진화 ---- */
    // UI 진화 예고 판단용
    public int peekNextStage(Dragon d) {
        return policy.nextStage(d.getStage(), d.getExp());
    }

    /** 진화 체크 & 처리 (성공 시 새 객체를 반환 — 다형성 활성화) */
    public Dragon evolveIfReady(Dragon d, Integer selectedElementOrNull, StringBuilder outMsg) {
        int from = d.getStage();
        int to   = policy.nextStage(from, d.getExp());
        if (to == -1) { 
            outMsg.append("진화 없음");
            return d; // 변화 없음 (그대로 반환)
        }

        // 성체로 진입하는 순간: 속성 선택 -> 해당 속성전용 클래스객체로 교체
        if (to == Stages.ADULT) {
            int elem = (selectedElementOrNull == null) ? randomElement() : normalizeElement(selectedElementOrNull);

            // 속성값에 따라 해당 드래곤 서브클래스 생성
            Dragon upgraded = switch (elem) {
                case Elements.FIRE  -> new FireDragon(d);   // FireDragon은 ElementalDragon 상속 + Skill 구현
                case Elements.WATER -> new WaterDragon(d);
                case Elements.EARTH -> new EarthDragon(d);
                case Elements.WIND  -> new WindDragon(d);
                default             -> d; // 안전장치 (원본 유지)
            };

            // 결과메시지
            outMsg.append("! 진화 성공 ! ")
                  .append(stageName(from))
                  .append(" → ")
                  .append(stageName(to))
                  .append(" (속성: ")
                  .append(elementName(upgraded.getElement()))
                  .append(")");
            return upgraded; // ★ 새 객체 반환 (이제 instanceof Skill == true)
        }

        // 그 외(예: ADULT → ELDER): 객체 속성 그대로 단계진화
        d.setStage(to);
        String msg = "! 진화 성공 ! " + stageName(from) + " → " + stageName(to);
        if (to == Stages.ELDER) msg += " (최종)";
        outMsg.append(msg);
        return d;
    }

    // 속성 선택값이 없는경우(null) 자동으로 랜덤 속성을 부여, 내부적으로 위의 evolveIfReady(...)를 호출
    public Dragon evolveIfReady(Dragon d, StringBuilder outMsg) {
        return evolveIfReady(d, null, outMsg);
    }

    /* 기준 exp: 스킬사용을 위한 최소 허용값 (단계 다운은 없음) */
    private int minExpForSkill(int stage) {
        return switch (stage) {
            case Stages.ADULT -> EvolutionPolicy.HATCHLING_TO_ADULT; // 100
            case Stages.ELDER -> EvolutionPolicy.ADULT_TO_ELDER;     // 200
            default -> Integer.MAX_VALUE; // 그 외 단계는 애초에 스킬 불가
        };
    }

    /* ---- 스킬 허용 여부 체크 + 사용 시 exp -5 ---- */
    public String useSkillIfAny(Dragon d) {
        int stage = d.getStage();

        // 1) 단계 체크
        if (stage < Stages.ADULT) {  // 알, 새끼 단계는 사용불가
            return "아직 스킬을 사용할 수 없어요.";
        }

        // 2) 임계값(최소 exp) 체크: 기준 미만이면 사용 불가
        int need = minExpForSkill(stage);
        if (d.getExp() < need+5) { // 100, 200을 기준으로 하여 그 아래는 스킬사용 불가
            return "스킬을 쓰려면 최소 경험치가 " + (need+5) + " exp가 필요합니다. (현재 경험치 : " + d.getExp() + ")";
        }

        // 3) 스킬 메시지 결정
        String skillMsg;
        if (d instanceof Skill s) {  // 드래곤이 Skill 인터페이스를 구현했다면
            skillMsg = s.useSkill();  // 그 클래스의 스킬실행
        } else {  // 그게아니라면 속성에 따라 기본 스킬메시지 출력
            skillMsg = switch (d.getElement()) {
                case Elements.FIRE  -> d.getName() + "가 불꽃을 내뿜었다! 🔥";
                case Elements.WATER -> d.getName() + "가 물결을 일으켰다! 💧";
                case Elements.EARTH -> d.getName() + "가 대지를 울렸다! ⛰️";
                case Elements.WIND  -> d.getName() + "가 회오리를 만들었다! 🌪️";
                default -> "속성이 없어 스킬을 쓸 수 없어요.";
            };
        }

        // 4) 페널티 적용 (-5, Dragon.addExp가 0 미만 방지)
        d.addExp(-5);

        // 5) 최종 메시지
        return "\n" + skillMsg + " (경험치 -5)\n";
    }


    /* ---- 성체가 되었을 때 속성부여 과정 ---- */
    private int randomElement() {  // 선택안했을때(null) 랜덤부여
        int[] pool = { Elements.FIRE, Elements.WATER, Elements.EARTH, Elements.WIND };
        return pool[rnd.nextInt(pool.length)];
    }
    private int normalizeElement(Integer e) {  // 사용자가 입력한 값에 대한 유효검사
        return switch (e) {
            case Elements.FIRE, Elements.WATER, Elements.EARTH, Elements.WIND -> e;
            default -> Elements.FIRE;  // 입력한 값이 4개 중에 없을떄는 불로 고정
        };
    }
}
