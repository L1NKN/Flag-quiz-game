package com.l1nkn.flagquiz.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class Difficulty {
    @SerialName("easy")
    EASY,

    @SerialName("medium")
    MEDIUM,

    @SerialName("hard")
    HARD,
    ;

    fun accepts(tier: Difficulty): Boolean = when (this) {
        EASY -> tier == EASY
        MEDIUM -> tier == EASY || tier == MEDIUM
        HARD -> true
    }
}
