// src/com/dragon/model/ElementalDragon.java
package com.dragon.model;

/**
 * 성체(ADULT) 이상 공통 특성: Skill 구현
 * - 기본 Dragon의 상태를 '복사'해서 승격 생성하는 protected 생성자 제공
 */
public abstract class ElementalDragon extends Dragon implements Skill {

    protected ElementalDragon(Dragon base) {
        super(base.getName());
        this.setStage(base.getStage());     // 보유 단계 그대로
        this.addExp(base.getExp());         // 누적 경험치 유지(+=)
        this.setElement(base.getElement()); // 속성 유지(자식에서 다시 설정)
    }

    /** 각 속성 드래곤이 고유 스킬 메시지 구현 */
    @Override
    public abstract String useSkill();
}
