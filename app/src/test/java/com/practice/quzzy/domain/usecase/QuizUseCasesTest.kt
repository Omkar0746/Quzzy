package com.practice.quzzy.domain.usecase

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.Question
import com.practice.quzzy.domain.model.Quiz
import com.practice.quzzy.domain.model.QuizAttempt
import com.practice.quzzy.domain.repository.AttemptRepository
import com.practice.quzzy.domain.repository.QuizRepository
import com.practice.quzzy.domain.usecase.attempt.CheckQuizAttemptedUseCase
import com.practice.quzzy.domain.usecase.quiz.AddQuestionUseCase
import com.practice.quzzy.domain.usecase.quiz.CreateQuizUseCase
import com.practice.quzzy.domain.usecase.quiz.VerifyQuizCodeUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizUseCasesTest {

    private class FakeQuizRepository : QuizRepository {
        override fun observeQuizzes(publishedOnly: Boolean): Flow<Resource<List<Quiz>>> =
            flowOf(Resource.Success(emptyList()))

        override fun observeQuizzesByAdminId(
            adminId: String,
            publishedOnly: Boolean
        ): Flow<Resource<List<Quiz>>> = flowOf(Resource.Success(emptyList()))

        override fun observeQuizzesByCreator(creatorUid: String): Flow<Resource<List<Quiz>>> =
            flowOf(Resource.Success(emptyList()))

        override suspend fun getQuizById(quizId: String): Resource<Quiz> =
            Resource.Error("Not implemented")

        override suspend fun findQuizByCode(quizCode: String): Resource<Quiz?> =
            Resource.Success(null)

        override suspend fun createQuiz(quiz: Quiz): Resource<String> = Resource.Success("q1")

        override suspend fun updateQuiz(quiz: Quiz): Resource<Unit> = Resource.Success(Unit)

        override suspend fun ensureQuizCode(quizId: String): Resource<String> =
            Resource.Success("QZ-TEST99")

        override suspend fun deleteQuiz(quizId: String): Resource<Unit> = Resource.Success(Unit)

        override fun observeQuestions(quizId: String): Flow<Resource<List<Question>>> =
            flowOf(Resource.Success(emptyList()))

        override suspend fun addQuestion(quizId: String, question: Question): Resource<String> =
            Resource.Success("qn1")

        override suspend fun updateQuestion(quizId: String, question: Question): Resource<Unit> =
            Resource.Success(Unit)

        override suspend fun deleteQuestion(quizId: String, questionId: String): Resource<Unit> =
            Resource.Success(Unit)
    }

    private class FakeAttemptRepository(
        private val attemptedPairs: Set<Pair<String, String>> = emptySet()
    ) : AttemptRepository {
        override suspend fun submitAttempt(attempt: QuizAttempt): Resource<String> =
            Resource.Success("${attempt.userId}_${attempt.quizId}")

        override suspend fun updateAttemptShift(attemptId: String, shift: String): Resource<Unit> =
            Resource.Success(Unit)

        override suspend fun getAttemptById(attemptId: String): Resource<QuizAttempt> =
            Resource.Error("Not implemented")

        override suspend fun hasUserAttemptedQuiz(userId: String, quizId: String): Resource<Boolean> =
            Resource.Success((userId to quizId) in attemptedPairs)

        override fun observeUserAttempts(userId: String): Flow<Resource<List<QuizAttempt>>> =
            flowOf(Resource.Success(emptyList()))

        override fun observeAttemptsByAdminId(adminId: String): Flow<Resource<List<QuizAttempt>>> =
            flowOf(Resource.Success(emptyList()))

        override fun observeAllAttempts(): Flow<Resource<List<QuizAttempt>>> =
            flowOf(Resource.Success(emptyList()))
    }

    @Test
    fun createQuizUseCase_rejectsBlankTitle() = runBlocking {
        val useCase = CreateQuizUseCase(FakeQuizRepository())
        val quiz = Quiz(
            title = "   ",
            description = "Desc",
            category = "Kotlin",
            durationMinutes = 10,
            createdBy = "admin1"
        )
        assertTrue(useCase(quiz) is Resource.Error)
    }

    @Test
    fun createQuizUseCase_rejectsNonPositiveDuration() = runBlocking {
        val useCase = CreateQuizUseCase(FakeQuizRepository())
        val quiz = Quiz(
            title = "Kotlin Basics",
            description = "Desc",
            category = "Kotlin",
            durationMinutes = 0,
            createdBy = "admin1"
        )
        assertTrue(useCase(quiz) is Resource.Error)
    }

    @Test
    fun addQuestionUseCase_rejectsBlankOptions() = runBlocking {
        val useCase = AddQuestionUseCase(FakeQuizRepository())
        val question = Question(
            quizId = "q1",
            text = "What is Kotlin?",
            options = listOf("Language", "", "OS", "DB"),
            correctOptionIndex = 0
        )
        assertTrue(useCase("q1", question) is Resource.Error)
    }

    @Test
    fun addQuestionUseCase_acceptsValidQuestion() = runBlocking {
        val useCase = AddQuestionUseCase(FakeQuizRepository())
        val question = Question(
            quizId = "q1",
            text = "What is Kotlin?",
            options = listOf("Language", "Framework", "OS", "DB"),
            correctOptionIndex = 0
        )
        assertTrue(useCase("q1", question) is Resource.Success)
    }

    @Test
    fun verifyQuizCodeUseCase_matchesCaseInsensitivelyAndTrimmed() {
        val useCase = VerifyQuizCodeUseCase()
        val quiz = Quiz(
            id = "q1",
            quizCode = "QZ-7K3M9P",
            title = "Kotlin",
            description = "",
            category = "Android",
            durationMinutes = 10,
            createdBy = "admin1",
            adminId = "ADM-12345678"
        )
        assertTrue(useCase(quiz, "  qz-7k3m9p ") is Resource.Success)
    }

    @Test
    fun verifyQuizCodeUseCase_rejectsWrongCode() {
        val useCase = VerifyQuizCodeUseCase()
        val quiz = Quiz(
            id = "q1",
            quizCode = "QZ-7K3M9P",
            title = "Kotlin",
            description = "",
            category = "Android",
            durationMinutes = 10,
            createdBy = "admin1",
            adminId = "ADM-12345678"
        )
        assertTrue(useCase(quiz, "QZ-WRONG1") is Resource.Error)
    }

    @Test
    fun checkQuizAttemptedUseCase_returnsTrueWhenAlreadySubmitted() = runBlocking {
        val useCase = CheckQuizAttemptedUseCase(
            FakeAttemptRepository(attemptedPairs = setOf("u1" to "q1"))
        )
        val attempted = useCase("u1", "q1")
        val notAttempted = useCase("u1", "q2")
        assertEquals(true, (attempted as Resource.Success).data)
        assertEquals(false, (notAttempted as Resource.Success).data)
    }

    @Test
    fun computePercentage_roundsHalfUp() {
        assertEquals(67, com.practice.quzzy.core.common.computePercentage(2, 3))
        assertEquals(33, com.practice.quzzy.core.common.computePercentage(1, 3))
        assertEquals(0, com.practice.quzzy.core.common.computePercentage(0, 0))
    }

    @Test
    fun formatUnansweredCount_handlesSingularAndPlural() {
        assertEquals("1 unanswered question", com.practice.quzzy.core.common.formatUnansweredCount(1))
        assertEquals("3 unanswered questions", com.practice.quzzy.core.common.formatUnansweredCount(3))
    }

    @Test
    fun updateQuestionUseCase_rejectsEmptyQuestionIdAndValidatesFields() = runBlocking {
        val useCase = com.practice.quzzy.domain.usecase.quiz.UpdateQuestionUseCase(FakeQuizRepository())
        val invalid = Question(id = "", quizId = "q1", text = "Q?", options = listOf("A", "B"), correctOptionIndex = 0)
        assertTrue(useCase("q1", invalid) is Resource.Error)

        val valid = Question(
            id = "qn1",
            quizId = "q1",
            text = "Updated Q?",
            options = listOf("A", "B", "C", "D"),
            correctOptionIndex = 2,
            imageBase64 = "abc123"
        )
        assertTrue(useCase("q1", valid) is Resource.Success)
    }

    @Test
    fun updateAttemptShiftUseCase_updatesValidAttempt() = runBlocking {
        val useCase = com.practice.quzzy.domain.usecase.attempt.UpdateAttemptShiftUseCase(FakeAttemptRepository())
        assertTrue(useCase("u1_q1", com.practice.quzzy.domain.model.ExamShift.EVENING) is Resource.Success)
        assertTrue(useCase("", com.practice.quzzy.domain.model.ExamShift.MORNING) is Resource.Error)
    }

    @Test
    fun findQuizByCodeUseCase_validatesBlankAndNormalizesCode() = runBlocking {
        val matchingQuiz = Quiz(
            id = "q1",
            quizCode = "QZ-ABC123",
            title = "Sample Quiz",
            description = "Sample description",
            category = "Android",
            durationMinutes = 10,
            createdBy = "admin1",
            isPublished = true
        )
        val capturingRepo = object : QuizRepository {
            var lastRequestedCode: String? = null
            override fun observeQuizzes(publishedOnly: Boolean) = flowOf(Resource.Success(emptyList<Quiz>()))
            override fun observeQuizzesByAdminId(adminId: String, publishedOnly: Boolean) = flowOf(Resource.Success(emptyList<Quiz>()))
            override fun observeQuizzesByCreator(creatorUid: String) = flowOf(Resource.Success(emptyList<Quiz>()))
            override suspend fun getQuizById(quizId: String): Resource<Quiz> = Resource.Error("Not implemented")
            override suspend fun findQuizByCode(quizCode: String): Resource<Quiz?> {
                lastRequestedCode = quizCode
                return Resource.Success(if (quizCode == matchingQuiz.quizCode) matchingQuiz else null)
            }
            override suspend fun createQuiz(quiz: Quiz) = Resource.Success("q1")
            override suspend fun updateQuiz(quiz: Quiz) = Resource.Success(Unit)
            override suspend fun ensureQuizCode(quizId: String) = Resource.Success("QZ-ABC123")
            override suspend fun deleteQuiz(quizId: String) = Resource.Success(Unit)
            override fun observeQuestions(quizId: String) = flowOf(Resource.Success(emptyList<Question>()))
            override suspend fun addQuestion(quizId: String, question: Question) = Resource.Success("qn1")
            override suspend fun updateQuestion(quizId: String, question: Question) = Resource.Success(Unit)
            override suspend fun deleteQuestion(quizId: String, questionId: String) = Resource.Success(Unit)
        }
        val useCase = com.practice.quzzy.domain.usecase.quiz.FindQuizByCodeUseCase(capturingRepo)
        assertTrue(useCase("   ") is Resource.Error)

        val result = useCase("  qz-abc123 ")
        assertEquals("QZ-ABC123", capturingRepo.lastRequestedCode)
        assertEquals(matchingQuiz, (result as Resource.Success).data)
    }
}
