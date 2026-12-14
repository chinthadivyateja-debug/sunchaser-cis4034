package uk.ac.tees.mad.sunchaser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import uk.ac.tees.mad.sunchaser.data.goalProgress
import uk.ac.tees.mad.sunchaser.data.goalReached

class GoalTest {

    @Test
    fun progressStartsAtZero() {
        assertEquals(0f, goalProgress(0), 0.001f)
    }

    @Test
    fun thirtyMinutesIsHalfWay() {
        assertEquals(0.5f, goalProgress(30 * 60), 0.001f)
    }

    @Test
    fun progressNeverGoesAboveOne() {
        assertEquals(1f, goalProgress(3 * 60 * 60), 0.001f)
    }

    @Test
    fun goalIsReachedAtExactlySixtyMinutes() {
        assertFalse(goalReached(59 * 60 + 59))
        assertTrue(goalReached(60 * 60))
    }
}
