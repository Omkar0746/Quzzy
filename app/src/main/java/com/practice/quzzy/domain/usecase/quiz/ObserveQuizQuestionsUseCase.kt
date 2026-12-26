package com.practice.quzzy.domain.usecase.quiz

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.Question
import com.practice.quzzy.domain.repository.QuizRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveQuizQuestionsUseCase @Inject constructor(
    private val quizRepository: QuizRepository
) {
    operator fun invoke(quizId: String): Flow<Resource<List<Question>>> =
        quizRepository.observeQuestions(quizId)
}
