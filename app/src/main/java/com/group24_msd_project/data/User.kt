package com.group24_msd_project.data

// One signed in person, stored as a document in the Firestore "users" collection.
// Not a Room entity yet, so there is no database version change.
// There is no email or password field on purpose. Firebase Auth holds those and other users must never see them.
// Every field has a default value so Firestore can build a User from a document.
data class User(
    val id: String = "", // the Firebase Auth user ID, also the Firestore document ID
    val username: String = "", // unique, 3 to 20 letters or numbers, the only name other users see
    val preferredSports: List<String> = emptyList(),
    val preferredTimes: List<Int> = emptyList(), // start hours on the 24 hour clock, for example 19
    val indoorPreference: Boolean? = null // null means no preference, true indoor, false outdoor
)
