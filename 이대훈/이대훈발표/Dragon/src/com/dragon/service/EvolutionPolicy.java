package com.dragon.service;

import com.dragon.model.Stages;

// 진화 임계값: 30 / 100 / 200
public class EvolutionPolicy {
    public static final int EGG_TO_HATCHLING = 30;
    public static final int HATCHLING_TO_ADULT = 100;
    public static final int ADULT_TO_ELDER = 200;

    // 다음 단계 번호를 반환. 없으면 -1
    public int nextStage(int currentStage, int exp) {
        if (currentStage == Stages.EGG && exp >= EGG_TO_HATCHLING) return Stages.HATCHLING;
        if (currentStage == Stages.HATCHLING && exp >= HATCHLING_TO_ADULT) return Stages.ADULT;
        if (currentStage == Stages.ADULT && exp >= ADULT_TO_ELDER) return Stages.ELDER;
        return -1;
    }
}
