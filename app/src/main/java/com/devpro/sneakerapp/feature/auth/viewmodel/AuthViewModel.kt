package com.devpro.sneakerapp.feature.auth.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devpro.sneakerapp.core.network.NetworkResult
import com.devpro.sneakerapp.feature.auth.data.repository.AuthRepository
import com.devpro.sneakerapp.feature.profile.data.repository.ProfileRepository
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    val repository = AuthRepository()
    private val _registerUser = MutableLiveData<NetworkResult<String>>()

    // tại sao lại là string
    val registerUser: LiveData<NetworkResult<String>> = _registerUser

    private val _loginUsser = MutableLiveData<NetworkResult<String>>()

    // Giải thích: Là String vì data trả về chỉ là một câu thông báo "Success" hoặc "Đăng nhập thành công"
    val loginUsser: LiveData<NetworkResult<String>> = _loginUsser

    public fun register(email: String, pass: String, name: String, phone: String) {
        _registerUser.value = NetworkResult.Loading()
        viewModelScope.launch {
            try {
                repository.registerUser(email, pass, name, phone)
                _registerUser.value = NetworkResult.Success("Success")
            } catch (e: Exception) {
                _registerUser.value = NetworkResult.Error(e.message.toString())
            }
        }
    }

    public fun login(email: String, pass: String){
        _loginUsser.value = NetworkResult.Loading()
        viewModelScope.launch {
            try {
                repository.loginUser(email, pass)
                _loginUsser.value = NetworkResult.Success("Success")
            } catch (e: Exception) {
                _loginUsser.value = NetworkResult.Error(e.message.toString())
            }
        }
    }
}