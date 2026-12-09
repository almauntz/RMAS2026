package ba.untz.weatherapproom.data

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

class AuthRepository(private val auth: FirebaseAuth){

    val currentEmail: String?
        get() = auth.currentUser?.email

    suspend fun signIn(email: String, password: String) : String? =
        try{
            auth.signInWithEmailAndPassword(email, password).await()
            null
        }
        catch (e: Exception){
            e.message
        }

    suspend fun register (email: String, password: String) : String? =
        try{
            auth.createUserWithEmailAndPassword(email,password).await()
            null
        }
        catch (e: Exception){
            e.message
        }

    fun signOut() = auth.signOut()

}