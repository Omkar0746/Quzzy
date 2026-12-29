package com.practice.quzzy

import com.practice.quzzy.core.common.AdminIdGenerator
import com.practice.quzzy.core.common.QuizCodeGenerator
import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.Question
import com.practice.quzzy.domain.model.QuestionResponse
import com.practice.quzzy.domain.model.Quiz
import com.practice.quzzy.domain.model.QuizAttempt
import com.practice.quzzy.domain.model.User
import com.practice.quzzy.domain.model.UserRole
import com.practice.quzzy.domain.repository.AttemptRepository
import com.practice.quzzy.domain.repository.AuthRepository
import com.practice.quzzy.domain.repository.QuizRepository
import com.practice.quzzy.domain.usecase.attempt.CheckQuizAttemptedUseCase
import com.practice.quzzy.domain.usecase.attempt.GetAttemptByIdUseCase
import com.practice.quzzy.domain.usecase.attempt.ObserveAdminAttemptsUseCase
import com.practice.quzzy.domain.usecase.attempt.ObserveUserAttemptsUseCase
import com.practice.quzzy.domain.usecase.attempt.SubmitQuizAttemptUseCase
import com.practice.quzzy.domain.usecase.auth.LoginUseCase
import com.practice.quzzy.domain.usecase.auth.LogoutUseCase
import com.practice.quzzy.domain.usecase.auth.RegisterUserUseCase
import com.practice.quzzy.domain.usecase.auth.UpdateProfilePhotoUseCase
import com.practice.quzzy.domain.usecase.auth.UpdateProfileUseCase
import com.practice.quzzy.domain.usecase.quiz.AddQuestionUseCase
import com.practice.quzzy.domain.usecase.quiz.CreateQuizUseCase
import com.practice.quzzy.domain.usecase.quiz.GetQuizByIdUseCase
import com.practice.quzzy.domain.usecase.quiz.ObserveAdminQuizzesUseCase
import com.practice.quzzy.domain.usecase.quiz.ObserveQuizQuestionsUseCase
import com.practice.quzzy.domain.usecase.quiz.ObserveQuizzesByAdminIdUseCase
import com.practice.quzzy.domain.usecase.quiz.UpdateQuizUseCase
import com.practice.quzzy.domain.usecase.quiz.VerifyQuizCodeUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * End-to-end automated JVM unit tests covering the entire Quzzy flow using
 * in-memory fake repositories (no emulator or live Firebase writes required).
 */
class FullQuizFlowTest {

    // ---------- In-memory fake repositories ----------

    private class InMemoryAuthRepository : AuthRepository {
        private val accounts = mutableMapOf<String, Pair<User, String>>() // email -> (User, password)
        private val currentUserFlow = MutableStateFlow<User?>(null)
        private var idCounter = 1

        override fun observeCurrentUser(): Flow<User?> = currentUserFlow

        override suspend fun signIn(
            email: String,
            password: String,
            expectedRole: UserRole
        ): Resource<User> {
            val entry = accounts[email.lowercase()]
                ?: return Resource.Error("Account not found.")
            if (entry.second != password) {
                return Resource.Error("Incorrect password.")
            }
            if (entry.first.role != expectedRole) {
                return Resource.Error("Role mismatch.")
            }
            currentUserFlow.value = entry.first
            return Resource.Success(entry.first)
        }

        override suspend fun registerAccount(
            name: String,
            email: String,
            mobileNumber: String,
            password: String,
            role: UserRole
        ): Resource<User> {
            val key = email.lowercase()
            if (key in accounts) {
                return Resource.Error("Email already registered.")
            }
            val uid = "uid-${idCounter++}"
            val user = User(
                id = uid,
                name = name,
                email = email,
                mobileNumber = mobileNumber,
                role = role,
                adminId = if (role == UserRole.ADMIN) AdminIdGenerator.generate() else null,
                createdAt = System.currentTimeMillis()
            )
            accounts[key] = user to password
            // Matches real behavior: sign out immediately after account creation.
            currentUserFlow.value = null
            return Resource.Success(user)
        }

        override suspend fun continueWithGoogle(
            idToken: String,
            expectedRole: UserRole
        ): Resource<User> {
            val email = "google-${idToken.lowercase()}@quzzy.app"
            val existing = accounts[email]
            if (existing != null) {
                if (existing.first.role != expectedRole) {
                    return Resource.Error("Role mismatch.")
                }
                currentUserFlow.value = existing.first
                return Resource.Success(existing.first)
            }
            val uid = "uid-${idCounter++}"
            val user = User(
                id = uid,
                name = "Google User",
                email = email,
                mobileNumber = "",
                role = expectedRole,
                adminId = if (expectedRole == UserRole.ADMIN) AdminIdGenerator.generate() else null,
                createdAt = System.currentTimeMillis()
            )
            accounts[email] = user to ""
            currentUserFlow.value = user
            return Resource.Success(user)
        }

        override suspend fun ensureAdminId(userId: String): Resource<String> {
            val match = accounts.entries.firstOrNull { it.value.first.id == userId }
                ?: return Resource.Error("User not found.")
            val newId = AdminIdGenerator.generate()
            val updated = match.value.first.copy(adminId = newId)
            accounts[match.key] = updated to match.value.second
            if (currentUserFlow.value?.id == userId) {
                currentUserFlow.value = updated
            }
            return Resource.Success(newId)
        }

        override suspend fun updateProfile(
            userId: String,
            name: String,
            mobileNumber: String
        ): Resource<User> {
            val match = accounts.entries.firstOrNull { it.value.first.id == userId }
                ?: return Resource.Error("User not found.")
            val updated = match.value.first.copy(name = name, mobileNumber = mobileNumber)
            accounts[match.key] = updated to match.value.second
            if (currentUserFlow.value?.id == userId) {
                currentUserFlow.value = updated
            }
            return Resource.Success(updated)
        }

        override suspend fun updateProfilePhoto(
            userId: String,
            photoBase64: String?
        ): Resource<User> {
            val match = accounts.entries.firstOrNull { it.value.first.id == userId }
                ?: return Resource.Error("User not found.")
            val updated = match.value.first.copy(photoBase64 = photoBase64)
            accounts[match.key] = updated to match.value.second
            if (currentUserFlow.value?.id == userId) {
                currentUserFlow.value = updated
            }
            return Resource.Success(updated)
        }

        override suspend fun sendPasswordResetEmail(email: String): Resource<Unit> =
            Resource.Success(Unit)

        override suspend fun hasPasswordProvider(): Boolean = true

        override suspend fun createPasswordForCurrentUser(newPassword: String): Resource<Unit> =
            Resource.Success(Unit)

        override suspend fun changePassword(
            currentPassword: String,
            newPassword: String
        ): Resource<Unit> = Resource.Success(Unit)

        override suspend fun deleteAccount(password: String): Resource<Unit> {
            val current = currentUserFlow.value ?: return Resource.Error("No signed-in user.")
            val entry = accounts[current.email.lowercase()] ?: return Resource.Error("Not found.")
            if (entry.second != password) return Resource.Error("Incorrect password.")
            accounts.remove(current.email.lowercase())
            currentUserFlow.value = null
            return Resource.Success(Unit)
        }

        override suspend fun getCurrentUser(): Resource<User?> =
            Resource.Success(currentUserFlow.value)

        override suspend fun signOut() {
            currentUserFlow.value = null
        }
    }

    private class InMemoryQuizRepository : QuizRepository {
        private val quizzes = MutableStateFlow<Map<String, Quiz>>(emptyMap())
        private val questions = MutableStateFlow<Map<String, List<Question>>>(emptyMap())
        private var quizCounter = 1
        private var questionCounter = 1

        override fun observeQuizzes(publishedOnly: Boolean): Flow<Resource<List<Quiz>>> =
            quizzes.map { map ->
                val list = map.values.filter { !publishedOnly || it.isPublished }
                Resource.Success(list)
            }

        override fun observeQuizzesByAdminId(
            adminId: String,
            publishedOnly: Boolean
        ): Flow<Resource<List<Quiz>>> = quizzes.map { map ->
            val normalized = adminId.trim().uppercase()
            val list = map.values.filter {
                it.adminId.equals(normalized, ignoreCase = true) && (!publishedOnly || it.isPublished)
            }
            Resource.Success(list)
        }

        override fun observeQuizzesByCreator(creatorUid: String): Flow<Resource<List<Quiz>>> =
            quizzes.map { map ->
                Resource.Success(map.values.filter { it.createdBy == creatorUid })
            }

        override suspend fun getQuizById(quizId: String): Resource<Quiz> =
            quizzes.value[quizId]?.let { Resource.Success(it) }
                ?: Resource.Error("Quiz not found.")

        override suspend fun findQuizByCode(quizCode: String): Resource<Quiz?> {
            val normalized = quizCode.trim().uppercase()
            val match = quizzes.value.values.firstOrNull {
                it.isPublished && it.quizCode.equals(normalized, ignoreCase = true)
            }
            return Resource.Success(match)
        }

        override suspend fun createQuiz(quiz: Quiz): Resource<String> {
            val id = "quiz-${quizCounter++}"
            val code = quiz.quizCode.ifBlank { QuizCodeGenerator.generate() }.trim().uppercase()
            quizzes.value = quizzes.value + (id to quiz.copy(id = id, quizCode = code))
            return Resource.Success(id)
        }

        override suspend fun updateQuiz(quiz: Quiz): Resource<Unit> {
            val existing = quizzes.value[quiz.id] ?: return Resource.Error("Quiz not found.")
            // Mirrors QuizRepositoryImpl fix: never silently overwrite an existing quizCode.
            val preservedCode = quiz.quizCode.ifBlank { existing.quizCode }
            quizzes.value = quizzes.value + (quiz.id to quiz.copy(quizCode = preservedCode))
            return Resource.Success(Unit)
        }

        override suspend fun ensureQuizCode(quizId: String): Resource<String> {
            val existing = quizzes.value[quizId] ?: return Resource.Error("Quiz not found.")
            val newCode = QuizCodeGenerator.generate()
            quizzes.value = quizzes.value + (quizId to existing.copy(quizCode = newCode))
            return Resource.Success(newCode)
        }

        override suspend fun deleteQuiz(quizId: String): Resource<Unit> {
            quizzes.value = quizzes.value - quizId
            questions.value = questions.value - quizId
            return Resource.Success(Unit)
        }

        override fun observeQuestions(quizId: String): Flow<Resource<List<Question>>> =
            questions.map { map ->
                Resource.Success(map[quizId].orEmpty().sortedBy { it.orderIndex })
            }

        override suspend fun addQuestion(quizId: String, question: Question): Resource<String> {
            val qId = "question-${questionCounter++}"
            val currentList = questions.value[quizId].orEmpty()
            questions.value = questions.value + (quizId to currentList + question.copy(id = qId, quizId = quizId))
            quizzes.value[quizId]?.let { existingQuiz ->
                quizzes.value = quizzes.value + (quizId to existingQuiz.copy(questionCount = currentList.size + 1))
            }
            return Resource.Success(qId)
        }

        override suspend fun updateQuestion(quizId: String, question: Question): Resource<Unit> {
            val updated = questions.value[quizId].orEmpty().map {
                if (it.id == question.id) question else it
            }
            questions.value = questions.value + (quizId to updated)
            return Resource.Success(Unit)
        }

        override suspend fun deleteQuestion(quizId: String, questionId: String): Resource<Unit> {
            val updated = questions.value[quizId].orEmpty().filterNot { it.id == questionId }
            questions.value = questions.value + (quizId to updated)
            quizzes.value[quizId]?.let { existingQuiz ->
                quizzes.value = quizzes.value + (quizId to existingQuiz.copy(questionCount = updated.size))
            }
            return Resource.Success(Unit)
        }
    }

    private class InMemoryAttemptRepository : AttemptRepository {
        private val attempts = MutableStateFlow<Map<String, QuizAttempt>>(emptyMap())

        private fun docId(userId: String, quizId: String) = "${userId}_${quizId}"

        override suspend fun submitAttempt(attempt: QuizAttempt): Resource<String> {
            val id = docId(attempt.userId, attempt.quizId)
            if (id in attempts.value) {
                return Resource.Error(
                    "You have already completed this quiz. Each quiz can only be attempted once."
                )
            }
            attempts.value = attempts.value + (id to attempt.copy(id = id))
            return Resource.Success(id)
        }

        override suspend fun updateAttemptShift(attemptId: String, shift: String): Resource<Unit> {
            val existing = attempts.value[attemptId] ?: return Resource.Error("Attempt not found.")
            attempts.value = attempts.value + (attemptId to existing.copy(shift = shift))
            return Resource.Success(Unit)
        }

        override suspend fun getAttemptById(attemptId: String): Resource<QuizAttempt> =
            attempts.value[attemptId]?.let { Resource.Success(it) }
                ?: Resource.Error("Attempt not found.")

        override suspend fun hasUserAttemptedQuiz(userId: String, quizId: String): Resource<Boolean> =
            Resource.Success(docId(userId, quizId) in attempts.value)

        override fun observeUserAttempts(userId: String): Flow<Resource<List<QuizAttempt>>> =
            attempts.map { map -> Resource.Success(map.values.filter { it.userId == userId }) }

        override fun observeAttemptsByAdminId(adminId: String): Flow<Resource<List<QuizAttempt>>> =
            attempts.map { map ->
                Resource.Success(map.values.filter { it.adminId.equals(adminId, ignoreCase = true) })
            }

        override fun observeAllAttempts(): Flow<Resource<List<QuizAttempt>>> =
            attempts.map { map -> Resource.Success(map.values.toList()) }
    }

    // ---------- Full End-to-End Flow Tests ----------

    @Test
    fun fullFlow_adminCreatesAndPublishesQuiz_userFindsUnlocksTakesOnce() = runBlocking {
        val authRepo = InMemoryAuthRepository()
        val quizRepo = InMemoryQuizRepository()
        val attemptRepo = InMemoryAttemptRepository()

        val register = RegisterUserUseCase(authRepo)
        val login = LoginUseCase(authRepo)
        val logout = LogoutUseCase(authRepo)
        val createQuiz = CreateQuizUseCase(quizRepo)
        val updateQuiz = UpdateQuizUseCase(quizRepo)
        val getQuizById = GetQuizByIdUseCase(quizRepo)
        val addQuestion = AddQuestionUseCase(quizRepo)
        val observeQuestions = ObserveQuizQuestionsUseCase(quizRepo)
        val observeAdminQuizzes = ObserveAdminQuizzesUseCase(quizRepo)
        val observeQuizzesByAdminId = ObserveQuizzesByAdminIdUseCase(quizRepo)
        val verifyQuizCode = VerifyQuizCodeUseCase()
        val checkAttempted = CheckQuizAttemptedUseCase(attemptRepo)
        val submitAttempt = SubmitQuizAttemptUseCase(attemptRepo)
        val observeUserAttempts = ObserveUserAttemptsUseCase(attemptRepo)
        val observeAdminAttempts = ObserveAdminAttemptsUseCase(attemptRepo)

        // 1. Admin registers -> gets unique Admin ID & stays signed out (returns to Login)
        val adminReg = register(
            name = "Omkar Admin",
            email = "admin1@quzzy.app",
            mobileNumber = "9876543210",
            password = "password123",
            confirmPassword = "password123",
            role = UserRole.ADMIN
        )
        assertTrue(adminReg is Resource.Success)
        val createdAdmin = (adminReg as Resource.Success).data
        assertEquals(UserRole.ADMIN, createdAdmin.role)
        assertNotNull(createdAdmin.adminId)
        assertTrue(createdAdmin.adminId!!.startsWith("ADM-"))
        assertNull((authRepo.getCurrentUser() as Resource.Success).data)

        // 2. Admin cannot log in as USER, CAN log in as ADMIN
        assertTrue(login("admin1@quzzy.app", "password123", UserRole.USER) is Resource.Error)
        val adminLogin = login("admin1@quzzy.app", "password123", UserRole.ADMIN)
        assertTrue(adminLogin is Resource.Success)
        val admin = (adminLogin as Resource.Success).data

        // 3. Admin creates a quiz -> auto-generated Quiz ID (QZ-XXXXXX)
        val quizIdResult = createQuiz(
            Quiz(
                title = "Kotlin Basics",
                description = "Test your Kotlin knowledge",
                category = "Programming",
                durationMinutes = 10,
                createdBy = admin.id,
                adminId = admin.adminId!!
            )
        )
        assertTrue(quizIdResult is Resource.Success)
        val quizId = (quizIdResult as Resource.Success).data
        val originalQuiz = (getQuizById(quizId) as Resource.Success).data
        assertTrue(originalQuiz.quizCode.startsWith("QZ-"))

        // 4. Admin edits the quiz -> Quiz ID must NOT change (regression test for edit bug!)
        val editResult = updateQuiz(
            originalQuiz.copy(title = "Kotlin Fundamentals", quizCode = "")
        )
        assertTrue(editResult is Resource.Success)
        val afterEditQuiz = (getQuizById(quizId) as Resource.Success).data
        assertEquals("Kotlin Fundamentals", afterEditQuiz.title)
        assertEquals(originalQuiz.quizCode, afterEditQuiz.quizCode)

        // 5. Admin adds 2 MCQ questions & publishes quiz
        assertTrue(
            addQuestion(
                quizId,
                Question(
                    quizId = quizId,
                    text = "Which keyword declares an immutable variable in Kotlin?",
                    options = listOf("var", "val", "let", "const"),
                    correctOptionIndex = 1,
                    orderIndex = 0
                )
            ) is Resource.Success
        )
        assertTrue(
            addQuestion(
                quizId,
                Question(
                    quizId = quizId,
                    text = "Which function is the entry point of a Kotlin program?",
                    options = listOf("start()", "run()", "main()", "init()"),
                    correctOptionIndex = 2,
                    orderIndex = 1
                )
            ) is Resource.Success
        )

        val readyToPublish = (getQuizById(quizId) as Resource.Success).data
        assertEquals(2, readyToPublish.questionCount)
        assertTrue(updateQuiz(readyToPublish.copy(isPublished = true)) is Resource.Success)

        val adminQuizzes = (observeAdminQuizzes(admin.id).first() as Resource.Success).data
        assertEquals(1, adminQuizzes.size)
        logout()

        // 6. Normal User registers -> USER role, no Admin ID, stays signed out
        val userReg = register(
            name = "Priya Learner",
            email = "priya@quzzy.app",
            mobileNumber = "9123456789",
            password = "userpass123",
            confirmPassword = "userpass123",
            role = UserRole.USER
        )
        assertTrue(userReg is Resource.Success)
        val createdUser = (userReg as Resource.Success).data
        assertEquals(UserRole.USER, createdUser.role)
        assertNull(createdUser.adminId)

        // 7. User cannot log in as ADMIN, CAN log in as USER
        assertTrue(login("priya@quzzy.app", "userpass123", UserRole.ADMIN) is Resource.Error)
        val user = (login("priya@quzzy.app", "userpass123", UserRole.USER) as Resource.Success).data

        // 8. User searches quizzes by Admin ID (case-insensitive)
        val foundQuizzes = (observeQuizzesByAdminId(admin.adminId.lowercase()).first() as Resource.Success).data
        assertEquals(1, foundQuizzes.size)
        val quizForUser = foundQuizzes.first()

        // 9. User tries wrong Quiz ID -> rejected; enters valid Quiz ID -> unlocked
        assertTrue(verifyQuizCode(quizForUser, "QZ-WRONG9") is Resource.Error)
        assertTrue(verifyQuizCode(quizForUser, "  ${quizForUser.quizCode.lowercase()}  ") is Resource.Success)

        // 10. User has not attempted yet -> takes quiz & submits answers (1 right, 1 wrong = 1/2)
        assertEquals(false, (checkAttempted(user.id, quizForUser.id) as Resource.Success).data)
        val questions = (observeQuestions(quizForUser.id).first() as Resource.Success).data
        val selectedAnswers = mapOf(
            questions[0].id to 1, // correct ("val")
            questions[1].id to 0  // incorrect ("start()")
        )
        val responses = questions.map { q ->
            QuestionResponse(
                questionId = q.id,
                questionText = q.text,
                options = q.options,
                correctOptionIndex = q.correctOptionIndex,
                selectedOptionIndex = selectedAnswers[q.id]
            )
        }
        val score = responses.count { it.isCorrect }
        assertEquals(1, score)

        val submitResult = submitAttempt(
            QuizAttempt(
                quizId = quizForUser.id,
                quizTitle = quizForUser.title,
                adminId = quizForUser.adminId,
                userId = user.id,
                userName = user.name,
                score = score,
                totalQuestions = questions.size,
                submittedAt = System.currentTimeMillis(),
                responses = responses
            )
        )
        assertTrue(submitResult is Resource.Success)
        val savedAttemptId = (submitResult as Resource.Success).data
        assertEquals("${user.id}_${quizForUser.id}", savedAttemptId)

        // 11. Both User and Admin can inspect detailed question-by-question answer review
        val getAttemptById = GetAttemptByIdUseCase(attemptRepo)
        val review = (getAttemptById(savedAttemptId) as Resource.Success).data
        assertEquals(2, review.responses.size)
        assertTrue(review.responses[0].isCorrect)
        assertTrue(!review.responses[1].isCorrect)

        // 12. User updates profile name & photo
        val updateProfile = UpdateProfileUseCase(authRepo)
        val updatePhoto = UpdateProfilePhotoUseCase(authRepo)
        val renamedUser = (updateProfile(user.id, "Priya Updated", "9998887776") as Resource.Success).data
        assertEquals("Priya Updated", renamedUser.name)
        val withPhoto = (updatePhoto(user.id, "base64sample==") as Resource.Success).data
        assertEquals("base64sample==", withPhoto.photoBase64)

        // 13. User sees attempt in History & CANNOT attempt the same quiz a 2nd time
        val userHistory = (observeUserAttempts(user.id).first() as Resource.Success).data
        assertEquals(1, userHistory.size)
        assertEquals(1, userHistory.first().score)
        assertEquals(true, (checkAttempted(user.id, quizForUser.id) as Resource.Success).data)
        val secondAttempt = submitAttempt(
            QuizAttempt(
                quizId = quizForUser.id,
                quizTitle = quizForUser.title,
                adminId = quizForUser.adminId,
                userId = user.id,
                userName = user.name,
                score = 2,
                totalQuestions = questions.size
            )
        )
        assertTrue(secondAttempt is Resource.Error)

        // 14. Admin sees user's result in their own Admin Results tab
        val adminResults = (observeAdminAttempts(admin.adminId!!).first() as Resource.Success).data
        assertEquals(1, adminResults.size)
        assertEquals("Priya Learner", adminResults.first().userName)
        assertEquals(1, adminResults.first().score)
    }

    @Test
    fun multiAdminIsolation_usersAndAdminsOnlySeeScopedQuizzesAndResults() = runBlocking {
        val authRepo = InMemoryAuthRepository()
        val quizRepo = InMemoryQuizRepository()
        val attemptRepo = InMemoryAttemptRepository()

        val register = RegisterUserUseCase(authRepo)
        val login = LoginUseCase(authRepo)
        val createQuiz = CreateQuizUseCase(quizRepo)
        val updateQuiz = UpdateQuizUseCase(quizRepo)
        val getQuizById = GetQuizByIdUseCase(quizRepo)
        val observeByAdminId = ObserveQuizzesByAdminIdUseCase(quizRepo)
        val observeAdminAttempts = ObserveAdminAttemptsUseCase(attemptRepo)
        val submitAttempt = SubmitQuizAttemptUseCase(attemptRepo)

        // Admin A creates & publishes Quiz A
        val adminA = (register("Admin A", "a@quzzy.app", "9000000001", "pass123", "pass123", UserRole.ADMIN) as Resource.Success).data
        login("a@quzzy.app", "pass123", UserRole.ADMIN)
        val quizAId = (createQuiz(Quiz(title = "Quiz A", description = "", category = "Math", durationMinutes = 5, createdBy = adminA.id, adminId = adminA.adminId!!)) as Resource.Success).data
        val quizA = (getQuizById(quizAId) as Resource.Success).data
        updateQuiz(quizA.copy(isPublished = true))

        // Admin B creates & publishes Quiz B
        val adminB = (register("Admin B", "b@quzzy.app", "9000000002", "pass123", "pass123", UserRole.ADMIN) as Resource.Success).data
        login("b@quzzy.app", "pass123", UserRole.ADMIN)
        val quizBId = (createQuiz(Quiz(title = "Quiz B", description = "", category = "Science", durationMinutes = 5, createdBy = adminB.id, adminId = adminB.adminId!!)) as Resource.Success).data
        val quizB = (getQuizById(quizBId) as Resource.Success).data
        updateQuiz(quizB.copy(isPublished = true))

        // Searching Admin A's ID returns ONLY Quiz A
        val adminAQuizzes = (observeByAdminId(adminA.adminId!!).first() as Resource.Success).data
        assertEquals(listOf("Quiz A"), adminAQuizzes.map { it.title })

        // Submitting an attempt for Quiz A is visible ONLY to Admin A, NOT Admin B
        submitAttempt(QuizAttempt(quizId = quizAId, quizTitle = "Quiz A", adminId = adminA.adminId!!, userId = "u1", userName = "User 1", score = 1, totalQuestions = 1))
        assertEquals(1, (observeAdminAttempts(adminA.adminId!!).first() as Resource.Success).data.size)
        assertEquals(0, (observeAdminAttempts(adminB.adminId!!).first() as Resource.Success).data.size)
    }
}
