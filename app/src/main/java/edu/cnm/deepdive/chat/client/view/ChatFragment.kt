package edu.cnm.deepdive.chat.client.view

import android.os.Bundle
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.chat.client.R
import edu.cnm.deepdive.chat.client.databinding.FragmentChatBinding
import edu.cnm.deepdive.chat.client.viewmodel.UserViewModel

@AndroidEntryPoint
class ChatFragment : Fragment(R.layout.fragment_chat) {

    private val userViewModel: UserViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentChatBinding.bind(view)
        val navController = findNavController()
        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.chat, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                if (menuItem.itemId != R.id.sign_out) {
                    return false
                }
                userViewModel.signOut()
                return true
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
        userViewModel.user.observe(viewLifecycleOwner) { user ->
            if (user == null && navController.currentDestination?.id == R.id.chat_fragment) {
                navController.navigate(R.id.show_login_fragment)
            }
        }
        userViewModel.throwable.observe(viewLifecycleOwner) { failure ->
            if (failure != null && navController.currentDestination?.id == R.id.chat_fragment) {
                Snackbar.make(binding.root, R.string.authentication_failed, Snackbar.LENGTH_LONG)
                    .show()
            }
        }
    }

}