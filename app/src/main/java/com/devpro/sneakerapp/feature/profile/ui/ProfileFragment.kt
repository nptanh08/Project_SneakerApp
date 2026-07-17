package com.devpro.sneakerapp.feature.profile.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.devpro.sneakerapp.R
import com.devpro.sneakerapp.core.network.NetworkResult
import com.devpro.sneakerapp.core.utils.Constants
import com.devpro.sneakerapp.feature.auth.ui.LoginActivity
import com.devpro.sneakerapp.feature.history.ui.HistoryOrderActivity
import com.devpro.sneakerapp.feature.profile.viewmodel.ProfileViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.firebase.auth.FirebaseAuth
import kotlinx.serialization.StringFormat
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale
import kotlin.getValue

class ProfileFragment : Fragment() {
    private lateinit var viewModel: ProfileViewModel
    private var currentName = ""
    private var currentPhone = ""
    private var currentAddress = ""
    private lateinit var btnEditProfile: MaterialCardView
    private lateinit var btnLogout: MaterialButton
    private lateinit var btnHistory: MaterialCardView
    private lateinit var btnAddress: View
    private lateinit var tvUserName: TextView
    private lateinit var tvJoinDate: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        btnLogout = view.findViewById(R.id.btnLogout)
        btnHistory = view.findViewById(R.id.btnCartHistory)
        btnEditProfile = view.findViewById(R.id.btnEditProfile)
        tvUserName = view.findViewById(R.id.tvUserName)
        tvJoinDate = view.findViewById(R.id.tvJoinDate)
        viewModel = ViewModelProvider(this)[ProfileViewModel::class.java]

        viewModel.userProfile.observe(viewLifecycleOwner) { result ->
            when (result) {
                is NetworkResult.Success -> {
                    result.data?.let { userProfile ->
                        tvUserName.text = userProfile.fullName
                        val getDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

                        tvJoinDate.text =
                            String.format("Thành viên từ ${getDate.format(Date(userProfile.createdAt))} ")
                        currentName = userProfile.fullName
                        currentPhone = userProfile.phone
                        currentAddress = userProfile.address

                        if (userProfile.avatarUrl.isNotEmpty()) {
                            view?.findViewById<android.widget.ImageView>(R.id.ivAvatar)?.let { iv ->
                                com.bumptech.glide.Glide.with(this@ProfileFragment)
                                    .load(userProfile.avatarUrl)
                                    .into(iv)
                            }
                        }

                        // Lưu vào SharedPreferences cho CheckoutActivity sử dụng (Task 3)
                        val sharedPreferences = requireContext().getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE)
                        sharedPreferences.edit().apply {
                            putString("userName", currentName)
                            putString("userPhone", currentPhone)
                            putString("userAddress", currentAddress)
                            apply()
                        }
                        
                        loadUserStats()
                    }
                }

                is NetworkResult.Error -> {
                    Toast.makeText(
                        context,
                        "Lỗi tải thông tin: ${result.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                is NetworkResult.Loading -> {
                    tvUserName.text = "Đang tải..."

                }
            }
        }

        setListener()


    }

    private fun loadUserStats() {
        val userID = FirebaseAuth.getInstance().currentUser?.uid ?: return
        com.google.firebase.firestore.FirebaseFirestore.getInstance().collection(Constants.COLLECTION_ORDERS)
            .whereEqualTo(Constants.USER_ID, userID)
            .get()
            .addOnSuccessListener { querySnapshot ->
                val orderCount = querySnapshot.size()
                val kPoints = orderCount * 100

                view?.findViewById<TextView>(R.id.tvOrderCount)?.text = orderCount.toString()
                view?.findViewById<TextView>(R.id.tvKPoints)?.text = kPoints.toString()

                val badgeTextView = view?.findViewById<TextView>(R.id.tvBadge)
                when {
                    kPoints >= 1000 -> badgeTextView?.text = "👑 PLATINUM"
                    kPoints >= 500 -> badgeTextView?.text = "⭐ GOLD"
                    kPoints >= 200 -> badgeTextView?.text = "🥈 SILVER"
                    else -> badgeTextView?.text = "🥉 MEMBER"
                }
            }
    }

    private fun setListener() {
        btnHistory.setOnClickListener {
            val intent = Intent(requireContext(), HistoryOrderActivity::class.java)
            startActivity(intent)
        }

        btnEditProfile.setOnClickListener {
            val intent = Intent(requireContext(), com.devpro.sneakerapp.feature.profile.ui.EditProfileActivity::class.java)
            intent.putExtra(Constants.EXTRA_NAME, currentName)
            intent.putExtra(Constants.EXTRA_PHONE, currentPhone)
            intent.putExtra("EXTRA_ADDRESS", currentAddress)
            startActivity(intent)
        }

        view?.findViewById<MaterialCardView>(R.id.cvAvatar)?.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "image/*"
            imagePickerLauncher.launch(intent)
        }

        view?.findViewById<android.view.View>(R.id.btnChangePassword)?.setOnClickListener {
            val intent = Intent(requireContext(), com.devpro.sneakerapp.feature.auth.ui.ChangePasswordActivity::class.java)
            startActivity(intent)
        }

        btnLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            Toast.makeText(requireContext(), "Đăng xuất thành công!", Toast.LENGTH_SHORT).show()
            val intent = Intent(requireActivity(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
        
        view?.findViewById<android.view.View>(R.id.btnSetting)?.setOnClickListener {
            val intent = Intent(requireContext(), com.devpro.sneakerapp.feature.profile.ui.SettingsActivity::class.java)
            startActivity(intent)
        }
    }

    private val imagePickerLauncher = registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val imageUri = result.data?.data
            if (imageUri != null) {
                uploadImageToFirebase(imageUri)
            }
        }
    }

    private fun uploadImageToFirebase(imageUri: android.net.Uri) {
        val userID = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val storageRef = com.google.firebase.storage.FirebaseStorage.getInstance().reference
            .child("avatars/$userID.jpg")

        Toast.makeText(context, "Đang tải ảnh lên...", Toast.LENGTH_SHORT).show()

        val stream = context?.contentResolver?.openInputStream(imageUri)
        if (stream == null) {
            Toast.makeText(context, "Không đọc được ảnh từ thiết bị!", Toast.LENGTH_SHORT).show()
            return
        }

        storageRef.putStream(stream)
            .addOnSuccessListener {
                storageRef.downloadUrl.addOnSuccessListener { uri ->
                    updateAvatarUrl(uri.toString())
                }.addOnFailureListener {
                    Toast.makeText(context, "Lỗi lấy link ảnh: ${it.message}", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {
                Toast.makeText(context, "Lỗi tải ảnh: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun updateAvatarUrl(url: String) {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        val userID = user.uid
        com.google.firebase.firestore.FirebaseFirestore.getInstance().collection(Constants.COLLECTION_USERS)
            .document(userID)
            .update("avatarUrl", url)
            .addOnSuccessListener {
                // Đồng bộ sang Firebase Auth Profile để HomeFragment lấy được bằng currentUser.photoUrl
                val profileUpdates = com.google.firebase.auth.UserProfileChangeRequest.Builder()
                    .setPhotoUri(android.net.Uri.parse(url))
                    .build()
                user.updateProfile(profileUpdates).addOnCompleteListener {
                    Toast.makeText(context, "Cập nhật ảnh thành công!", Toast.LENGTH_SHORT).show()
                    view?.findViewById<android.widget.ImageView>(R.id.ivAvatar)?.let {
                        com.bumptech.glide.Glide.with(this).load(url).into(it)
                    }
                }
            }
    }

    override fun onResume() {
        super.onResume()
        viewModel.getUserProfile()
    }

}