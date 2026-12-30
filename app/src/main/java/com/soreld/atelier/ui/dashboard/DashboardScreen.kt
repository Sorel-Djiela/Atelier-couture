package com.soreld.atelier.ui.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.soreld.atelier.R
import com.soreld.atelier.data.local.DashboardDao
import com.soreld.atelier.domain.OrderStatus
import com.soreld.atelier.domain.formatFcfa
import com.soreld.atelier.ui.Screen
import com.soreld.atelier.ui.StatCard
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DashboardViewModel @Inject constructor(dao: DashboardDao) : ViewModel() {
    private val sharing = SharingStarted.WhileSubscribed(5_000)

    val month = MutableStateFlow(YearMonth.now())
    val collected = month.flatMapLatest {
        dao.collectedBetween(it.atDay(1).toEpochDay(), it.atEndOfMonth().toEpochDay())
    }.stateIn(viewModelScope, sharing, 0L)
    val unpaid = dao.unpaidByClient().stateIn(viewModelScope, sharing, emptyList())
    val statuses = dao.countByStatus().stateIn(viewModelScope, sharing, emptyList())

    fun shift(months: Long) = month.update { it.plusMonths(months) }
}

private fun OrderStatus.label() = when (this) {
    OrderStatus.DEVIS -> "Devis"
    OrderStatus.EN_COURS -> "En cours"
    OrderStatus.ESSAYAGE -> "Essayage"
    OrderStatus.RETOUCHES -> "Retouches"
    OrderStatus.PRETE -> "Prête"
    OrderStatus.LIVREE -> "Livrée"
    OrderStatus.ANNULEE -> "Annulée"
}

@Composable
fun DashboardScreen(
    onProfile: () -> Unit,
    onOpenClient: (String) -> Unit,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val month by viewModel.month.collectAsStateWithLifecycle()
    val collected by viewModel.collected.collectAsStateWithLifecycle()
    val unpaid by viewModel.unpaid.collectAsStateWithLifecycle()
    val statuses by viewModel.statuses.collectAsStateWithLifecycle()

    Screen(title = stringResource(R.string.tab_dashboard), onProfile = onProfile) { modifier ->
        LazyColumn(modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { viewModel.shift(-1) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, stringResource(R.string.previous_month))
                    }
                    Text(
                        month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.FRENCH)),
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    IconButton(onClick = { viewModel.shift(1) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(R.string.next_month))
                    }
                }
            }
            item { StatCard(stringResource(R.string.dashboard_collected), formatFcfa(collected)) }
            item { StatCard(stringResource(R.string.dashboard_unpaid), formatFcfa(unpaid.sumOf { it.due })) }
            if (unpaid.isEmpty()) item { Text(stringResource(R.string.nothing_to_collect)) }
            items(unpaid, key = { it.clientId }) { row ->
                ListItem(
                    headlineContent = { Text("${row.lastName} ${row.firstName}".trim()) },
                    trailingContent = { Text(formatFcfa(row.due)) },
                    modifier = Modifier.clickable { onOpenClient(row.clientId) },
                )
            }
            item { Text(stringResource(R.string.dashboard_by_status), style = MaterialTheme.typography.titleMedium) }
            items(statuses, key = { it.status.name }) { Text("${it.status.label()} : ${it.total}") }
        }
    }
}
