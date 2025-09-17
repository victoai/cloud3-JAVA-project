package com.dragon.model;

public class FireDragon extends ElementalDragon {
    public FireDragon(Dragon base) {
        super(base);
        this.setStage(Stages.ADULT);
        this.setElement(Elements.FIRE);
    }
    @Override
    public String useSkill() {
        return "하늘을 붉게 물들이며 거대한 불꽃폭풍을 내뿜어 전장을 불바다로 뒤덮었다! 🔥🌋🔥";
    }
}
