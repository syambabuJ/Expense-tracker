package com.example.expensetracker.repository

import com.example.expensetracker.firebase.AuthManager
import com.example.expensetracker.firebase.DatabaseManager
import com.example.expensetracker.models.UserModel
import com.example.expensetracker.utils.DateHelper
import com.example.expensetracker.utils.SharedPrefManager
import kotlinx.coroutines.tasks.await

class UserRepository private constructor(
    private val authManager: AuthManager,
    private val databaseManager: DatabaseManager,
    private val sharedPrefManager: SharedPrefManager
) {

    companion object {
        @Volatile
        private var instance: UserRepository? = null

        fun getInstance(
            authManager: AuthManager,
            databaseManager: DatabaseManager,
            sharedPrefManager: SharedPrefManager
        ): UserRepository {
            return instance ?: synchronized(this) {
                instance ?: UserRepository(authManager, databaseManager, sharedPrefManager).also { instance = it }
            }
        }
    }

    val currentUserId: String?
        get() = authManager.currentUserId

    val isLoggedIn: Boolean
        get() = authManager.isUserLoggedIn()

    suspend fun signUp(email: String, password: String, name: String): Result<UserModel> {
        return try {
            val result = authManager.signUp(email, password)
            result.onSuccess { firebaseUser ->
                val user = UserModel(
                    uid = firebaseUser.uid,
                    email = email,
                    name = name,
                    createdAt = DateHelper.getCurrentDate(),
                    currency = sharedPrefManager.getCurrency()
                )

                // Save user data to database
                databaseManager.reference
                    .child("users")
                    .child(firebaseUser.uid)
                    .child("profile")
                    .setValue(user)
                    .await()

                sharedPrefManager.saveUserId(firebaseUser.uid)
                Result.success(user)
            }.onFailure {
                Result.failure(it)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signIn(email: String, password: String): Result<UserModel> {
        return try {
            val result = authManager.signIn(email, password)
            result.onSuccess { firebaseUser ->
                sharedPrefManager.saveUserId(firebaseUser.uid)
                // Fetch user data from database
                val snapshot = databaseManager.reference
                    .child("users")
                    .child(firebaseUser.uid)
                    .child("profile")
                    .get()
                    .await()

                val user = snapshot.getValue(UserModel::class.java) ?: UserModel(
                    uid = firebaseUser.uid,
                    email = email,
                    name = "",
                    createdAt = DateHelper.getCurrentDate()
                )

                Result.success(user)
            }.onFailure {
                Result.failure(it)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun signOut() {
        authManager.signOut()
        sharedPrefManager.clearUserId()
    }

    suspend fun resetPassword(email: String): Result<Void> {
        return authManager.resetPassword(email)
    }

    suspend fun saveUserCurrency(currency: String): Result<Unit> {
        val uid = currentUserId ?: return Result.failure(Exception("User not logged in"))
        sharedPrefManager.saveCurrency(currency)
        return databaseManager.saveUserCurrency(uid, currency)
    }

    suspend fun getUserCurrency(): String {
        val uid = currentUserId ?: return sharedPrefManager.getCurrency()
        val result = databaseManager.getUserCurrency(uid)
        return result.getOrElse { sharedPrefManager.getCurrency() }
    }
}