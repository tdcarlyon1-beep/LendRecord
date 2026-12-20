package com.carlyonapps.lendrecord.navigation

sealed class LendRecordDestination(val route: String) {
    data object Home : LendRecordDestination("home")
    data object Lent : LendRecordDestination("lent")
    data object Borrowed : LendRecordDestination("borrowed")
    data object People : LendRecordDestination("people")
    data object Settings : LendRecordDestination("settings")
    data object Statistics : LendRecordDestination("statistics")

    data object AddRecord : LendRecordDestination("add_record?direction={direction}") {
        fun routeFor(direction: String?) = "add_record?direction=${direction ?: ""}"
    }
    data object RecordDetail : LendRecordDestination("record/{recordId}") {
        fun routeFor(recordId: String) = "record/$recordId"
    }
    data object PersonDetail : LendRecordDestination("person/{personId}") {
        fun routeFor(personId: String) = "person/$personId"
    }
    data object ReturnRecord : LendRecordDestination("record/{recordId}/return") {
        fun routeFor(recordId: String) = "record/$recordId/return"
    }
}

val BOTTOM_NAV_DESTINATIONS = listOf(
    LendRecordDestination.Home, LendRecordDestination.Lent, LendRecordDestination.Borrowed,
    LendRecordDestination.People, LendRecordDestination.Settings,
)
