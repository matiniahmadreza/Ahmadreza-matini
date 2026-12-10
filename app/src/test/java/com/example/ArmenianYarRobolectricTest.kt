package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.performTextInput
import com.example.data.ConversationCategory
import com.example.data.DifficultyLevel
import com.example.data.ExerciseType
import com.example.data.GrammarGroup
import com.example.data.LearningStatus
import com.example.data.LeitnerRating
import com.example.data.LeitnerScheduler
import com.example.data.VocabCategory
import com.example.data.VocabItem
import com.example.data.curriculum.ConversationCurriculum
import com.example.data.curriculum.ExploreCurriculum
import com.example.data.curriculum.GrammarCurriculum
import com.example.data.curriculum.ListeningAndTestsCurriculum
import com.example.data.curriculum.VocabularyCurriculum
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.GrammarScreen
import com.example.ui.screens.LeitnerScreen
import com.example.ui.screens.TestsScreen
import com.example.ui.screens.VocabularyScreen
import com.example.ui.theme.ArmenianYarTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ArmenianYarRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `curriculum covers all required categories and essential teaching rule triplets`() {
        val vocab = VocabularyCurriculum.preloadedVocabulary
        assertEquals(vocab.size, vocab.map { it.id }.distinct().size)
        VocabCategory.entries.forEach { cat ->
            assertTrue("Missing vocab category $cat", vocab.any { it.categoryEnum == cat })
        }
        vocab.forEach { item ->
            assertTrue("Blank armenian on ${item.id}", item.armenian.isNotBlank())
            assertTrue("Blank persianPronunciation on ${item.id}", item.persianPronunciation.isNotBlank())
            assertTrue("Blank persianMeaning on ${item.id}", item.persianMeaning.isNotBlank())
            assertTrue("Blank exampleArmenian on ${item.id}", item.exampleArmenian.isNotBlank())
            assertTrue("Blank examplePronunciation on ${item.id}", item.examplePronunciation.isNotBlank())
            assertTrue("Blank exampleTranslation on ${item.id}", item.exampleTranslation.isNotBlank())
        }

        val grammar = GrammarCurriculum.lessons
        GrammarGroup.entries.forEach { grp ->
            assertTrue("Missing grammar group $grp", grammar.any { it.group == grp })
        }
        grammar.forEach { lesson ->
            assertTrue(lesson.explanationPersian.isNotBlank())
            lesson.tables.flatMap { it.rows }.forEach { row ->
                assertTrue(row.armenian.isNotBlank() && row.persianPronunciation.isNotBlank())
            }
            lesson.examples.forEach { ex ->
                assertTrue(ex.armenian.isNotBlank() && ex.persianPronunciation.isNotBlank() && ex.persianTranslation.isNotBlank())
            }
            lesson.quizQuestions.forEach { q ->
                q.options.forEach { opt ->
                    assertTrue(opt.armenian.isNotBlank() && opt.persianPronunciation.isNotBlank())
                }
            }
        }

        val conversations = ConversationCurriculum.lessons
        ConversationCategory.entries.forEach { cat ->
            assertTrue("Missing conversation category $cat", conversations.any { it.category == cat })
        }
        conversations.forEach { conv ->
            conv.dialogue.forEach { line ->
                assertTrue(line.armenian.isNotBlank() && line.persianPronunciation.isNotBlank() && line.persianTranslation.isNotBlank())
            }
        }

        val tests = ListeningAndTestsCurriculum.testQuestions
        ExerciseType.entries.forEach { type ->
            assertTrue("Missing exercise type $type", tests.any { it.type == type })
        }

        val explore = ExploreCurriculum.preloadedResources
        listOf(DifficultyLevel.A1, DifficultyLevel.A2, DifficultyLevel.B1, DifficultyLevel.B2).forEach { lvl ->
            assertTrue("Missing explore level $lvl", explore.any { it.levelEnum == lvl })
        }
        explore.forEach { res ->
            assertTrue("Invalid URL on ${res.id}", res.url.startsWith("https://"))
        }
    }

    @Test
    fun `leitner scheduler moves cards between boxes 1 to 5 with real intervals`() {
        val now = 1_700_000_000_000L
        val dayMs = 24L * 60L * 60L * 1000L
        val card = VocabItem(
            id = "v_test",
            armenian = "Բարև",
            persianPronunciation = "بارِو",
            persianMeaning = "سلام",
            inLeitner = true,
            leitnerBox = 1,
            nextReviewEpochMs = now
        )

        val box2 = LeitnerScheduler.applyRating(card, LeitnerRating.REMEMBERED, now)
        assertEquals(2, box2.leitnerBox)
        assertEquals(now + 2 * dayMs, box2.nextReviewEpochMs)
        assertFalse(LeitnerScheduler.isDue(box2, now + dayMs))
        assertTrue(LeitnerScheduler.isDue(box2, now + 2 * dayMs))

        val box3 = LeitnerScheduler.applyRating(box2, LeitnerRating.REMEMBERED, now)
        assertEquals(3, box3.leitnerBox)
        assertEquals(now + 4 * dayMs, box3.nextReviewEpochMs)

        val box4 = LeitnerScheduler.applyRating(box3, LeitnerRating.REMEMBERED, now)
        assertEquals(4, box4.leitnerBox)
        assertEquals(now + 7 * dayMs, box4.nextReviewEpochMs)

        val box5 = LeitnerScheduler.applyRating(box4, LeitnerRating.EASY, now)
        assertEquals(5, box5.leitnerBox)
        assertEquals(LearningStatus.MASTERED.name, box5.learningStatus)
        assertEquals(now + 14 * dayMs, box5.nextReviewEpochMs)

        val reset = LeitnerScheduler.applyRating(box5, LeitnerRating.FORGOT, now)
        assertEquals(1, reset.leitnerBox)
        assertEquals(LearningStatus.LEARNING.name, reset.learningStatus)
        assertEquals(now + dayMs, reset.nextReviewEpochMs)
    }

    @Test
    fun `vocabulary screen search and add to leitner CUJ`() {
        var addedItem: VocabItem? = null
        val sample = VocabularyCurriculum.preloadedVocabulary.take(3)

        composeRule.setContent {
            ArmenianYarTheme {
                VocabularyScreen(
                    vocabulary = sample,
                    onSpeak = {},
                    onAddToLeitner = { addedItem = it },
                    onToggleFavorite = {},
                    onChangeStatus = { _, _ -> },
                    onSaveVocab = {},
                    onDeleteVocab = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("vocab_search_input").performTextInput(sample.first().armenian)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("vocab_card_${sample.first().id}").assertIsDisplayed()
        composeRule.onAllNodesWithTag("add_to_leitner_chip").onFirst().performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(sample.first().id, addedItem?.id)
    }

    @Test
    fun `leitner screen reveal and rate card CUJ`() {
        var reviewedRating: LeitnerRating? = null
        val card = VocabularyCurriculum.preloadedVocabulary.first().copy(
            inLeitner = true,
            leitnerBox = 1,
            nextReviewEpochMs = 0L
        )

        composeRule.setContent {
            ArmenianYarTheme {
                LeitnerScreen(
                    vocabulary = listOf(card),
                    onReviewCard = { _, rating -> reviewedRating = rating },
                    onAddSuggestedWords = {},
                    onSpeak = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("leitner_reveal_btn").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("تلفظ فارسی: ${card.persianPronunciation}").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("leitner_remembered_btn").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(LeitnerRating.REMEMBERED, reviewedRating)
    }

    @Test
    fun `grammar lesson open and complete quiz CUJ`() {
        val lesson = GrammarCurriculum.lessons.first()
        var completedId: String? = null

        composeRule.setContent {
            ArmenianYarTheme {
                GrammarScreen(
                    lessons = listOf(lesson),
                    completedIds = emptyList(),
                    initialLessonId = lesson.id,
                    onOpenLesson = {},
                    onCompleteLesson = { completedId = it },
                    onSpeak = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("grammar_detail_list").performScrollToKey("grammar_quiz_card")
        composeRule.waitForIdle()
        repeat(lesson.quizQuestions.size) {
            composeRule.onNodeWithTag("grammar_option_0").performScrollTo().performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("grammar_next_question_btn").performScrollTo().performClick()
            composeRule.waitForIdle()
        }
        assertEquals(lesson.id, completedId)
    }

    @Test
    fun `tests screen enforces one question at a time and records quiz result`() {
        val singleQuestion = listOf(ListeningAndTestsCurriculum.testQuestions.first())
        var savedScore: Int? = null

        composeRule.setContent {
            ArmenianYarTheme {
                TestsScreen(
                    questions = singleQuestion,
                    adaptiveQuestion = null,
                    isGeneratingAiQuestion = false,
                    onGenerateAiQuestion = {},
                    onClearAdaptiveQuestion = {},
                    onSpeak = {},
                    onSaveQuizResult = { _, _, _, correct, _ -> savedScore = correct }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("test_option_0").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("test_submit_btn").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("آفرین! پاسخ کاملاً درست است.").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("test_next_btn").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(1, savedScore)
    }

    @Test
    fun `explore screen save resource and save personal note CUJ`() {
        val firstRes = ExploreCurriculum.preloadedResources.first()
        var toggledSave = false
        var savedNote = ""

        composeRule.setContent {
            ArmenianYarTheme {
                ExploreScreen(
                    resources = listOf(firstRes),
                    onToggleSave = { toggledSave = true },
                    onUpdateProgress = { _, _, _, note -> savedNote = note },
                    onAddCustomResource = { _, _, _, _, _, _ -> }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("explore_save_${firstRes.id}").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(toggledSave)

        composeRule.onNodeWithTag("explore_note_btn_${firstRes.id}").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("explore_note_input").performTextInput("پادکست عالی برای سطح مبتدی")
        composeRule.onNodeWithTag("explore_note_save_btn").performClick()
        composeRule.waitForIdle()
        assertEquals("پادکست عالی برای سطح مبتدی", savedNote)
    }
}
