package com.reynu.bkk.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.reynu.bkk.R
import com.reynu.bkk.data.FavoriteJobsStore
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class FavoritesFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_favorites, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val recycler = view.findViewById<RecyclerView>(R.id.favoritesRecycler)
        val empty = view.findViewById<TextView>(R.id.tvFavoritesEmpty)
        val adapter = LowonganAdapter { job ->
            DetailActivity.open(requireContext(), DetailActivity.TYPE_JOB, job.id)
        }

        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        val appContext = requireContext().applicationContext
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                FavoriteJobsStore.observe(appContext).collect { favorites ->
                    adapter.submitList(favorites)
                    empty.isVisible = favorites.isEmpty()
                    recycler.isVisible = favorites.isNotEmpty()
                }
            }
        }
    }
}
