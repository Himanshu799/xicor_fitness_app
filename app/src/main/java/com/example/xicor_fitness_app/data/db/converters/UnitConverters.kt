package com.example.xicor_fitness_app.data.db.converters

fun kgToLbs(kg: Float): Float = kg * 2.20462f
fun lbsToKg(lbs: Float): Float = lbs / 2.20462f

fun cmToFeetInches(cm: Float): Pair<Int, Int> {
    val totalInches = (cm / 2.54).toInt()
    val feet = totalInches / 12
    val inches = totalInches % 12
    return Pair(feet, inches)
}

fun feetInchesToCm(feet: Int, inches: Int): Float {
    return ((feet * 12 + inches) * 2.54).toFloat()
}
