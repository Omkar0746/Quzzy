package com.practice.quzzy.domain.usecase

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.Question
import com.practice.quzzy.domain.model.Quiz
import com.practice.quzzy.domain.repository.QuizRepository
import com.practice.quzzy.domain.usecase.quiz.AddQuestionUseCase
import com.practice.quzzy.domain.usecase.quiz.CreateQuizUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizUseCasesTest {

    private class FakeQuizRepository : QuizRepository {
        override fun observeQuizzes(publishedOnly: Boolean): Flow<Resource<List<Quiz>>> =
            flowOf(Resource.Success(emptyList()))

        override suspend fun getQuizById(quizId: String): Resource<Quiz> =
            Resource.Error("Not implemented")

        override suspend fun createQuiz(quiz: Quiz): Resource<String> = Resource.Success("q1")

        override suspend fun updateQuiz(quiz: Quiz): Resource<Unit> = Resource.Success(Unit)

        override suspend fun deleteQuiz(quizId: String): Resource<Unit> = Resource.Success(Unit)

        override fun observeQuestions(quizId: String): Flow<Resource<List<Question>>> =
            flowOf(Resource.Success(emptyList()))

        override suspend fun addQuestion(quizId: String, question: Question): Resource<String> =
            Resource.Success("qn1")

        override suspend fun deleteQuestion(quizId: String, questionId: String): Resource<Unit> =
            Resource.Success(Unit)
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
}
