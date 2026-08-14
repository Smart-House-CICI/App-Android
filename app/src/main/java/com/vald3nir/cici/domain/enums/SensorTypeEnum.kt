package com.vald3nir.cici.domain.enums

internal enum class SensorTypeEnum(val value: String) {
    CLIMATE("climate"),
    ENERGY("energy"),
    SOLAR("solar"),
    WATER("water"),
    OTHER("other");

    companion object {

        fun from(value: String?): SensorTypeEnum = entries.firstOrNull { it.value.equals(value, ignoreCase = true) } ?: OTHER

        fun keys(): List<String> = entries.map { it.value }
    }
}