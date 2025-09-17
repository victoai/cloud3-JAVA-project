package com.dragon.repository;

import com.dragon.model.Dragon;
import com.dragon.model.Elements;
import com.dragon.model.Stages;
import com.dragon.model.FireDragon;
import com.dragon.model.WaterDragon;
import com.dragon.model.EarthDragon;
import com.dragon.model.WindDragon;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;

import static java.nio.charset.StandardCharsets.UTF_8;
import static java.nio.file.StandardCopyOption.ATOMIC_MOVE;
import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;

/**
 * 단일 파일 기반 저장소(Repository).
 *
 * 저장 포맷: java.util.Properties (키-값 문자열)
 *  - name    : 드래곤 이름 (String)
 *  - stage   : 단계 (int: Stages.EGG/HATCHLING/ADULT/ELDER)
 *  - exp     : 경험치 합계 (int)
 *  - element : 속성 (int: Elements.NONE/FIRE/WATER/EARTH/WIND)
 *  - class   : 런타임 실제 클래스(simpleName, 예: "FireDragon")
 *
 * 설계 포인트
 * 1) KEY 상수화: 오타 방지, 포맷 변경 시 유지보수 용이.
 * 2) 원자적 저장(Atomic save): 임시 파일에 기록 후 move(ATOMIC_MOVE)로 교체 → 저장 중단/크래시에도 무결성 높임.
 *    - 일부 파일 시스템에선 ATOMIC_MOVE 미지원 → REPLACE_EXISTING로 폴백.
 * 3) 다형성 복원: 저장 시 "class"를 기록하고, 로드 시 해당 서브클래스로 승격(스킬/행동 다형성 보존).
 * 4) 보정(Clamp): stage/element 값이 범위를 벗어나도 최소/최대 범위로 보정(안전장치).
 * 5) 전방 호환: 알 수 없는 "class" 값이면 기본 Dragon 유지 → 구버전/미래버전 파일도 안전하게 수용.
 */
public class DragonRepository {

    // ---- Properties 키 상수: 문자열 매직스트링을 한 곳에 모아 관리 ----
    private static final String KEY_NAME    = "name";     // 드래곤 이름
    private static final String KEY_STAGE   = "stage";    // 단계 (int)
    private static final String KEY_EXP     = "exp";      // 경험치 (int)
    private static final String KEY_ELEMENT = "element";  // 속성 (int)
    private static final String KEY_CLASS   = "class";    // 런타임 실제 클래스(SUBTYPE)
    // private static final String KEY_EMOTION = "emotion"; // 향후 감정 시스템 저장 시 사용

    // 저장 파일 경로 (예: save/dragon.properties)
    private final Path path;

    public DragonRepository(Path path) {
        this.path = path;
    }

    /** 세이브 파일 존재 여부 확인 (UI에서 "불러오기 가능?" 같은 판단에 사용) */
    public boolean exists() {
        return Files.exists(path);
    }

    /**
     * 드래곤 상태 저장.
     *
     * 절차:
     *  1) Properties 맵 구성
     *  2) (필요 시) 상위 디렉토리 생성
     *  3) 임시 파일(tmp)에 먼저 기록 (store)
     *  4) ATOMIC_MOVE + REPLACE_EXISTING로 대상 파일로 교체
     *     - ATOMIC_MOVE 미지원 시 REPLACE_EXISTING로 폴백
     */
    public void save(Dragon d) throws IOException {
        Properties p = new Properties();

        // --- 현재 객체 상태를 문자열로 직렬화 ---
        p.setProperty(KEY_NAME, d.getName());
        p.setProperty(KEY_STAGE, Integer.toString(d.getStage()));
        p.setProperty(KEY_EXP, Integer.toString(d.getExp()));
        p.setProperty(KEY_ELEMENT, Integer.toString(d.getElement()));

        // 다형성 복원을 위한 실제 클래스 이름(simpleName) 보존
        // 예) FireDragon, WaterDragon, EarthDragon, WindDragon, (기본)Dragon
        p.setProperty(KEY_CLASS, d.getClass().getSimpleName());

        // --- 대상 파일의 상위 디렉토리가 없다면 생성 ---
        Path parent = path.getParent();
        if (parent != null) Files.createDirectories(parent);

        // --- 1) 임시 파일 생성 위치 결정: 같은 디렉토리에 두는 것이 MOVE 신뢰성에 좋음 ---
        Path tmpParent = (parent != null) ? parent : path.getParent();
        Path tmp = (tmpParent != null)
                ? Files.createTempFile(tmpParent, "dragon-save-", ".tmp")
                : Files.createTempFile("dragon-save-", ".tmp"); // 경로가 전혀 없을 수 있는 극단 케이스 폴백

        // --- 2) 임시 파일에 먼저 기록 ---
        try (Writer w = Files.newBufferedWriter(tmp, UTF_8)) {
            // 주석(null) → 사용자 주석은 제거(불필요한 diff 최소화). 타임스탬프 라인은 Properties가 자동으로 남김.
            p.store(w, null);
        }

        // --- 3) 원자적 교체: 임시 파일을 실제 저장 파일로 이동 ---
        try {
            // 같은 파티션/디스크 내에 있을 때 ATOMIC_MOVE가 보장될 수 있음
            Files.move(tmp, path, ATOMIC_MOVE, REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            // 일부 파일 시스템/플랫폼에선 ATOMIC_MOVE 미지원 → 일반 MOVE로 교체
            Files.move(tmp, path, REPLACE_EXISTING);
        }
    }

    /**
     * 드래곤 상태 불러오기.
     *
     * 동작:
     *  - 파일 미존재 시 FileNotFoundException
     *  - Properties 로드 후, 기본 Dragon 객체를 구성하고 값 반영
     *  - 저장된 "class"에 따라 서브클래스로 승격(복사 생성자 활용) → 스킬/행동 다형성 유지
     */
    public Dragon load() throws IOException {
        // --- 파일 존재 확인: 호출자에게 명시적으로 실패 알림 ---
        if (!Files.exists(path)) {
            throw new FileNotFoundException(path.toString());
        }

        // --- Properties 읽기 ---
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(path, UTF_8)) {
            p.load(r);
        }

        // --- 필수 필드 파싱 (없는 경우 기본값 대입) ---
        final String name = p.getProperty(KEY_NAME, "드래곤");
        final int stage   = parseOrDefault(p.getProperty(KEY_STAGE),   Stages.EGG);
        final int exp     = parseOrDefault(p.getProperty(KEY_EXP),     0);
        final int element = parseOrDefault(p.getProperty(KEY_ELEMENT), Elements.NONE);
        final String type = p.getProperty(KEY_CLASS, "Dragon"); // 구버전 세이브엔 없을 수 있음

        // int emotion = parseOrDefault(p.getProperty(KEY_EMOTION), Emotions.NEUTRAL); // 확장 시 사용

        // --- 1) 우선 기본 Dragon에 상태를 반영 ---
        //     * 바로 서브클래스를 만들지 않고, base에 공통 상태를 먼저 세팅한 후
        //       "복사 생성자"로 서브클래스를 만드는 이유:
        //       - 공통 세팅(이름/경험치/단계/속성)을 한 곳에서 일관되게 처리
        //       - 서브클래스 생성자마다 중복 세팅을 피함
        Dragon base = new Dragon(name);

        // stage/element는 안전 범위로 보정(클램프). 저장 파일이 수동 수정 등으로 깨져도 최소 보호.
        base.setStage(clampStage(stage));

        // 경험치 반영: addExp를 통해 내부 규칙(음수 방어, 파생효과 등)을 일관되게 적용한다는 가정
        if (exp > 0) base.addExp(exp);

        // 속성 반영(0~최대치 범위 보정)
        base.setElement(clampElement(element));

        // base.setEmotion(emotion); // 감정 시스템 도입 시 재활성화

        // --- 2) 저장된 클래스 이름을 바탕으로 서브클래스로 승격 ---
        //     * 전방 호환: 알 수 없는 type이면 그대로 base 유지
        Dragon d = switch (type) {
            case "FireDragon"  -> new FireDragon(base);
            case "WaterDragon" -> new WaterDragon(base);
            case "EarthDragon" -> new EarthDragon(base);
            case "WindDragon"  -> new WindDragon(base);
            default            -> base; // 구버전 파일/미래 타입 등에 대한 안전한 폴백
        };

        return d;
    }

    /**
     * 저장 파일이 없을 때, 새 기본 드래곤을 반환하는 안전한 로더.
     *  - UI 입장에서 "불러오기" 시도 시 실패를 예외 대신 신규 오브젝트로 처리하고 싶을 때 사용.
     */
    public Dragon loadOrNew() {
        try {
            return load();
        } catch (IOException e) {
            // 파일 없음/파싱 실패 등 어떤 I/O 오류든 신규 드래곤으로 대체
            return new Dragon("드래곤");
        }
    }

    // ---- 유틸리티 메서드들 ----

    /** 문자열을 int로 파싱, 실패 시 기본값 반환 */
    private static int parseOrDefault(String s, int def) {
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            return def;
        }
    }

    /**
     * 단계 값 보정(클램프).
     *  - 저장 파일이 수동 편집 등으로 깨졌을 때도 최소/최대 범위 내로 맞춘다.
     *  - Repository 레이어는 "보호벽" 역할만 하고, 실제 규칙(진화/조건)은 Service에 둔다.
     */
    private static int clampStage(int s) {
        if (s < Stages.EGG)   return Stages.EGG;
        if (s > Stages.ELDER) return Stages.ELDER;
        return s;
    }

    /**
     * 속성 값 보정(클램프).
     *  - 정의된 상수 범위 밖 값이 들어오면 가장 가까운 유효값으로 보정.
     */
    private static int clampElement(int e) {
        if (e < Elements.NONE) return Elements.NONE;
        if (e > Elements.WIND) return Elements.WIND;
        return e;
    }
}
