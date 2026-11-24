package com.group24_msd_project.data

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

// Talks to Firebase Auth (emails and passwords) and Firestore (usernames and the User document).
// The email and password only ever go to Firebase Auth. They are never saved or logged by us.
// Every function that waits for the network is a suspend fun, so the ViewModel calls it from a coroutine.
class AuthRepository(
    private val auth: FirebaseAuth, // handles accounts
    private val firestore: FirebaseFirestore // handles the db
    // this is same layout as Booking Repository with the class and constructor together
) {

    // The ID of the signed in user, or null if nobody is signed in.
    // Firebase remembers user between boots, still works after the app restarts.
    fun currentUserId(): String? {
        return auth.currentUser?.uid
    }

    // Create account, Reserve username and create Document
    // Order is Create firebase act which sings in, Then write the username and documents to firestore
    // we do account first because firestore only lets a singed in user write
    // If the username is already taken, the new account is deleted again so no half made user is left.
    // same if the firestore write itself blows up (rules say no, network drops mid way), account gets deleted then the error goes back
    suspend fun signUp(email: String, password: String, username: String): AuthResult {
        try {
            val created = auth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = created.user ?: return AuthResult.UnknownError
            val userId = firebaseUser.uid

            // val declared here with no value yet, the try below gives it one
            // kotlin is fine with that as long as every path sets it before it gets read, java does the same with a final local
            val usernameWasFree: Boolean
            try {
                usernameWasFree = reserveUsernameAndSaveUser(userId, username)
            } catch (e: CancellationException) {
                throw e // same as below, a cancelled coroutine has to keep cancelling
            } catch (e: Exception) {
                // the Auth account exists but has no user doc or username, so delete it or that email is stuck with no username
                firebaseUser.delete().await()
                return resultForError(e)
            }

            if (!usernameWasFree) {
                firebaseUser.delete().await()
                return AuthResult.UsernameTaken // the Auth Result seal class acting like enum with values for our throws
            }
            return AuthResult.Success(userId)
        } catch (e: CancellationException) {
            // A cancelled coroutine must keep cancelling, so it is thrown again and not turned into a result.
            throw e
        } catch (e: Exception) {
            return resultForError(e)
        }
    }

    // Signs in with an existing email and password.
    suspend fun signIn(email: String, password: String): AuthResult {
        try {
            val signedIn = auth.signInWithEmailAndPassword(email, password).await()
            val userId = signedIn.user?.uid ?: return AuthResult.UnknownError
            return AuthResult.Success(userId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return resultForError(e)
        }
    }

    // Signs out of Firebase. The cached bookings are cleared by the auth state listener in PitchBookingApp, which fires on sign out.
    fun signOut() {
        auth.signOut()
    }

    // Asks Firebase to email a reset link. Success holds an empty ID because nobody is signed in.
    // An email with no account also gives Success, so the screen never tells a stranger which emails have accounts
    // same idea as the one WrongCredentials result on sign in
    suspend fun sendPasswordReset(email: String): AuthResult {
        try {
            auth.sendPasswordResetEmail(email).await()
            return AuthResult.Success("")
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseAuthInvalidUserException) {
            return AuthResult.Success("") // no account for this email, looks the same as a sent link
        } catch (e: Exception) {
            val result = resultForError(e)
            // WrongCredentials is a sign in answer, so for a reset it is just a general error
            return if (result == AuthResult.WrongCredentials) AuthResult.UnknownError else result
        }
    }

    // Reads the username of one user from their users/{id} doc, for the Settings header.
    // Only the username field is read, there is no email in that doc anyway (see User.kt) so the email can never leak through here
    // gives back null if the doc is not there or it could not be read, for example offline with nothing cached, the screen just shows no name then
    suspend fun getUsername(userId: String): String? {
        try {
            // get() asks firestore once for the doc, await waits for it without blocking the main thread
            val userDoc = firestore.collection("users").document(userId).get().await()
            // getString gives the one field as a String, or null if the field is missing
            return userDoc.getString("username")
        } catch (e: CancellationException) {
            throw e // same as the others, a cancelled coroutine has to keep cancelling
        } catch (e: Exception) {
            return null // no name is better than a crash on the settings screen
        }
    }

    // One Firestore transaction, so two people cannot take the same username at the same moment.
    // The usernames document ID is the lower case username, so "Sam" and "sam" count as the same name.
    // Returns true if it saved both documents, false if the username was already taken.
    private suspend fun reserveUsernameAndSaveUser(userId: String, username: String): Boolean {
        val usernameRef = firestore.collection("usernames").document(username.lowercase())
        val userRef = firestore.collection("users").document(userId)

        val saved = firestore.runTransaction { transaction ->
            val existing = transaction.get(usernameRef)
            if (existing.exists()) {
                false
            } else {
                // same mutableMapOf and map[key] = value as joinFields in BookingRepository, the rules only allow this one field
                val usernameFields = mutableMapOf<String, Any>()
                usernameFields["userId"] = userId
                transaction.set(usernameRef, usernameFields)
                transaction.set(userRef, User(id = userId, username = username))
                true
            }
        }.await()
        return saved
    }

    // Turns a Firebase exception into the AuthResult the screen understands.
    private fun resultForError(error: Exception): AuthResult {
        return when (error) {
            is FirebaseAuthUserCollisionException -> AuthResult.EmailInUse
            // Wrong password and unknown email share one result, so we never say which was wrong.
            is FirebaseAuthInvalidCredentialsException -> AuthResult.WrongCredentials
            is FirebaseAuthInvalidUserException -> AuthResult.WrongCredentials
            is FirebaseNetworkException -> AuthResult.NoNetwork
            else -> AuthResult.UnknownError
        }
    }
}
