package com.aragabz.androidtemplate.feature.home.presentation.demos

import androidx.annotation.StringRes
import com.aragabz.androidtemplate.feature.home.R

// Static content for the gallery demos. In a real feature this comes from a repository through a
// ViewModel; it lives here so each demo stays a self-contained, previewable layout.

internal enum class Team(
    @StringRes val labelRes: Int,
) {
    Design(R.string.list_team_design),
    Engineering(R.string.list_team_engineering),
    Product(R.string.list_team_product),
}

internal data class Person(
    val name: String,
    val role: String,
    val team: Team,
)

internal val samplePeople =
    listOf(
        Person("Ada Lovelace", "Principal Engineer", Team.Engineering),
        Person("Alan Turing", "Staff Engineer", Team.Engineering),
        Person("Dieter Rams", "Design Lead", Team.Design),
        Person("Grace Hopper", "Engineering Manager", Team.Engineering),
        Person("Jony Ive", "Industrial Designer", Team.Design),
        Person("Katherine Johnson", "Data Scientist", Team.Product),
        Person("Margaret Hamilton", "Product Director", Team.Product),
        Person("Massimo Vignelli", "Brand Designer", Team.Design),
        Person("Steve Wozniak", "Hardware Engineer", Team.Engineering),
        Person("Susan Kare", "Icon Designer", Team.Design),
    )

internal data class Product(
    val name: String,
    val price: Double,
)

internal val sampleProducts =
    listOf(
        Product("Desk Lamp", 89.0),
        Product("Notebook", 14.5),
        Product("Wall Clock", 64.0),
        Product("Ceramic Mug", 22.0),
        Product("Fountain Pen", 120.0),
        Product("Tote Bag", 35.0),
        Product("Plant Pot", 28.0),
        Product("Headphones", 249.0),
    )

internal data class Activity(
    val title: String,
    val time: String,
)

internal val sampleActivity =
    listOf(
        Activity("Finished \"Write release notes\"", "09:24"),
        Activity("Started a focus session", "08:50"),
        Activity("Joined project \"Redesign\"", "Yesterday"),
    )

/** Completed tasks per day, Monday first. */
internal val sampleWeeklyActivity = listOf(3, 5, 2, 6, 4, 1, 3)

internal data class Notification(
    val title: String,
    val body: String,
    val isRead: Boolean,
    val isArchived: Boolean = false,
)

internal val sampleNotifications =
    listOf(
        Notification("New comment", "Grace replied to your review.", isRead = false),
        Notification("Build passed", "main is green after 12 minutes.", isRead = false),
        Notification("Weekly summary", "You closed 24 tasks this week.", isRead = true),
        Notification("Invitation", "Dieter invited you to \"Redesign\".", isRead = true),
        Notification("Release 1.2.0", "The release was published.", isRead = true, isArchived = true),
        Notification("Old thread", "This conversation was archived.", isRead = true, isArchived = true),
    )

internal data class ChatMessage(
    val text: String,
    val isMine: Boolean,
    val time: String,
)

internal const val SAMPLE_CHAT_CONTACT = "Alex Morgan"

internal val sampleChat =
    listOf(
        ChatMessage("Hey! Did you get a chance to look at the new layouts?", isMine = false, time = "10:02"),
        ChatMessage("Yes, I really like the black and white direction.", isMine = true, time = "10:04"),
        ChatMessage("Same. It makes the content stand out.", isMine = false, time = "10:05"),
        ChatMessage("I'll push the gallery screens this afternoon.", isMine = true, time = "10:06"),
    )

internal const val SAMPLE_ARTICLE_TITLE = "Less, but better"
internal const val SAMPLE_ARTICLE_AUTHOR = "Dieter Rams"
internal const val SAMPLE_ARTICLE_READ_MINUTES = 4

internal val sampleArticleParagraphs =
    listOf(
        "Good design is as little design as possible. It concentrates on the essential aspects, and " +
            "the products are not burdened with non-essentials.",
        "A minimal interface removes decoration until only structure is left: type, spacing and " +
            "contrast. Color, when it appears at all, carries meaning instead of mood.",
        "Constraints make a system easier to extend. With a single accent and a strict scale, every " +
            "new screen already looks like it belongs.",
        "Back to purity, back to simplicity. The goal is not to make things look simple, but to make " +
            "them simple to use.",
    )
