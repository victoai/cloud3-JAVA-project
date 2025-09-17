package com.dragon.model;

public class WaterDragon extends ElementalDragon {
    public WaterDragon(Dragon base) {
        super(base);
        this.setStage(Stages.ADULT);
        this.setElement(Elements.WATER);
    }
    @Override
    public String useSkill() {
        return "하늘에서 쏟아지는 빗줄기와 함께 거대한 해일이 솟구쳐 모든 것을 삼켜버렸다! 🌊💧🌊";
    }
}
