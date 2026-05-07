package com.inride.client.presentation.arriving.util

import com.inride.client.domain.models.LoginOtp.PlateStructure

/**
 * Utility to determine plate display logic consistently across ride phases.
 */
object PlateMapper {
    
    /**
     * Returns true if the structured Saudi plate should be displayed.
     * Requires both alphabets and numbers to be non-empty.
     */
    fun shouldShowStructuredPlate(ps: PlateStructure?): Boolean {
        return ps != null && 
               ps.alphabets?.isNotEmpty() == true && 
               ps.numbers?.isNotEmpty() == true
    }

    /**
     * Formats a plain plate string for display (uppercase, no hyphens).
     */
    /**
     * Returns a plain plate string from structured data based on the current language.
     * Falls back to the provided fallback string if structured data is insufficient.
     */
    fun getPlainPlateString(ps: PlateStructure?, fallback: String, isArabic: Boolean): String {
        if (ps == null) return fallback
        
        val numbers = ps.numbers?.mapNotNull { if (isArabic) it.ar else it.en }?.joinToString("") ?: ""
        val alphabets = ps.alphabets?.mapNotNull { if (isArabic) it.ar else it.en }?.joinToString(" ") ?: ""
        
        return if (numbers.isNotEmpty() || alphabets.isNotEmpty()) {
            if (isArabic) "$alphabets $numbers".trim() else "$numbers $alphabets".trim()
        } else {
            fallback
        }
    }
}
