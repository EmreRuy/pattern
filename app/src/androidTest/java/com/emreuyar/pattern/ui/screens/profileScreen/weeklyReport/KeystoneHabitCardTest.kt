package com.emreuyar.pattern.ui.screens.profileScreen.weeklyReport

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.lifecycle.SavedStateHandle
import androidx.test.platform.app.InstrumentationRegistry
import com.emreuyar.pattern.R
import com.emreuyar.pattern.data.local.dao.HabitDao
import com.emreuyar.pattern.data.local.entity.Habit
import com.emreuyar.pattern.data.local.entity.HabitDailyState
import com.emreuyar.pattern.data.local.entity.HabitType
import com.emreuyar.pattern.di.TimeModule
import com.emreuyar.pattern.domain.time.AppClock
import com.emreuyar.pattern.domain.usecase.GetConsistencyRankingUseCase
import com.emreuyar.pattern.domain.usecase.GetFocusUseCase
import com.emreuyar.pattern.domain.usecase.GetKeystoneHabitUseCase
import com.emreuyar.pattern.domain.usecase.GetWeeklyReportUseCase
import com.emreuyar.pattern.ui.screens.profileScreen.consistency.ConsistencyDetailScreen
import com.emreuyar.pattern.ui.screens.profileScreen.consistency.ConsistencyDetailViewModel
import com.emreuyar.pattern.ui.theme.AppTheme
import dagger.hilt.android.testing.BindValue
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.UninstallModules
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * The keystone habit card of the weekly report, end to end: habits and their history go into the
 * database, the real use cases and view model compute the card, and the screen shows it.
 *
 * The keystone looks at the 56 days before [Today], so every scenario writes its history as
 * patterns over those days. Day 0 is the first day of the window, day 55 is yesterday.
 */
@HiltAndroidTest
@UninstallModules(TimeModule::class)
class KeystoneHabitCardTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createComposeRule()

    @BindValue
    @JvmField
    val clock: AppClock = FixedAppClock(Today.atTime(LocalTime.NOON).atZone(Zone).toInstant())

    @Inject lateinit var habitDao: HabitDao
    @Inject lateinit var getWeeklyReport: GetWeeklyReportUseCase
    @Inject lateinit var getFocus: GetFocusUseCase
    @Inject lateinit var getKeystoneHabit: GetKeystoneHabitUseCase
    @Inject lateinit var getConsistencyRanking: GetConsistencyRankingUseCase

    private val context: Context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    // region Card states

    @Test
    fun withoutHabits_tellsThatItIsTooEarly() {
        showWeeklyReport()

        assertKeystoneShowsMessage(R.string.insights_keystone_empty)
    }

    @Test
    fun withASingleHabit_tellsThatItIsTooEarly() {
        seed(listOf(HabitSeed("Walk", doneOn = { it % 2 == 0 })))

        showWeeklyReport()

        assertKeystoneShowsMessage(R.string.insights_keystone_empty)
    }

    @Test
    fun withHabitsTooNewToCompare_tellsThatItIsTooEarly() {
        // A week old: at most four days done and three missed, below the five each way needed.
        seed(
            listOf(
                HabitSeed("Walk", createdDaysAgo = 7, doneOn = { it % 2 == 0 }),
                HabitSeed("Read", createdDaysAgo = 7, doneOn = { it % 2 == 0 })
            )
        )

        showWeeklyReport()

        assertKeystoneShowsMessage(R.string.insights_keystone_empty)
    }

    @Test
    fun withHabitsThatAreNeverMissed_tellsThatTheyAreKeptUp() {
        // Without a missed day there is nothing to compare the days of a habit with.
        seed(listOf(HabitSeed("Walk", doneOn = { true }), HabitSeed("Read", doneOn = { true })))

        showWeeklyReport()

        assertKeystoneShowsMessage(R.string.insights_keystone_rarely_missed)
    }

    @Test
    fun withHabitsKeptUpNextToOneThatIsMissedOften_tellsThatItIsTooEarly() {
        // Meditate is never done, so telling the user they rarely miss a habit would be wrong.
        seed(
            listOf(
                HabitSeed("Walk", doneOn = { true }),
                HabitSeed("Read", doneOn = { true }),
                HabitSeed("Meditate", doneOn = { false })
            )
        )

        showWeeklyReport()

        assertKeystoneShowsMessage(R.string.insights_keystone_empty)
    }

    @Test
    fun withHabitsThatDoNotAffectEachOther_tellsThatNoneStandsOut() {
        // Read is done on half of the days with Walk and on half of those without it, and the other way round.
        seed(
            listOf(
                HabitSeed("Walk", doneOn = { it % 2 == 0 }),
                HabitSeed("Read", doneOn = { it % 4 == 0 || it % 4 == 1 })
            )
        )

        showWeeklyReport()

        assertKeystoneShowsMessage(R.string.insights_keystone_none)
    }

    @Test
    fun withAHabitThatLiftsTheOthers_showsItWithItsRates() {
        seed(KeystoneScenario)

        showWeeklyReport()

        // Others done: 42 of 56 on Walk's days (75%), 14 of 56 on the other days (25%).
        assertKeystoneFound(name = "Walk", liftPoints = 50, percentWith = 75, percentWithout = 25)
    }

    // endregion

    // region Weeks the card is shown with

    @Test
    fun isShownWithTheLastAndTheCurrentWeek_butNotWithOlderOnes() {
        seed(KeystoneScenario)
        showWeeklyReport()

        // The report opens on the last week.
        assertKeystoneFound(name = "Walk", liftPoints = 50, percentWith = 75, percentWithout = 25)

        goToWeek(R.string.insights_week_next, label = context.getString(R.string.insights_week_this))
        assertKeystoneFound(name = "Walk", liftPoints = 50, percentWith = 75, percentWithout = 25)

        goToWeek(R.string.insights_week_previous, label = context.getString(R.string.insights_week_last))
        goToWeek(
            R.string.insights_week_previous,
            label = context.resources.getQuantityString(R.plurals.insights_week_ago, 2, 2)
        )
        assertKeystoneNotShown()

        goToWeek(R.string.insights_week_next, label = context.getString(R.string.insights_week_last))
        assertKeystoneFound(name = "Walk", liftPoints = 50, percentWith = 75, percentWithout = 25)
    }

    @Test
    fun comesRightAfterTheFocusOfTheWeek() {
        // Meditate is never done, so it needs attention, and the morning completions give the focus its advice.
        seed(KeystoneScenario + HabitSeed("Meditate", doneOn = { false }))
        showWeeklyReport()

        val focus = scrollTo(hasText(context.getString(R.string.insights_focus_title)))
        val keystone = scrollTo(hasText(context.getString(R.string.insights_keystone_title)))

        val focusTop = focus.fetchSemanticsNode().boundsInRoot.top
        val keystoneTop = keystone.fetchSemanticsNode().boundsInRoot.top
        assertTrue("The keystone ($keystoneTop) is expected below the focus ($focusTop)", keystoneTop > focusTop)
    }

    // endregion

    // region Updates

    @Test
    fun followsTheHistory_asHabitsAreCompletedAndTheHistoryIsCleared() {
        seed(KeystoneScenario.map { it.copy(doneOn = { false }) })
        showWeeklyReport()
        assertKeystoneShowsMessage(R.string.insights_keystone_empty)

        runBlocking { habitDao.getAllHabitsOnce().forEach { habit -> writeHistory(habit, KeystoneScenario) } }
        assertKeystoneFound(name = "Walk", liftPoints = 50, percentWith = 75, percentWithout = 25)

        runBlocking { habitDao.deleteAllDailyStates() }
        assertKeystoneShowsMessage(R.string.insights_keystone_empty)
    }

    // endregion

    // region Other pages

    @Test
    fun isNoLongerOnTheConsistencyPage() {
        seed(KeystoneScenario)

        val viewModel = ConsistencyDetailViewModel(SavedStateHandle(), getConsistencyRanking)
        composeRule.setContent {
            AppTheme { ConsistencyDetailScreen(onBack = {}, viewModel = viewModel) }
        }

        waitUntilExists(hasText(context.getString(R.string.insights_ranking_completed)))
        scrollToBottom()
        composeRule.onNodeWithText(context.getString(R.string.insights_keystone_title)).assertDoesNotExist()
    }

    // endregion

    // region Steps

    private fun showWeeklyReport() {
        val viewModel = WeeklyReportViewModel(SavedStateHandle(), getWeeklyReport, getFocus, getKeystoneHabit)
        composeRule.setContent {
            AppTheme { WeeklyReportScreen(onBack = {}, viewModel = viewModel) }
        }
        waitUntilExists(hasText(context.getString(R.string.insights_week_last)))
    }

    /**
     * Taps the week button described by [button], scrolling back up to it first, and waits for the
     * week with [label].
     */
    private fun goToWeek(@StringRes button: Int, label: String) {
        scrollTo(hasContentDescription(context.getString(button))).performClick()
        waitUntilExists(hasText(label))
    }

    // endregion

    // region Assertions

    /** Shows [message] in place of a keystone, and none of the other messages. */
    private fun assertKeystoneShowsMessage(@StringRes message: Int) {
        scrollTo(hasText(context.getString(message))).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.insights_keystone_title)).assertIsDisplayed()
        (KeystoneMessages - message).forEach { other ->
            composeRule.onNodeWithText(context.getString(other)).assertDoesNotExist()
        }
        composeRule.onNodeWithText(context.getString(R.string.insights_keystone_note)).assertDoesNotExist()
    }

    private fun assertKeystoneFound(name: String, liftPoints: Int, percentWith: Int, percentWithout: Int) {
        val caption = context.getString(R.string.insights_keystone_caption)

        scrollTo(hasText(name) and hasText(context.getString(R.string.insights_trend_points, liftPoints)))
            .assertIsDisplayed()
        scrollTo(figure(R.string.insights_keystone_with, percentWith, caption)).assertIsDisplayed()
        scrollTo(figure(R.string.insights_keystone_without, percentWithout, caption)).assertIsDisplayed()
        scrollTo(hasText(context.getString(R.string.insights_keystone_note))).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.insights_keystone_title)).assertIsDisplayed()
        KeystoneMessages.forEach { message ->
            composeRule.onNodeWithText(context.getString(message)).assertDoesNotExist()
        }
    }

    private fun assertKeystoneNotShown() {
        scrollToBottom()
        composeRule.onNodeWithText(context.getString(R.string.insights_keystone_title)).assertDoesNotExist()
        composeRule.onNodeWithText(context.getString(R.string.insights_keystone_note)).assertDoesNotExist()
    }

    /** A figure of the card: its label, its value in percent and its caption, read together. */
    private fun figure(@StringRes label: Int, percent: Int, caption: String): SemanticsMatcher =
        hasText(context.getString(label)) and
            hasText(context.getString(R.string.percent, percent)) and
            hasText(caption)

    // endregion

    // region Scrolling and waiting

    private val list: SemanticsNodeInteraction get() = composeRule.onNode(hasScrollAction())

    /**
     * Scrolls the lazy list to the node matching [matcher], waiting for it while the data loads,
     * since only items on screen exist in the tree.
     */
    private fun scrollTo(matcher: SemanticsMatcher): SemanticsNodeInteraction {
        composeRule.waitUntil(TimeoutMs) { runCatching { list.performScrollToNode(matcher) }.isSuccess }
        return composeRule.onNode(matcher)
    }

    private fun scrollToBottom() {
        repeat(BottomSwipes) { list.performTouchInput { swipeUp() } }
        composeRule.waitForIdle()
    }

    private fun waitUntilExists(matcher: SemanticsMatcher) {
        composeRule.waitUntil(TimeoutMs) { composeRule.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }
    }

    // endregion

    // region Data

    /**
     * A daily habit created [createdDaysAgo] days before [Today] and completed in the morning on
     * the days of the window that [doneOn] picks.
     */
    private data class HabitSeed(
        val name: String,
        val createdDaysAgo: Long = WindowDays + 14,
        val doneOn: (day: Int) -> Boolean
    )

    private fun seed(habits: List<HabitSeed>) = runBlocking {
        habits.forEach { seed ->
            val created = Today.minusDays(seed.createdDaysAgo)
            val id = habitDao.upsertHabit(
                Habit(
                    name = seed.name,
                    type = HabitType.BUILD,
                    durationInMinutes = null,
                    scheduledDays = 0b1111111,
                    iconCode = "⭐",
                    createdAt = created.atStartOfDay(Zone).toInstant().toEpochMilli(),
                    startDate = created.toString()
                )
            ).toInt()
            writeHistory(habitDao.getHabitOnce(id)!!, listOf(seed))
        }
    }

    /** Completes [habit] on the days its seed of [seeds], found by name, picks. */
    private suspend fun writeHistory(habit: Habit, seeds: Iterable<HabitSeed>) {
        val seed = seeds.first { it.name == habit.name }
        val created = Today.minusDays(seed.createdDaysAgo)
        (0 until WindowDays.toInt())
            .filter(seed.doneOn)
            .map { day -> Today.minusDays(WindowDays - day) }
            .filterNot { it.isBefore(created) }
            .forEach { date ->
                habitDao.upsertDailyState(
                    HabitDailyState(
                        habitId = habit.id,
                        date = date.toString(),
                        isCompleted = true,
                        completedCount = 1,
                        completedAtMs = date.atTime(CompletionTime).atZone(Zone).toInstant().toEpochMilli()
                    )
                )
            }
    }

    // endregion

    private class FixedAppClock(private val instant: Instant) : AppClock {
        override fun instant(): Instant = instant
        override fun zone(): ZoneId = Zone
        override fun elapsedRealtimeMs(): Long = 0L
    }

    private companion object {
        /** A Thursday, so that the last week, Nov 30 – Dec 6, lies wholly in the window. */
        val Today: LocalDate = LocalDate.of(2026, 12, 10)

        /** The zone habits are created in, as the app reads their creation day in it. */
        val Zone: ZoneId = ZoneId.systemDefault()

        /** The days the keystone looks back on. */
        const val WindowDays = 56L

        /** The messages the card shows when no habit stands out. */
        val KeystoneMessages = setOf(
            R.string.insights_keystone_empty,
            R.string.insights_keystone_rarely_missed,
            R.string.insights_keystone_none
        )

        val CompletionTime: LocalTime = LocalTime.of(8, 0)
        const val TimeoutMs = 5_000L
        const val BottomSwipes = 6

        /**
         * Walk lifts the others clearly: on its days Read and Water are done 42 times of 56, on
         * the other days 14 times of 56, 50 points apart. Read and Water each lift the others by
         * only 25 points, so Walk is the one that stands out.
         */
        val KeystoneScenario = listOf(
            HabitSeed("Walk", doneOn = { it % 2 == 0 }),
            HabitSeed("Read", doneOn = { (it % 2 == 0 && it % 8 != 0) || it % 8 == 1 }),
            HabitSeed("Water", doneOn = { (it % 2 == 0 && it % 8 != 2) || it % 8 == 3 })
        )
    }
}
