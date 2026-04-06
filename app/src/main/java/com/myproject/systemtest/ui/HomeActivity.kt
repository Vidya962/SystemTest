package com.myproject.systemtest.ui

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.myproject.systemtest.R
import com.myproject.systemtest.data.model.User
import com.myproject.systemtest.databinding.ActivityHomeBinding
import com.myproject.systemtest.ui.adapter.UserAdapter
import com.myproject.systemtest.ui.state.UiState
import com.myproject.systemtest.ui.viewmodel.AuthViewModel
import com.myproject.systemtest.ui.viewmodel.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private var currentQuery: String = ""

    private val viewModel: HomeViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()

    private val userAdapter: UserAdapter by lazy {
        UserAdapter(
            onFavoriteClicked = { user ->
                viewModel.toggleFavorite(user.id)
            },
            onItemClicked = { user ->
                viewModel.markAsViewed(user.id)
                Toast.makeText(this, getString(R.string.viewed_item, user.name), Toast.LENGTH_SHORT).show()
            }
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecycler()
        setupRefresh()
        observeUiState()

        viewModel.fetchUsers()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_home, menu)

        val searchItem = menu.findItem(R.id.action_search)
        val searchView = searchItem.actionView as SearchView
        searchView.queryHint = getString(R.string.search_hint)

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                currentQuery = query.orEmpty()
                viewModel.search(currentQuery)
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                currentQuery = newText.orEmpty()
                viewModel.search(currentQuery)
                return true
            }
        })

        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                authViewModel.logout()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = getString(R.string.toolbar_title)
    }

    private fun setupRecycler() {
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@HomeActivity)
            adapter = userAdapter

            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)

                    if (!recyclerView.canScrollVertically(1) && dy > 0) {
                        viewModel.loadNextPage(currentQuery)
                    }
                }
            })
        }
    }

    private fun setupRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.fetchUsers(forceRefresh = true)
        }
    }

    private fun observeUiState() {
        viewModel.uiState.observe(this) { state ->
            when (state) {
                UiState.Loading -> showLoading()
                is UiState.Success -> showData(state.data)
                is UiState.Error -> showError(state.message)
            }
        }
    }

    private fun showLoading() {
        binding.progressBar.visibility = android.view.View.VISIBLE
        binding.tvState.visibility = android.view.View.GONE
        binding.swipeRefresh.isRefreshing = false
    }

    private fun showData(data: List<User>) {
        binding.progressBar.visibility = android.view.View.GONE
        binding.tvState.visibility = android.view.View.GONE
        binding.swipeRefresh.isRefreshing = false
        userAdapter.submitList(data)
    }

    private fun showError(message: String) {
        binding.progressBar.visibility = android.view.View.GONE
        binding.swipeRefresh.isRefreshing = false
        if (userAdapter.currentList.isEmpty()) {
            binding.tvState.visibility = android.view.View.VISIBLE
            binding.tvState.text = message
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
