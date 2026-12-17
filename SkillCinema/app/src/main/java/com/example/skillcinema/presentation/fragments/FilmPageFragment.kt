package com.example.skillcinema.presentation.fragments

import android.animation.LayoutTransition
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.example.skillcinema.R
import com.example.skillcinema.App
import com.example.skillcinema.presentation.fragments.BundleKeys.ID
import com.example.skillcinema.data.MovieDataDTO
import com.example.skillcinema.data.StaffListDTO
import com.example.skillcinema.data.constants.GalleryImageTypes
import com.example.skillcinema.data.constants.filmfilters.FilmProfessionFilter
import com.example.skillcinema.data.constants.filmfilters.FilmTypeFilter
import com.example.skillcinema.databinding.FragmentFilmPageBinding
import com.example.skillcinema.entity.CollectionListFilms
import com.example.skillcinema.entity.FilmEntity
import com.example.skillcinema.presentation.DataViewModel
import com.example.skillcinema.presentation.FilmPageViewModel
import com.example.skillcinema.presentation.FilmUiState
import com.example.skillcinema.presentation.MainViewModel
import com.example.skillcinema.presentation.adapters.AdapterForFilmPage
import com.example.skillcinema.presentation.adapters.AdapterForGallery
import com.example.skillcinema.presentation.adapters.AdapterForSimilars
import com.example.skillcinema.presentation.fragments.BottomSheetKeys.BOTTOM_SHEET_TAG
import com.example.skillcinema.presentation.fragments.BottomSheetKeys.SHEET_ERROR
import kotlinx.coroutines.launch

class FilmPageFragment : Fragment() {

    private var _binding: FragmentFilmPageBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by viewModels {
        (activity?.application as App).component.mainViewModelFactory()
    }

    private val dataViewModel: DataViewModel by activityViewModels {
        (activity?.application as App).component.dataViewModelFactory()
    }

    private val filmPageViewModel: FilmPageViewModel by viewModels {
        (activity?.application as App).component.filmPageViewModelFactory()
    }

    private lateinit var adapterActors: AdapterForFilmPage

    private lateinit var adapterStaff: AdapterForFilmPage

    private lateinit var adapterGallery: AdapterForGallery

    private lateinit var adapterSimilars: AdapterForSimilars

    private lateinit var movie: MovieDataDTO

    private var isCollapsed = true

    val args: FilmPageFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFilmPageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        filmPageViewModel.loadMovie(args.kinopoiskID)

        binding.headerBackButton.setOnClickListener {
            findNavController().popBackStack()
        }

        context?.let { context ->
            if (checkForInternet(context)) {

                viewLifecycleOwner.lifecycleScope.launch {
                    viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                        launch {
                            filmPageViewModel.filmUiState.collect { state ->

                                when (state) {
                                    is FilmUiState.Initial -> Unit
                                    is FilmUiState.Loading -> Unit
                                    is FilmUiState.Success<MovieDataDTO> -> {
                                        movie = state.movie

                                        val watched = FilmEntity(
                                            id = movie.kinopoiskId,
                                            posterUrl = movie.posterUrl,
                                            nameRu = movie.nameRu ?: movie.nameEn ?: getString(R.string.unknown),
                                            genre = movie.genres.first().genre,
                                            rating = movie.ratingKinopoisk
                                        )

                                        viewModel.insertFilm(watched)
                                    }
                                    is FilmUiState.Error -> Unit
                                }

                            }
                        }

                        movie = viewModel.giveOneMovie(args.kinopoiskID)
                        val staff = viewModel.giveMovieStaffList(args.kinopoiskID)
                        val gallery = viewModel.giveFilmGalleryList(
                            args.kinopoiskID,
                            1,
                            GalleryImageTypes.STILL.imageType
                        )
                        val similars = viewModel.giveSimilars(args.kinopoiskID)

                        binding.addToFavoritesButton.setOnClickListener {
                            when {
                                binding.addToFavoritesButton.isChecked -> {
                                    viewModel.insertFilmForCollection(
                                        CollectionListFilms(
                                            1,
                                            movie.kinopoiskId
                                        )
                                    )
                                }

                                !binding.addToFavoritesButton.isChecked -> {
                                    viewModel.deleteFilmForCollection(
                                        CollectionListFilms(
                                            1,
                                            movie.kinopoiskId
                                        )
                                    )
                                }
                            }
                        }

                        binding.addToMustWatchButton.setOnClickListener {
                            when {
                                binding.addToMustWatchButton.isChecked -> {
                                    viewModel.insertFilmForCollection(
                                        CollectionListFilms(
                                            2,
                                            movie.kinopoiskId
                                        )
                                    )
                                }

                                !binding.addToMustWatchButton.isChecked -> {
                                    viewModel.deleteFilmForCollection(
                                        CollectionListFilms(
                                            2,
                                            movie.kinopoiskId
                                        )
                                    )
                                }
                            }
                        }

                        binding.addToWatchedButton.setOnClickListener {
                            when {
                                binding.addToWatchedButton.isChecked -> {
                                    viewModel.insertFilmForCollection(
                                        CollectionListFilms(
                                            3,
                                            movie.kinopoiskId
                                        )
                                    )
                                }

                                !binding.addToWatchedButton.isChecked -> {
                                    viewModel.deleteFilmForCollection(
                                        CollectionListFilms(
                                            3,
                                            movie.kinopoiskId
                                        )
                                    )
                                }
                            }

                        }

                        binding.shareButton.setOnClickListener {
                            val intent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, movie.webUrl)
                                type = IntentTypes.TEXT_PLANE
                            }
                            val shareIntent = Intent.createChooser(intent, null)
                            startActivity(shareIntent)
                        }

                        binding.menuButton.setOnClickListener {
                            dataViewModel.setMovieData(movie)
                            val bottomSheetFragment = BottomSheetFragment()
                            val bundle = Bundle()
                            bundle.putInt(ID, movie.kinopoiskId)
                            bottomSheetFragment.arguments = bundle
                            bottomSheetFragment.show(
                                parentFragmentManager,
                                BOTTOM_SHEET_TAG
                            )
                        }

                        launch {
                            viewModel.allCollection.collect { collect ->
                                collect.elementAtOrNull(0)?.films?.forEach {
                                    if (it.id == movie.kinopoiskId) {
                                        binding.addToFavoritesButton.isChecked = true
                                    }
                                }
                                collect.elementAtOrNull(1)?.films?.forEach {
                                    if (it.id == movie.kinopoiskId) {
                                        binding.addToMustWatchButton.isChecked = true
                                    }
                                }
                                collect.elementAtOrNull(2)?.films?.forEach {
                                    if (it.id == movie.kinopoiskId) {
                                        binding.addToWatchedButton.isChecked = true
                                    }
                                }
                            }
                        }

                        if (movie.type == FilmTypeFilter.TV_SERIES.filter) {
                            binding.seasonsAndEpisodesTitleAndAllButton.isVisible = true
                            val numberOfSeasons =
                                viewModel.getSeasonsAndEpisodes(args.kinopoiskID).total
                            var numberOfEpisodes = 0
                            viewModel.getSeasonsAndEpisodes(args.kinopoiskID).items.forEach { numberOfEpisodes += it.episodes.count() }
                            binding.amountOfSeasonsAndEpisodes.text =
                                getSeasonsAndEpisodesCountString(
                                    seasons = numberOfSeasons,
                                    episodes = numberOfEpisodes
                                )

                            binding.seasonsAndEpisodesAllButton.setOnClickListener {
                                val action =
                                    FilmPageFragmentDirections.actionFilmPageToSeasonsAndEpisodesFragment(
                                        movie.nameRu ?: movie.nameEn
                                        ?: getString(R.string.unknown_name), args.kinopoiskID
                                    )
                                findNavController().navigate(action)
                            }
                        }

                        adapterStaff =
                            AdapterForFilmPage(
                                context,
                                staff,
                                areActors = false,
                                fullList = false
                            ) { id ->
                                openStaffMemberPage(
                                    id
                                )
                            }
                        adapterActors =
                            AdapterForFilmPage(
                                context,
                                staff,
                                areActors = true,
                                fullList = false
                            ) { id ->
                                openStaffMemberPage(
                                    id
                                )
                            }
                        adapterGallery = AdapterForGallery(gallery)
                        adapterSimilars = AdapterForSimilars(similars, false)

                        with(binding) {
                            if (movie.ratingKinopoisk != null) {
                                filmRatingAndName.text = "${
                                    String.format(
                                        getString(R.string.film_rating_and_name),
                                        movie.ratingKinopoisk
                                    )
                                } ${movie.nameRu ?: movie.nameEn}"
                            } else {
                                filmRatingAndName.text = "${movie.nameRu ?: movie.nameEn}"
                            }
                            filmYearAndGenre.text = getString(
                                R.string.film_year_and_genre,
                                movie.year.toString(),
                                movie.genres.first().genre,
                                getSecondGenre(movie.genres.getOrNull(1))
                            )
                            val filmLength = movie.filmLength?.let { convertFilmLength(it) }
                            filmCountryLengthAndAge.text = filmLength?.let {
                                "${movie.countries.first().country}, ${
                                    getString(
                                        R.string.film_length,
                                        it.getValue(getString(R.string.movie_length_hours)),
                                        it.getValue(getString(R.string.movie_length_minutes))
                                    )
                                }${convertMovieAgeRestriction(movie.ratingAgeLimits)}"

                            }
                            Glide.with(filmPhoto.context).load(movie.coverUrl ?: movie.posterUrl)
                                .into(filmPhoto)
                            Glide.with(movieLogo.context).load(movie.logoUrl).into(movieLogo)
                            with(filmPremise) {
                                text = movie.description
                                setOnClickListener {
                                    if (isCollapsed) {
                                        this.maxLines = Int.MAX_VALUE
                                    } else {
                                        this.maxLines = 10
                                    }
                                    isCollapsed = !isCollapsed
                                }
                            }

                            filmPageLayout.layoutTransition.enableTransitionType(LayoutTransition.CHANGING)
                            filmPageLayout.layoutTransition.setDuration(300)

                            allActorsButton.text = getStringOfListForStaff(staff, true)
                            allActorsButton.setOnClickListener {
                                openListOfStaff(true, args.kinopoiskID)
                            }

                            filmStaffButton.text = getStringOfListForStaff(staff, false)
                            filmStaffButton.setOnClickListener {
                                openListOfStaff(false, args.kinopoiskID)
                            }

                            filmGalleryButton.text =
                                if (gallery.size <= 3) "${gallery.size}" else "${gallery.size} >"
                            filmGalleryButton.setOnClickListener {
                                openListOfPhotos(args.kinopoiskID)
                            }

                            similarFilmAll.text =
                                if (similars.total <= 3) "${similars.total}" else "${similars.total} >"
                            similarFilmAll.setOnClickListener {
                                openListSimilars(args.kinopoiskID)
                            }

                            recyclerFilmActors.adapter = adapterActors
                            recyclerStaff.adapter = adapterStaff
                            recyclerGallery.adapter = adapterGallery
                            recyclerSimilarFilm.adapter = adapterSimilars
                        }
                    }
                }
            } else {
                BottomSheetErrorFragment().show(
                    parentFragmentManager,
                    SHEET_ERROR
                )
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun convertFilmLength(length: Int): Map<String, Int> {
        val hours = length / 60
        val minutes = length % 60
        return mapOf(
            getString(R.string.movie_length_hours) to hours,
            getString(R.string.movie_length_minutes) to minutes
        )
    }

    private fun convertMovieAgeRestriction(ratings: String?): String {
        return if (ratings != null) {
            ", ${ratings.removeRange(0, 3)}+"
        } else {
            ""
        }
    }


    private fun getSecondGenre(genre: MovieDataDTO.Genre?): String {
        return if (genre != null) ", ${genre.genre}" else ""
    }

    private fun getStringOfListForStaff(list: List<StaffListDTO>, actors: Boolean): String {
        val newList: List<StaffListDTO> = if (actors) {
            list.filter { it.professionKey == FilmProfessionFilter.ACTOR.filter }
        } else {
            list.filter { it.professionKey != FilmProfessionFilter.ACTOR.filter }
        }
        return "${newList.size} >"
    }

    private fun openListOfStaff(actorsOrNot: Boolean, id: Int) {
        val action = FilmPageFragmentDirections.actionFilmPageToListOfStaffFragment(actorsOrNot, id)
        findNavController().navigate(action)
    }

    private fun openListOfPhotos(filmId: Int) {
        val action = FilmPageFragmentDirections.actionFilmPageToGalleryFragment(filmId)
        findNavController().navigate(action)
    }

    private fun openListSimilars(filmId: Int) {
        val action = FilmPageFragmentDirections.actionFilmPageToSimilarsFragment(filmId)
        findNavController().navigate(action)
    }

    private fun openStaffMemberPage(id: Int) {
        val action = FilmPageFragmentDirections.actionFilmPageToActorPageFragment(id)
        findNavController().navigate(action)
    }

    private fun getSeasonsAndEpisodesCountString(seasons: Int, episodes: Int): String {

        var seasonsString = seasons.toString()
        var episodesString = episodes.toString()

        val patternForOne = Regex("[0-9]*[^1]?1$")
        val patternForTwoThreeFour = Regex("[0-9]*[^1]?[234]$")

        seasonsString = when {
            patternForOne.matches(seasonsString) -> "$seasons сезон"
            patternForTwoThreeFour.matches(seasonsString) -> "$seasons сезона"
            else -> "$seasons сезонов"
        }

        episodesString = when {
            patternForOne.matches(episodesString) -> "$episodes серия"
            patternForTwoThreeFour.matches(episodesString) -> "$episodes серии"
            else -> "$episodes серий"
        }

        return "$seasonsString, $episodesString"

    }

    private fun checkForInternet(context: Context): Boolean {

        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        val network = connectivityManager.activeNetwork ?: return false

        val activeNetwork = connectivityManager.getNetworkCapabilities(network) ?: return false

        return when {
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true

            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true

            else -> false
        }
    }
}