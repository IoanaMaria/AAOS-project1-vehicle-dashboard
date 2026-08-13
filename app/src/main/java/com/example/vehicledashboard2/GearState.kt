package com.example.vehicledashboard2

enum class GearState(val value: Int) {
    UNKNOWN(0),
    NEUTRAL(1),
    REVERSE(2),
    PARK(4),
    DRIVE(8);

    companion object {
        fun fromValue(value: Int): String {

            return when (value) {
                PARK.value -> "P"
                REVERSE.value -> "R"
                NEUTRAL.value -> "N"
                DRIVE.value -> "D"
                else -> "?"
            }
        }
    }
}