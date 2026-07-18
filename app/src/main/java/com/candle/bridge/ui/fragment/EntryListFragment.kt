package com.candle.bridge.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.candle.bridge.R
import com.candle.bridge.databinding.FragmentEntryListBinding
import com.candle.bridge.ui.adapter.EntryAdapter
import com.candle.bridge.ui.viewmodel.EntryType
import com.candle.bridge.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

class EntryListFragment : Fragment() {

    private var _binding: FragmentEntryListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by viewModels { MainViewModel.Factory }
    private lateinit var adapter: EntryAdapter

    /** 当前列表类型，由导航参数传入 */
    private val entryType: EntryType by lazy {
        val key = arguments?.getString("type") ?: EntryType.MOMENT.key
        EntryType.fromKey(key)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEntryListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupFab()
        observeEntries()
    }

    private fun setupRecyclerView() {
        adapter = EntryAdapter(
            onItemClick = { entry ->
                val direction = EntryListFragmentDirections
                    .actionEntryListToEntryEdit(entry.id, entryType.key)
                findNavController().navigate(direction)
            },
            onItemDelete = { entry ->
                viewModel.delete(entry)
            }
        )

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@EntryListFragment.adapter
        }
    }

    private fun setupFab() {
        binding.fabAdd.setOnClickListener {
            val direction = EntryListFragmentDirections
                .actionEntryListToEntryEdit(entryId = -1L, type = entryType.key)
            findNavController().navigate(direction)
        }
    }

    private fun observeEntries() {
        lifecycleScope.launch {
            viewModel.getEntriesByType(entryType.key).collect { entries ->
                adapter.submitList(entries)
                binding.tvEmpty.visibility = if (entries.isEmpty()) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
