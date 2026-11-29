package id.my.andrianation.movie.ui.main

import android.content.Intent
import android.graphics.Color
import android.net.ConnectivityManager
import android.os.Bundle
import android.view.View
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityOptionsCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.doOnLayout
import androidx.core.view.updatePadding
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import id.my.andrianation.movie.data.local.MovieDatabase
import id.my.andrianation.movie.data.model.Movie
import id.my.andrianation.movie.data.repository.MovieRepository
import id.my.andrianation.movie.data.retrofit.ApiConfig
import id.my.andrianation.movie.databinding.ActivityMainBinding
import id.my.andrianation.movie.ui.common.fadeVisible
import id.my.andrianation.movie.ui.detail.DetailActivity
import id.my.andrianation.movie.utils.AndroidConnectivityChecker
import id.my.andrianation.movie.utils.message
import kotlinx.coroutines.launch
import kotlin.jvm.java
import kotlin.math.max

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var layoutManager: GridLayoutManager
    private val viewModel: MainViewModel by viewModels {
        mainViewModelFactory(MovieRepository(
            ApiConfig.getApiService(),
            MovieDatabase.getInstance(this).movieDao(),
            AndroidConnectivityChecker(getSystemService(ConnectivityManager::class.java)),
            )
        )
    }
    private val adapter = MovieAdapter(onClick = ::openDetail, onRetry = { viewModel.retryLoadMore() })

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val listBottomPadding = binding.list.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            binding.header.updatePadding(top = bars.top, left = bars.left, right = bars.right)
            binding.list.updatePadding(bottom = bars.bottom + listBottomPadding)
            insets
        }

        val span = max(2, resources.configuration.screenWidthDp / 160)
        layoutManager = GridLayoutManager(this, span).apply {
            var spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                override fun getSpanSize(position: Int) = if (adapter.isFooter(position)) span else 1
            }
        }
        binding.list.layoutManager = layoutManager
        binding.list.adapter = adapter
        binding.list.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) { if (dy > 0) loadMoreIfNeeded() }
        })

        binding.searchInput.doAfterTextChanged { viewModel.onQueryChanged(it?.toString().orEmpty()) }
        binding.retry.setOnClickListener { viewModel.retry() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) { viewModel.state.collect(::render) }
        }
    }

    private fun render(state: MainUiState) {
        val success = state as? MainUiState.Success
        binding.progress.fadeVisible(state is MainUiState.Loading)
        binding.errorGroup.fadeVisible(state is MainUiState.Error)
        binding.list.fadeVisible(success?.movies?.isNotEmpty() == true)
        binding.empty.fadeVisible(success != null && success.movies.isEmpty())
        binding.offlineBanner.fadeVisible(success?.isOffline == true)
        (state as? MainUiState.Error)?.let { binding.errorText.text = it.type.message(this) }
        // Re-check after layout so a first page that doesn't fill the screen still loads more.
        adapter.submitList(success?.toRows().orEmpty()) { binding.list.doOnLayout { loadMoreIfNeeded() } }
    }

    private fun loadMoreIfNeeded() {
        if (shouldLoadMore(layoutManager.findLastVisibleItemPosition(), adapter.itemCount)) viewModel.loadMore()
    }

    private fun openDetail(movie: Movie, poster: View) {
        val intent = Intent(this, DetailActivity::class.java)
            .putExtra(DetailActivity.EXTRA_MOVIE_ID, movie.id)
            .putExtra(DetailActivity.EXTRA_POSTER_PATH, movie.posterPath)
            .putExtra(DetailActivity.EXTRA_TITLE, movie.title)
        val options = ActivityOptionsCompat.makeSceneTransitionAnimation(this, poster, poster.transitionName)
        startActivity(intent, options.toBundle())
    }
}