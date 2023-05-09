package com.inride.android.activity.Signup

enum class GenderValues(val type: Int){
    ALL(0),
    MALE(1),
    FEMALE(2),
    OTHER(3)
}

class Gender(val type:Int, val name:String){
    override fun toString(): String {
        return name
    }
}