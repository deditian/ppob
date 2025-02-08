package com.tian.ppob.ui.settings

import android.os.Bundle
import android.preference.PreferenceFragment
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProvider
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.SwitchPreferenceCompat
import com.tian.ppob.R
import com.tian.ppob.data.db.entities.ShoppingItem
import com.tian.ppob.data.viewModel.ShoppingViewModel
import com.tian.ppob.databinding.FragmentSettingsBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SettingsFragment : PreferenceFragmentCompat() {

   /* private var _binding: FragmentSettingsBinding? = null

    val viewModel : ShoppingViewModel by viewModels()

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!
*/

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.setting_preferences, rootKey)


        findPreference<Preference>("add_merchant")
            ?.setOnPreferenceClickListener  {
                Log.d("Preferences", "Notifications addMerchant")
                Toast.makeText(context, "Notifications addMerchant", Toast.LENGTH_SHORT).show()
                true
            }

        findPreference<Preference>("edit_merchant")
            ?.setOnPreferenceClickListener {

                true
            }

        findPreference<Preference>("add_category")
            ?.setOnPreferenceClickListener {

                true
            }

        findPreference<Preference>("add_produk")
            ?.setOnPreferenceClickListener {

                true
            }



        findPreference<SwitchPreferenceCompat>("my_switch_key")?.setOnPreferenceChangeListener { _, newValue ->
            Toast.makeText(requireContext(), "Switch diubah: $newValue", Toast.LENGTH_SHORT).show()
            true
        }
    }




/*    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val settingsViewModel =
            ViewModelProvider(this).get(SettingsViewModel::class.java)

        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        val root: View = binding.root

        val textView: TextView = binding.textSettings
        settingsViewModel.text.observe(viewLifecycleOwner) {
            textView.text = it
        }
        return root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

//        val item = ShoppingItem(
//            "qwe",
//            12
//        )
//        viewModel.viewModelUpsert(item)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }*/
}