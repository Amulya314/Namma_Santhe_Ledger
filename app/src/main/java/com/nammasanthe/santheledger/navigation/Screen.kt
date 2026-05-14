package com.nammasanthe.santheledger.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object AddCredit : Screen("add_credit")
    object AddPayment : Screen("add_payment")
    object Transactions : Screen("transactions")
    object Customers : Screen("customers")
    object CustomerDetails : Screen("customer_details/{customerId}") {
        fun createRoute(customerId: Long) = "customer_details/$customerId"
    }
    object DailySummary : Screen("daily_summary")
    object DeveloperDetails : Screen("developer_details")
}
