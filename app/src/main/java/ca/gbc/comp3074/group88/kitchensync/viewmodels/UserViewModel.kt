package ca.gbc.comp3074.group88.kitchensync.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.gbc.comp3074.group88.kitchensync.data.dao.UserDAO
import ca.gbc.comp3074.group88.kitchensync.models.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class UserViewModel(
    private val userDao: UserDAO
) : ViewModel() {

    val users: Flow<List<User>> = userDao.getAllUsers()

    fun addUser(user: User) {
        viewModelScope.launch {
            userDao.insertUser(user)
        }
    }

    fun updateUser(user: User) {
        viewModelScope.launch {
            userDao.updateUser(user)
        }
    }

    fun deleteUser(user: User) {
        viewModelScope.launch {
            userDao.deleteUser(user)
        }
    }

    fun getUserByID(userID: Int): Flow<User?> {
        return userDao.getUserByID(userID)
    }
}