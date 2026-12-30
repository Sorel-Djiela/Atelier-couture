package com.soreld.atelier.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.soreld.atelier.R
import com.soreld.atelier.data.ProfileRepository
import com.soreld.atelier.data.local.DashboardDao
import com.soreld.atelier.ui.Screen
import com.soreld.atelier.ui.StatCard
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class Today(val late: Int = 0, val upcoming: Int = 0, val tasks: Int = 0)

@HiltViewModel
class HomeViewModel @Inject constructor(dao: DashboardDao, profiles: ProfileRepository) : ViewModel() {
    private val today = LocalDate.now().toEpochDay()
    private val sharing = SharingStarted.WhileSubscribed(5_000)

    val workshop = profiles.profile.map { it.workshopName }.stateIn(viewModelScope, sharing, "")
    val summary = combine(
        dao.lateCount(today),
        dao.upcomingCount(today, today + 6),
        dao.tasksDueCount(today),
    ) { late, upcoming, tasks -> Today(late, upcoming, tasks) }
        .stateIn(viewModelScope, sharing, Today())
}

@Composable
fun HomeScreen(onProfile: () -> Unit, onNewClient: () -> Unit, viewModel: HomeViewModel = hiltViewModel()) {
    val workshop by viewModel.workshop.collectAsStateWithLifecycle()
    val summary by viewModel.summary.collectAsStateWithLifecycle()

    Screen(title = workshop.ifBlank { stringResource(R.string.app_name) }, onProfile = onProfile) { modifier ->
        Column(
            modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StatCard(stringResource(R.string.home_late), summary.late.toString())
            StatCard(stringResource(R.string.home_week), summary.upcoming.toString())
            StatCard(stringResource(R.string.home_tasks), summary.tasks.toString())
            Button(onClick = onNewClient, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.new_client))
            }
        }
    }
}
