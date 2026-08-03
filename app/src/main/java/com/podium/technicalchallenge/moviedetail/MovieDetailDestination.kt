package com.podium.technicalchallenge.moviedetail

import androidx.annotation.Keep
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.AppBarDefaults
import androidx.compose.material.Button
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.findNavController
import androidx.navigation.fragment.findNavController
import coil3.compose.AsyncImage
import com.podium.technicalchallenge.R
import com.podium.technicalchallenge.common.AppTheme
import com.podium.technicalchallenge.common.Cast
import com.podium.technicalchallenge.common.MovieDetail
import java.util.Locale

@Keep
@Composable
fun MovieDetailDestination() {
    val view = LocalView.current
    AppTheme {
        MovieDetailScreen(
            onBackClick = { view.findNavController().navigateUp() }
        )
    }
}

@Composable
fun MovieDetailScreen(
    modifier: Modifier = Modifier,
    viewModel: MovieDetailViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {}
) {
    val uiState = viewModel.uiState.collectAsState().value

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                windowInsets = AppBarDefaults.topAppBarWindowInsets,
                title = { Text(text = stringResource(R.string.title_movie_detail)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { contentPadding ->
        when (uiState) {
            is MovieDetailUiState.Loading -> LoadingContent(Modifier.padding(contentPadding))
            is MovieDetailUiState.Success -> MovieDetailContent(
                uiState.movie,
                Modifier.padding(contentPadding)
            )

            is MovieDetailUiState.Error -> ErrorContent(
                message = uiState.message,
                onRetry = viewModel::getMovie,
                modifier = Modifier.padding(contentPadding)
            )
        }
    }
}

@Composable
private fun MovieDetailContent(movie: MovieDetail, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .windowInsetsPadding(WindowInsets.safeContent)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        ImageWithPlaceholder(
            imageUrl = movie.posterPath,
            placeholderIcon = Icons.Filled.PlayArrow,
            contentDescription = movie.title,
            iconSize = 64.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
        )

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = movie.title, style = MaterialTheme.typography.h5)
            Text(text = movie.genres.joinToString(", "), style = MaterialTheme.typography.body2)

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = movie.releaseDate, style = MaterialTheme.typography.body2)
                Text(text = "${movie.runtime} min", style = MaterialTheme.typography.body2)
                Text(
                    text = String.format(Locale.US, "$%,d budget", movie.budget),
                    style = MaterialTheme.typography.body2
                )
                Text(
                    text = String.format(Locale.US, "%.1f popularity", movie.popularity),
                    style = MaterialTheme.typography.body2
                )
                Text(
                    text = String.format(
                        Locale.US,
                        "%.1f/10 (%d votes)",
                        movie.voteAverage,
                        movie.voteCount
                    ),
                    style = MaterialTheme.typography.body2
                )
            }

            Text(text = movie.overview, style = MaterialTheme.typography.body1)

            Text(
                text = "Director: ${movie.director.name}",
                style = MaterialTheme.typography.subtitle1
            )

            LazyRow(
                contentPadding = PaddingValues(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(movie.cast) { castMember -> CastMemberItem(castMember) }
            }
        }
    }
}

private val CastItemWidth = 80.dp

@Composable
private fun CastMemberItem(cast: Cast, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.width(CastItemWidth),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        ImageWithPlaceholder(
            imageUrl = cast.profilePath,
            placeholderIcon = Icons.Filled.Person,
            contentDescription = cast.name,
            iconSize = 28.dp,
            shape = CircleShape,
            modifier = Modifier.size(64.dp)
        )
        Text(
            text = cast.name,
            style = MaterialTheme.typography.caption,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = cast.character,
            style = MaterialTheme.typography.caption,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ImageWithPlaceholder(
    imageUrl: String?,
    placeholderIcon: ImageVector,
    contentDescription: String?,
    iconSize: Dp,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(0.dp)
) {
    var isError by remember(imageUrl) { mutableStateOf(false) }
    val showPlaceholder = imageUrl == null || isError

    Box(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colors.surface),
        contentAlignment = Alignment.Center
    ) {
        if (!showPlaceholder) {
            AsyncImage(
                model = imageUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                onError = { isError = true }
            )
        }
        if (showPlaceholder) {
            Icon(
                imageVector = placeholderIcon,
                contentDescription = contentDescription,
                modifier = Modifier.size(iconSize),
                tint = MaterialTheme.colors.onSurface.copy(alpha = 0.4f)
            )
        }
    }
}

@Composable
private fun LoadingContent(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorContent(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = message)
            Button(onClick = onRetry) {
                Text(text = stringResource(R.string.retry))
            }
        }
    }
}
