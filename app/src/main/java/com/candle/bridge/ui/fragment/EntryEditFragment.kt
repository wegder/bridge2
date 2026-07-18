package com.candle.bridge.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.candle.bridge.R
import com.candle.bridge.data.entity.Entry
import com.candle.bridge.databinding.FragmentEntryEditBinding
import com.candle.bridge.ui.viewmodel.EntryType
import com.candle.bridge.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

class EntryEditFragment : Fragment() {

    private var _binding: FragmentEntryEditBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by viewModels { MainViewModel.Factory }
    private val args: EntryEditFragmentArgs by navArgs()

    private val entryType: EntryType by lazy { EntryType.fromKey(args.type) }
    private val entryId: Long get() = args.entryId
    private var isEditMode = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEntryEditBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        isEditMode = entryId > 0
        configureUiForType()
        setupToolbar()
        setupSaveButton()

        if (isEditMode) {
            loadEntry()
        }
    }

    private fun configureUiForType() {
        when (entryType) {
            EntryType.MOMENT -> {
                binding.toolbar.title = if (isEditMode) "编辑动态" else "写动态"
                binding.tilTitle.visibility = View.GONE
                binding.tilRecipient.visibility = View.GONE
                binding.tilProjectName.visibility = View.GONE
            }
            EntryType.NOTE -> {
                binding.toolbar.title = if (isEditMode) "编辑札记" else "写札记"
                binding.tilRecipient.visibility = View.GONE
                binding.tilProjectName.visibility = View.GONE
            }
            EntryType.LETTER -> {
                binding.toolbar.title = if (isEditMode) "编辑未寄信" else "写未寄信"
                binding.tilProjectName.visibility = View.GONE
            }
            EntryType.PROJECT_LOG -> {
                binding.toolbar.title = if (isEditMode) "编辑项目日志" else "写项目日志"
                binding.tilRecipient.visibility = View.GONE
            }
        }
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupSaveButton() {
        binding.btnSave.setOnClickListener {
            saveEntry()
        }
    }

    private fun loadEntry() {
        lifecycleScope.launch {
            val entry = viewModel.getEntryById(entryId)
            entry?.let {
                binding.etTitle.setText(it.title ?: "")
                binding.etContent.setText(it.content)
                binding.etRecipient.setText(it.recipient ?: "")
                binding.etProjectName.setText(it.projectName ?: "")
            }
        }
    }

    private fun saveEntry() {
        val title = binding.etTitle.text.toString().trim().ifEmpty { null }
        val content = binding.etContent.text.toString().trim()
        val recipient = binding.etRecipient.text.toString().trim().ifEmpty { null }
        val projectName = binding.etProjectName.text.toString().trim().ifEmpty { null }

        if (content.isEmpty()) {
            Toast.makeText(requireContext(), "写点什么吧。", Toast.LENGTH_SHORT).show()
            return
        }

        if (isEditMode) {
            lifecycleScope.launch {
                val existing = viewModel.getEntryById(entryId)
                existing?.let {
                    viewModel.update(
                        it.copy(
                            title = title,
                            content = content,
                            recipient = recipient,
                            projectName = projectName,
                            syncStatus = "pending_sync"
                        )
                    )
                }
                findNavController().navigateUp()
            }
        } else {
            val entry = Entry(
                type = entryType.key,
                title = title,
                content = content,
                recipient = recipient,
                projectName = projectName
            )
            viewModel.insert(entry) { _ ->
                findNavController().navigateUp()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
