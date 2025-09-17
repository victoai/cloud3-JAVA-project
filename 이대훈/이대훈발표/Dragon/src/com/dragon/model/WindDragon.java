package com.dragon.model;

public class WindDragon extends ElementalDragon {
    public WindDragon(Dragon base) {
        super(base);
        this.setStage(Stages.ADULT);
        this.setElement(Elements.WIND);
    }
    @Override
    public String useSkill() {
        return "하늘을 가득 메운 광풍이 회오리쳐, 초음속의 바람칼날이 적들을 휩쓸어버렸다! 🌪️⚔️⚡";
    }
}
