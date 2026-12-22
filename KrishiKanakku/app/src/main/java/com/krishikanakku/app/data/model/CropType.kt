package com.krishikanakku.app.data.model

enum class CropType(val labelMl: String, val route: String) {
    RUBBER("റബ്ബർ", "rubber"),
    PEPPER("കുരുമുളക്", "pepper"),
    COFFEE("കാപ്പി", "coffee");

    companion object {
        fun fromName(value: String?): CropType {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: RUBBER
        }
    }
}
