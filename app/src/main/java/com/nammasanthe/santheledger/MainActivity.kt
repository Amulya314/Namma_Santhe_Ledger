package com.nammasanthe.santheledger

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.nammasanthe.santheledger.data.entity.TransactionType
import com.nammasanthe.santheledger.navigation.Screen
import com.nammasanthe.santheledger.ui.screens.*
import com.nammasanthe.santheledger.viewmodel.LedgerViewModel
import com.nammasanthe.santheledger.ui.theme.SantheLedgerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SantheLedgerTheme {
                val navController = rememberNavController()
                val viewModel: LedgerViewModel = hiltViewModel()
                
                Scaffold(
                    bottomBar = {
                        val navBackStackEntry by navController.currentBackStackEntryAsState()
                        val currentDestination = navBackStackEntry?.destination
                        
                        val mainScreens = listOf(
                            Screen.Home.route, 
                            Screen.Transactions.route, 
                            Screen.Customers.route,
                            Screen.DeveloperDetails.route
                        )
                        
                        if (currentDestination?.route in mainScreens) {
                            NavigationBar {
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                                    label = { Text("Home") },
                                    selected = currentDestination?.hierarchy?.any { it.route == Screen.Home.route } == true,
                                    onClick = {
                                        navController.navigate(Screen.Home.route) {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                )
                                NavigationBarItem(
                                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Transactions") },
                                    label = { Text("Transactions") },
                                    selected = currentDestination?.hierarchy?.any { it.route == Screen.Transactions.route } == true,
                                    onClick = {
                                        navController.navigate(Screen.Transactions.route) {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                )
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.Person, contentDescription = "Customers") },
                                    label = { Text("Customers") },
                                    selected = currentDestination?.hierarchy?.any { it.route == Screen.Customers.route } == true,
                                    onClick = {
                                        navController.navigate(Screen.Customers.route) {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                )
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.MoreVert, contentDescription = "More") },
                                    label = { Text("More") },
                                    selected = currentDestination?.hierarchy?.any { it.route == Screen.DeveloperDetails.route } == true,
                                    onClick = {
                                        navController.navigate(Screen.DeveloperDetails.route) {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Home.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Screen.Home.route) {
                            DashboardScreen(
                                viewModel = viewModel,
                                onAddCredit = { navController.navigate(Screen.AddCredit.route) },
                                onAddPayment = { navController.navigate(Screen.AddPayment.route) },
                                onViewCustomers = { navController.navigate(Screen.Customers.route) },
                                onViewTransactions = { navController.navigate(Screen.Transactions.route) },
                                onViewSummary = { navController.navigate(Screen.DailySummary.route) }
                            )
                        }
                        composable(Screen.AddCredit.route) {
                            AddTransactionScreen(
                                viewModel = viewModel,
                                transactionType = TransactionType.CREDIT,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(Screen.AddPayment.route) {
                            AddTransactionScreen(
                                viewModel = viewModel,
                                transactionType = TransactionType.PAYMENT,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(Screen.Transactions.route) {
                            TransactionsListScreen(
                                viewModel = viewModel,
                                onAddTransaction = { navController.navigate(Screen.AddCredit.route) }
                            )
                        }
                        composable(Screen.Customers.route) {
                            CustomerListScreen(
                                viewModel = viewModel,
                                onCustomerClick = { id -> navController.navigate(Screen.CustomerDetails.createRoute(id)) }
                            )
                        }
                        composable(
                            Screen.CustomerDetails.route,
                            arguments = listOf(navArgument("customerId") { type = NavType.LongType })
                        ) { backStackEntry ->
                            val customerId = backStackEntry.arguments?.getLong("customerId") ?: -1L
                            CustomerDetailsScreen(
                                viewModel = viewModel,
                                customerId = customerId,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(Screen.DailySummary.route) {
                            DailySummaryScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(Screen.DeveloperDetails.route) {
                            DeveloperDetailsScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
