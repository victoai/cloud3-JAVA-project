package com.dragon.model;

public class EarthDragon extends ElementalDragon {
    public EarthDragon(Dragon base) {
        super(base);
        this.setStage(Stages.ADULT);
        this.setElement(Elements.EARTH);
    }
    @Override
    public String useSkill() {
        return "  대지가 흔들리며 산맥이 갈라지고, 땅의 분노가 바위와 나무로 폭발했다! ⛰️🌱💥";
    }
}
