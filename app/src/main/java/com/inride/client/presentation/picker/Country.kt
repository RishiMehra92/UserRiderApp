package com.inride.client.presentation.picker

import android.content.Context
import android.text.TextUtils
import java.util.Locale

class Country(
    private var _code: String = "",
    var name: String = "",
    var dialCode: String = "",
    var flag: Int = -1,
    var currency: String = ""
) {
    var code: String
        get() = _code
        set(value) {
            _code = value
            if (TextUtils.isEmpty(name)) {
                name = Locale("", value).displayName
            }
        }

    fun loadFlagByCode(context: Context) {
        if (flag != -1) return
        try {
            flag = context.resources.getIdentifier(
                "flag_${_code.lowercase(Locale.ENGLISH)}",
                "drawable",
                context.packageName
            )
        } catch (e: Exception) {
            e.printStackTrace()
            flag = -1
        }
    }
}
