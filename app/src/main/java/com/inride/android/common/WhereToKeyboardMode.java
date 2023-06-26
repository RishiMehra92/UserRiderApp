package com.inride.android.common;

public enum WhereToKeyboardMode {
	K_INITIAL(-1),
	K_ENTER(0),
	K_SELECTED(1),
    K_SETONMAP(2),
	K_SETONMAP_BACK(3),
	D_IN_RIDE(4),
	D_RIDE_END(5),
    D_BEFORE_END_OPTIONS(6);


	private int ordinal;

	WhereToKeyboardMode(int ordinal) {
		this.ordinal = ordinal;
	}
	
	public int getOrdinal() {
		return ordinal;
	}
}