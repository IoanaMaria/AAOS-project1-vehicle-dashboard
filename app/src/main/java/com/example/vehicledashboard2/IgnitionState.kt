package com.example.vehicledashboard2

enum class IgnitionState(
    val value: Int
) {

    UNDEFINED(0),
    LOCK(1),
    OFF(2),
    ACC(3),
    ON(4),
    START(5);

    companion object {

        fun fromValue(value: Int): String {

            return entries
                .find { it.value == value }
                ?.name
                ?: "UNKNOWN"
        }
    }
}