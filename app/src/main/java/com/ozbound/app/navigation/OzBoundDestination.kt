package com.ozbound.app.navigation

import android.net.Uri

sealed class OzBoundDestination(val route: String) {
    data object Dashboard : OzBoundDestination("dashboard")
    data object NewJob : OzBoundDestination("new-job?url={url}") {
        fun createRoute(url: String?): String {
            val encoded = Uri.encode(url.orEmpty())
            return "new-job?url=$encoded"
        }
    }
    data object ReferralFinder : OzBoundDestination("referral-finder")
    data object Clippy : OzBoundDestination("clippy")
    data object InterviewPrep : OzBoundDestination("interview-prep")
    data object CompanyResearch : OzBoundDestination("company-research")
    data object SettlingIn : OzBoundDestination("settling-in")
}
