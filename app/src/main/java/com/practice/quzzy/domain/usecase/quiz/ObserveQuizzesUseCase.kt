package com.practice.quzzy.domain.usecase.quiz

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.Quiz
import com.practice.quzzy.domain.repository.QuizRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveQuizzesUseCase @Inject constructor(
    private val quizRepository: QuizRepository
) {
    operator fun invoke(publishedOnly: Boolean): Flow<Resource<List<Quiz>>> =
        quizRepository.observeQuizzes(publishedOnly = publishedOnly)
}
