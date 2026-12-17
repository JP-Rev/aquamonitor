package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.PoolDatabase
import com.example.data.SupabasePoolRepository
import com.example.ui.PoolUiEvent
import com.example.ui.PoolViewModel
import com.example.ui.components.WaterCheckDialog
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.ExpensesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProductsScreen
import com.example.ui.theme.MiPiscinaTheme

private object PoolRoutes {
  const val HOME = "home"
  const val CALCULATOR = "calculator"
  const val PRODUCTS = "products"
  const val EXPENSES = "expenses"
}

private data class PoolNavDestination(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val poolDestinations =
  listOf(
    PoolNavDestination(
      route = PoolRoutes.HOME,
      labelRes = R.string.nav_home,
      selectedIcon = Icons.Filled.Home,
      unselectedIcon = Icons.Outlined.Home,
      testTag = "nav_home",
    ),
    PoolNavDestination(
      route = PoolRoutes.CALCULATOR,
      labelRes = R.string.nav_calculator,
      selectedIcon = Icons.Filled.Calculate,
      unselectedIcon = Icons.Outlined.Calculate,
      testTag = "nav_calculator",
    ),
    PoolNavDestination(
      route = PoolRoutes.PRODUCTS,
      labelRes = R.string.nav_products,
      selectedIcon = Icons.Filled.Inventory2,
      unselectedIcon = Icons.Outlined.Inventory2,
      testTag = "nav_products",
    ),
    PoolNavDestination(
      route = PoolRoutes.EXPENSES,
      labelRes = R.string.nav_expenses,
      selectedIcon = Icons.Filled.Payments,
      unselectedIcon = Icons.Outlined.Payments,
      testTag = "nav_expenses",
    ),
  )

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val database = PoolDatabase.getInstance(applicationContext)
    val repository = SupabasePoolRepository(database.poolDao())

    setContent {
      MiPiscinaTheme {
        val viewModel: PoolViewModel = viewModel(factory = PoolViewModel.factory(repository))
        MiPiscinaApp(viewModel = viewModel)
      }
    }
  }
}

@Composable
private fun MiPiscinaApp(viewModel: PoolViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route ?: PoolRoutes.HOME

  val snackbarHostState = remember { SnackbarHostState() }
  var showWaterDiagnosis by remember { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    viewModel.events.collect { event ->
      when (event) {
        is PoolUiEvent.ShowMessage -> {
          snackbarHostState.showSnackbar(
            message = event.message,
            duration = SnackbarDuration.Short,
          )
        }
        is PoolUiEvent.ShowDeletedExpense -> {
          val result =
            snackbarHostState.showSnackbar(
              message = "Gasto eliminado",
              actionLabel = "Deshacer",
              duration = SnackbarDuration.Long,
            )
          if (result == SnackbarResult.ActionPerformed) {
            viewModel.restoreExpense(event.expense)
          }
        }
      }
    }
  }

  val navigateToTab: (String) -> Unit = { route ->
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (!useNavRail) {
          NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
            poolDestinations.forEach { dest ->
              val selected = currentRoute == dest.route
              val label = stringResource(dest.labelRes)
              val lowCount =
                if (dest.route == PoolRoutes.PRODUCTS) uiState.lowStockProducts.size else 0

              NavigationBarItem(
                selected = selected,
                onClick = { navigateToTab(dest.route) },
                icon = {
                  NavIconWithBadge(
                    icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = label,
                    badgeCount = lowCount,
                  )
                },
                label = { Text(label) },
                modifier = Modifier.testTag(dest.testTag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useNavRail) {
          NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
            poolDestinations.forEach { dest ->
              val selected = currentRoute == dest.route
              val label = stringResource(dest.labelRes)
              val lowCount =
                if (dest.route == PoolRoutes.PRODUCTS) uiState.lowStockProducts.size else 0

              NavigationRailItem(
                selected = selected,
                onClick = { navigateToTab(dest.route) },
                icon = {
                  NavIconWithBadge(
                    icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = label,
                    badgeCount = lowCount,
                  )
                },
                label = { Text(label) },
                modifier = Modifier.testTag(dest.testTag),
              )
            }
          }
        }

        NavHost(
          navController = navController,
          startDestination = PoolRoutes.HOME,
          modifier = Modifier.weight(1f).fillMaxSize(),
        ) {
          composable(PoolRoutes.HOME) {
            HomeScreen(
              uiState = uiState,
              onSelectSeason = viewModel::setSeason,
              onNavigateToCalculator = { navigateToTab(PoolRoutes.CALCULATOR) },
              onNavigateToProducts = { navigateToTab(PoolRoutes.PRODUCTS) },
              onNavigateToExpenses = { navigateToTab(PoolRoutes.EXPENSES) },
              onOpenWaterDiagnosis = { showWaterDiagnosis = true },
              onApplyDose = { product -> viewModel.applyDose(product) },
            )
          }

          composable(PoolRoutes.CALCULATOR) {
            CalculatorScreen(
              poolConfig = uiState.poolConfig,
              onSaveConfig = { config ->
                viewModel.savePoolConfig(config)
              },
            )
          }

          composable(PoolRoutes.PRODUCTS) {
            ProductsScreen(
              products = uiState.relevantProducts,
              poolConfig = uiState.poolConfig,
              onOpenWaterDiagnosis = { showWaterDiagnosis = true },
              onApplyDose = { product -> viewModel.applyDose(product) },
              onRestockProduct = { product, addedAmount, cost ->
                viewModel.restockProduct(product, addedAmount, cost)
              },
            )
          }

          composable(PoolRoutes.EXPENSES) {
            ExpensesScreen(
              uiState = uiState,
              onSelectSeasonFilter = viewModel::setExpenseSeasonFilter,
              onAddExpense = viewModel::addExpense,
              onDeleteExpense = viewModel::deleteExpense,
            )
          }
        }
      }
    }
  }

  if (showWaterDiagnosis) {
    WaterCheckDialog(
      situations = uiState.diagnosisSituations,
      products = uiState.allProducts,
      poolConfig = uiState.poolConfig,
      onApplyRecommendedDose = { product, multiplier ->
        viewModel.applyDose(product, multiplier)
        showWaterDiagnosis = false
      },
      onDismiss = { showWaterDiagnosis = false },
    )
  }
}

@Composable
private fun NavIconWithBadge(
  icon: ImageVector,
  contentDescription: String,
  badgeCount: Int,
) {
  if (badgeCount > 0) {
    BadgedBox(badge = { Badge { Text(badgeCount.toString()) } }) {
      Icon(imageVector = icon, contentDescription = contentDescription)
    }
  } else {
    Icon(imageVector = icon, contentDescription = contentDescription)
  }
}
