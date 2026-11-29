package id.my.andrianation.movie.ui.detail

import android.graphics.Color
import android.net.ConnectivityManager
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import id.my.andrianation.movie.R
import id.my.andrianation.movie.data.local.MovieDatabase
import id.my.andrianation.movie.data.repository.MovieRepository
import id.my.andrianation.movie.data.retrofit.ApiConfig
import id.my.andrianation.movie.databinding.ActivityReviewsBinding
import id.my.andrianation.movie.ui.common.fadeVisible
import id.my.andrianation.movie.utils.AndroidConnectivityChecker
import id.my.andrianation.movie.utils.message
import kotlinx.coroutines.launch

class ReviewsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityReviewsBinding
    private val movieId by lazy { intent.getIntExtra(EXTRA_MOVIE_ID, 0) }
    private val viewModel: DetailViewModel by viewModels {
        detailViewModelFactory(
            MovieRepository(
                ApiConfig.getApiService(),
                MovieDatabase.getInstance(this).movieDao(),
                AndroidConnectivityChecker(getSystemService(ConnectivityManager::class.java)),
            ),
            movieId,
        )
    }
    private val adapter = ReviewAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        binding = ActivityReviewsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setTitle(R.string.reviews)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val listBottomPadding = binding.list.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            binding.header.updatePadding(top = bars.top, left = bars.left, right = bars.right)
            binding.list.updatePadding(bottom = bars.bottom + listBottomPadding)
            insets
        }

        binding.list.adapter = adapter
        binding.retry.setOnClickListener { viewModel.retry() }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) { viewModel.state.collect(::render) }
        }
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }

    private fun render(state: DetailUiState) {
        val reviews = (state as? DetailUiState.Success)?.detail?.reviews?.results.orEmpty()
        binding.progress.fadeVisible(state is DetailUiState.Loading)
        binding.errorGroup.fadeVisible(state is DetailUiState.Error)
        binding.list.fadeVisible(reviews.isNotEmpty())
        binding.empty.fadeVisible(state is DetailUiState.Success && reviews.isEmpty())
        (state as? DetailUiState.Error)?.let { binding.errorText.text = it.type.message(this) }
        adapter.submit(reviews.newestFirst())
    }

    companion object {
        const val EXTRA_MOVIE_ID = "extra_movie_id"
    }
}