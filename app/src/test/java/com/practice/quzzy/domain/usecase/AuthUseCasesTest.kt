package com.practice.quzzy.domain.usecase

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.User
import com.practice.quzzy.domain.model.UserRole
import com.practice.quzzy.domain.repository.AuthRepository
import com.practice.quzzy.domain.usecase.auth.LoginUseCase
import com.practice.quzzy.domain.usecase.auth.RegisterUserUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthUseCasesTest {

    private class FakeAuthRepository : AuthRepository {
        var storedUser: User? = User(
            id = "u1",
            name = "Test User",
            email = "user@quzzy.app",
            mobileNumber = "9876543210",
            role = UserRole.USER
        )

        override fun observeCurrentUser(): Flow<User?> = flowOf(storedUser)

        override suspend fun signIn(
            email: String,
            password: String,
            expectedRole: UserRole
        ): Resource<User> {
            val user = storedUser ?: return Resource.Error("Not found")
            if (user.role != expectedRole) {
                return Resource.Error("Role mismatch")
            }
            return Resource.Success(user)
        }

        override suspend fun registerAccount(
            name: String,
            email: String,
            mobileNumber: String,
            password: String,
            role: UserRole
        ): Resource<User> {
            val newUser = User(
                id = "u2",
                name = name,
                email = email,
                mobileNumber = mobileNumber,
                role = role,
                adminId = if (role == UserRole.ADMIN) "ADM-TEST1234" else null
            )
            // Registration signs out immediately so login screen is shown next.
            storedUser = null
            return Resource.Success(newUser)
        }

        override suspend fun ensureAdminId(userId: String): Resource<String> =
            Resource.Success("ADM-TEST1234")

        override suspend fun getCurrentUser(): Resource<User?> = Resource.Success(storedUser)

        override suspend fun signOut() {
            storedUser = null
        }
    }

    @Test
    fun loginUseCase_rejectsInvalidEmail() = runBlocking {
        val useCase = LoginUseCase(FakeAuthRepository())
        val result = useCase("not-an-email", "secret123", UserRole.USER)
        assertTrue(result is Resource.Error)
    }

    @Test
    fun loginUseCase_rejectsShortPassword() = runBlocking {
        val useCase = LoginUseCase(FakeAuthRepository())
        val result = useCase("user@quzzy.app", "123", UserRole.USER)
        assertTrue(result is Resource.Error)
    }

    @Test
    fun loginUseCase_succeedsWhenRoleMatches() = runBlocking {
        val useCase = LoginUseCase(FakeAuthRepository())
        val result = useCase("user@quzzy.app", "secret123", UserRole.USER)
        assertTrue(result is Resource.Success)
        assertEquals(UserRole.USER, (result as Resource.Success).data.role)
    }

    @Test
    fun loginUseCase_failsWhenRoleMismatches() = runBlocking {
        val useCase = LoginUseCase(FakeAuthRepository())
        val result = useCase("user@quzzy.app", "secret123", UserRole.ADMIN)
        assertTrue(result is Resource.Error)
    }

    @Test
    fun registerUseCase_rejectsInvalidMobileNumber() = runBlocking {
        val useCase = RegisterUserUseCase(FakeAuthRepository())
        val result = useCase("Alice", "alice@quzzy.app", "12345", "secret123", "secret123", UserRole.USER)
        assertTrue(result is Resource.Error)
    }

    @Test
    fun registerUseCase_rejectsMismatchedPasswords() = runBlocking {
        val useCase = RegisterUserUseCase(FakeAuthRepository())
        val result = useCase("Alice", "alice@quzzy.app", "9876543210", "secret123", "secret456", UserRole.USER)
        assertTrue(result is Resource.Error)
    }

    @Test
    fun registerUseCase_createsUserWithoutAdminId() = runBlocking {
        val useCase = RegisterUserUseCase(FakeAuthRepository())
        val result = useCase("Alice", "alice@quzzy.app", "9876543210", "secret123", "secret123", UserRole.USER)
        assertTrue(result is Resource.Success)
        val user = (result as Resource.Success).data
        assertEquals(UserRole.USER, user.role)
        assertNull(user.adminId)
    }

    @Test
    fun registerUseCase_createsAdminWithUniqueAdminId() = runBlocking {
        val useCase = RegisterUserUseCase(FakeAuthRepository())
        val result = useCase("Bob Admin", "bob@quzzy.app", "9876543210", "secret123", "secret123", UserRole.ADMIN)
        assertTrue(result is Resource.Success)
        val admin = (result as Resource.Success).data
        assertEquals(UserRole.ADMIN, admin.role)
        assertNotNull(admin.adminId)
    }
}
