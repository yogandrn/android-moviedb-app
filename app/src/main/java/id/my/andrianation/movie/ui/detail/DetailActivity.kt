package id.my.andrianation.movie.ui.detail

import android.content.Intent
import android.graphics.Color
import android.net.ConnectivityManager
import android.os.Bundle
import android.view.ViewGroup
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.chip.Chip
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import id.my.andrianation.movie.R
import id.my.andrianation.movie.data.local.MovieDatabase
import id.my.andrianation.movie.data.model.MovieDetail
import id.my.andrianation.movie.data.model.Video
import id.my.andrianation.movie.data.model.Videos
import id.my.andrianation.movie.data.repository.MovieRepository
import id.my.andrianation.movie.data.retrofit.ApiConfig
import id.my.andrianation.movie.databinding.ActivityDetailBinding
import id.my.andrianation.movie.databinding.ItemCompanyBinding
import id.my.andrianation.movie.databinding.ItemInfoRowBinding
import id.my.andrianation.movie.ui.common.ImageUrl
import id.my.andrianation.movie.ui.common.fadeVisible
import id.my.andrianation.movie.ui.common.loadImage
import id.my.andrianation.movie.utils.AndroidConnectivityChecker
import id.my.andrianation.movie.utils.formatDate
import id.my.andrianation.movie.utils.formatRating
import id.my.andrianation.movie.utils.formatRuntime
import id.my.andrianation.movie.utils.formatUsd
import id.my.andrianation.movie.utils.message
import kotlinx.coroutines.launch

private const val PREVIEW_REVIEWS = 3
class DetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailBinding
    private val movieId by lazy { intent.getIntExtra(EXTRA_MOVIE_ID, 0) }
    private val viewModel: DetailViewModel by viewModels {
        detailViewModelFactory(
            MovieRepository(
                ApiConfig.getApiService(),
                MovieDatabase.getInstance(this).movieDao(),
                AndroidConnectivityChecker(getSystemService(ConnectivityManager::class.java)),
                ),
            movieId
        )
    }
    private val reviewAdapter = ReviewAdapter()
    private val videoAdapter = VideoAdapter(::playVideo)
    private var youTubePlayer: YouTubePlayer? = null
    private var currentVideo: Video? = null
    private var bound: MovieDetail? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        postponeEnterTransition()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            binding.toolbar.updateLayoutParams<ViewGroup.MarginLayoutParams> { topMargin = bars.top }
            binding.scroll.updatePadding(bottom = bars.bottom)
            insets
        }

        lifecycle.addObserver(binding.player)
        binding.videoList.adapter = videoAdapter
        binding.reviews.adapter = reviewAdapter
        binding.retry.setOnClickListener { viewModel.retry() }

        // Poster + title come from extras so they show instantly while loading.
        binding.poster.transitionName = "poster_$movieId"
        binding.title.text = intent.getStringExtra(EXTRA_TITLE)
        binding.poster.loadImage(ImageUrl.posterDetail(intent.getStringExtra(EXTRA_POSTER_PATH))) { startPostponedEnterTransition() }
        binding.root.postDelayed({ startPostponedEnterTransition() }, 500) // safety timeout

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) { viewModel.state.collect(::render) }
        }
    }

    // Default up-navigation would recreate MainActivity and lose the grid scroll position.
    override fun onSupportNavigateUp(): Boolean { finishAfterTransition(); return true }

    private fun render(state: DetailUiState) {
        binding.progress.fadeVisible(state is DetailUiState.Loading)
        binding.errorGroup.fadeVisible(state is DetailUiState.Error)
        binding.content.fadeVisible(state is DetailUiState.Success)
        when (state) {
            is DetailUiState.Error -> binding.errorText.text = state.type.message(this)
            is DetailUiState.Success -> bind(state.detail, state.isOffline)
            DetailUiState.Loading -> Unit
        }
    }

    private fun bind(d: MovieDetail, isOffline: Boolean) {
        if (bound == d) return
        bound = d
        binding.title.text = d.title
        binding.originalTitle.text = d.originalTitle
        binding.originalTitle.isVisible = d.originalTitle.isNotBlank() && d.originalTitle != d.title
        binding.tagline.text = d.tagline
        binding.tagline.isVisible = d.tagline.isNotBlank()
        binding.backdrop.loadImage(ImageUrl.backdrop(d.backdropPath))

        binding.info.text = listOf(
            getString(R.string.rating_votes, formatRating(d.voteAverage), d.voteCount),
            formatRuntime(d.runtime), formatDate(d.releaseDate), d.status,
        ).filter { it.isNotBlank() }.joinToString(" · ")
        binding.adultBadge.isVisible = d.adult

        d.genres.forEach { g -> binding.genres.addView(Chip(this).apply { text = g.name; isClickable = false }) }
        binding.overview.text = d.overview

        bindTrailer(d.videos, isOffline)
        bindDetails(d)

        binding.collectionSection.isVisible = d.collection != null
        d.collection?.let {
            binding.collectionName.text = it.name
            binding.collectionPoster.loadImage(ImageUrl.collectionPoster(it.posterPath))
        }

        binding.companiesSection.isVisible = d.productionCompanies.isNotEmpty()
        d.productionCompanies.forEach { c ->
            val row = ItemCompanyBinding.inflate(layoutInflater, binding.companies, false)
            row.name.text = c.name
            row.logo.isVisible = c.logoPath != null
            if (c.logoPath != null) row.logo.loadImage(ImageUrl.logo(c.logoPath))
            binding.companies.addView(row.root)
        }

        binding.reviewsHeader.text = getString(R.string.reviews_title, d.reviews.totalResults)
        reviewAdapter.submit(d.reviews.results.newestFirst().take(PREVIEW_REVIEWS))
        binding.noReviews.isVisible = d.reviews.results.isEmpty()
        binding.seeAllReviews.isVisible = d.reviews.results.isNotEmpty()
        binding.seeAllReviews.setOnClickListener {
            startActivity(Intent(this, ReviewsActivity::class.java).putExtra(ReviewsActivity.EXTRA_MOVIE_ID, movieId))
        }
    }

    private fun bindDetails(d: MovieDetail) {
        addRow(R.string.popularity, formatRating(d.popularity))
        addRow(R.string.original_language, d.originalLanguage.uppercase())
        addRow(R.string.spoken_languages, d.spokenLanguages.joinToString { it.englishName })
        addRow(R.string.origin_country, d.originCountries.joinToString())
        addRow(R.string.production_countries, d.productionCountries.joinToString { it.name })
        addRow(R.string.budget, formatUsd(d.budget))
        addRow(R.string.revenue, formatUsd(d.revenue))
        addRow(R.string.homepage, d.homepage)
        addRow(R.string.imdb, if (d.imdbId.isBlank()) "" else "https://www.imdb.com/title/${d.imdbId}")
    }

    private fun addRow(@StringRes label: Int, value: String) {
        if (value.isBlank()) return
        val row = ItemInfoRowBinding.inflate(layoutInflater, binding.details, false)
        row.label.setText(label)
        row.value.text = value
        binding.details.addView(row.root)
    }

    private fun bindTrailer(videos: Videos, isOffline: Boolean) {
        val primary = videos.primary
        binding.trailerSection.isVisible = primary != null
        if (primary == null) return
        if (isOffline) { binding.trailerOffline.isVisible = true; return }

        val playable = videos.results.filter { it.youtubeUrl != null }
        binding.videoList.isVisible = playable.size > 1
        videoAdapter.submit(playable, primary)
        currentVideo = primary
        binding.player.isVisible = true
        binding.player.initialize(object : AbstractYouTubePlayerListener() {
            override fun onReady(youTubePlayer: YouTubePlayer) {
                this@DetailActivity.youTubePlayer = youTubePlayer
                currentVideo?.let { youTubePlayer.loadVideo(it.key, 0f) }
            }
            override fun onError(youTubePlayer: YouTubePlayer, error: PlayerConstants.PlayerError) = showOpenInYouTube()
        })
    }

    private fun playVideo(video: Video) {
        currentVideo = video
        binding.openYoutube.isVisible = false
        youTubePlayer?.loadVideo(video.key, 0f)
    }

    private fun showOpenInYouTube() {
        binding.openYoutube.isVisible = true
        binding.openYoutube.setOnClickListener {
            currentVideo?.youtubeUrl?.let { startActivity(Intent(Intent.ACTION_VIEW, it.toUri())) }
        }
    }

    companion object {
        const val EXTRA_MOVIE_ID = "extra_movie_id"
        const val EXTRA_POSTER_PATH = "extra_poster_path"
        const val EXTRA_TITLE = "extra_title"
    }
}