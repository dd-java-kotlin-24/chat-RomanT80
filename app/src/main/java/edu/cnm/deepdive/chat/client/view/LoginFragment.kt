package edu.cnm.deepdive.chat.client.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.chat.client.R
import edu.cnm.deepdive.chat.client.databinding.FragmentLoginBinding
import edu.cnm.deepdive.chat.client.viewmodel.UserViewModel

@AndroidEntryPoint
class LoginFragment : Fragment(R.layout.fragment_login) {

    private val userViewModel: UserViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentLoginBinding.bind(view)
        val navController = findNavController()
        binding.signIn.setOnClickListener {
            userViewModel.signIn(requireActivity())
        }
        userViewModel.user.observe(viewLifecycleOwner) { user ->
            if (user != null && navController.currentDestination?.id == R.id.login_fragment) {
                navController.navigate(R.id.show_chat_fragment)
            }
        }
        userViewModel.throwable.observe(viewLifecycleOwner) { failure ->
            if (failure != null && navController.currentDestination?.id == R.id.login_fragment) {
                Snackbar.make(binding.root, R.string.authentication_failed, Snackbar.LENGTH_LONG)
                    .show()
            }
        }
    }

}