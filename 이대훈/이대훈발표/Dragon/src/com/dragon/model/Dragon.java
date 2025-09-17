// src/com/dragon/model/Dragon.java
package com.dragon.model;

/**
 * 기본 드래곤 모델(콘솔/서비스에서 바로 사용 가능)
 * - 캡슐화: 모든 필드 private, get/set만 공개
 * - 초보자 친화: 정수 상수(Stages/Emotions/Elements) 사용
 */
public class Dragon {
    private String name;   // 이름
    private int stage;     // Stages.*
    private int exp;       // 누적 경험치(0 이상)
    private int element;   // Elements.*

    public Dragon() { this("드래곤"); }

    public Dragon(String name) {
        setName(name);
        this.stage   = Stages.EGG;
        this.exp     = 0;
        this.element = Elements.NONE;
    }

    // --- 이름 ---
    public String getName() { return name; }
    public void setName(String name) {
        this.name = (name == null || name.isBlank()) ? "드래곤" : name.trim();
    }

    // --- 단계 ---
    public int getStage() { return stage; }
    public void setStage(int stage) {
        if (stage < Stages.EGG || stage > Stages.ELDER) stage = Stages.EGG;
        this.stage = stage;
    }

    // --- 경험치 ---
    public int getExp() { return exp; }
    /** 음수 무시, 0 이상만 누적 */
    public void addExp(int amount) {
        this.exp += amount;
        if (this.exp < 0) this.exp = 0; // 음수 방지
    }


    // --- 속성 ---
    public int getElement() { return element; }
    public void setElement(int element) {
        if (element < Elements.NONE || element > Elements.WIND) {
            element = Elements.NONE;
        }
        this.element = element;
    }
}
