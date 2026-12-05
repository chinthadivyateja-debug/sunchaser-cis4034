package uk.ac.tees.mad.sunchaser.data

const val GOAL_MINUTES = 60

fun goalProgress(brightSeconds: Int): Float =
    (brightSeconds / (GOAL_MINUTES * 60f)).coerceIn(0f, 1f)

fun goalReached(brightSeconds: Int) = brightSeconds >= GOAL_MINUTES * 60
