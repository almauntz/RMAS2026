package ba.untz.weatherapproom.data

import com.google.firebase.firestore.Query
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class NotesRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
){

    private fun notes() = db.collection("users")
        .document(auth.currentUser!!.uid)
        .collection("notes")

    fun observeNotes(): Flow<List<Note>> = callbackFlow {
        val registration = notes()
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null){
                    close(error)
                    return@addSnapshotListener
                }
                trySend(snapshot?.toObjects(Note::class.java) ?: emptyList())
            }
        awaitClose{ registration.remove()}
    }

    suspend fun addNote(text: String){
        notes().add(Note(text = text, createdAt = System.currentTimeMillis())).await()
    }

    suspend fun deleteNote(id: String){
        notes().document(id).delete().await()
    }
}