package com.inride.android.RdieCancel;

public class CancelOption {
	
	public String name;
	public boolean checked;
	
	public CancelOption(String name){
		this.name = name;
		this.checked = false;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public boolean isChecked() {
		return checked;
	}

	public void setChecked(boolean checked) {
		this.checked = checked;
	}
}
