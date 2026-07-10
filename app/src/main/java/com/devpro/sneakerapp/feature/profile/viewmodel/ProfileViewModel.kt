package com.devpro.sneakerapp.feature.profile.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devpro.sneakerapp.core.network.NetworkResult
import com.devpro.sneakerapp.feature.profile.data.model.UserProfile
import com.devpro.sneakerapp.feature.profile.data.repository.ProfileRepository
import kotlinx.coroutines.launch

class ProfileViewModel : ViewModel() {
    private val repository = ProfileRepository()

    private val _userProfile = MutableLiveData<NetworkResult<UserProfile>>()
    val userProfile: LiveData<NetworkResult<UserProfile>> = _userProfile

    private val _updateProfile = MutableLiveData<NetworkResult<String>>()
    val updateProfile: LiveData<NetworkResult<String>> = _updateProfile

    fun getUserProfile() {
        _userProfile.value = NetworkResult.Loading()
        viewModelScope.launch {
            try {
                val userProfile = repository.getProfile()
                if (userProfile == null) {
                    _userProfile.value = NetworkResult.Error("Không lấy được thông tin người dùng")
                } else {
                    _userProfile.value = NetworkResult.Success(userProfile)
                }
            } catch (e: Exception) {
                _userProfile.value = NetworkResult.Error(e.message ?: "Lỗi tải dữ liệu")
            }
        }
    }
    fun updateProfile(fullName: String, phone: String, address: String){
        _updateProfile.value = NetworkResult.Loading()
        viewModelScope.launch {
            try {
                repository.updateProfile(fullName, phone, address)
                _updateProfile.value = NetworkResult.Success("Cập nhật thành công")
            } catch (e: Exception){
                _updateProfile.value = NetworkResult.Error(e.message ?: "Lỗi cập nhật")
            }
        }
    }
}
