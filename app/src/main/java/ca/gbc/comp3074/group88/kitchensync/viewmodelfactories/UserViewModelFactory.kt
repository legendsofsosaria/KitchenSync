package ca.gbc.comp3074.group88.kitchensync.viewmodelfactories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ca.gbc.comp3074.group88.kitchensync.data.dao.UserDAO
import ca.gbc.comp3074.group88.kitchensync.viewmodels.UserViewModel

class UserViewModelFactory(private val userDao: UserDAO) :
    ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(UserViewModel::class.java)) {
            return UserViewModel(userDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}