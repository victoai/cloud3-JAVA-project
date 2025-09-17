//package gomokuNet.copy;

import java.util.concurrent.atomic.AtomicInteger;

public class Player {
	private static final AtomicInteger nextId = new AtomicInteger(1);
    private final int id;
	private String name;
	private char stone;
	
	public Player(String name) {
		// TODO Auto-generated constructor stub
		this.id = nextId.getAndIncrement();	// 고유 ID
		this.name = name;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public char getStone() {
		return stone;
	}

	public void setStone(char stone) {
		this.stone = stone;
	}

	public int getId() {
		return id;
	}

}
