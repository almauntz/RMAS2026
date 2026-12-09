package ba.untz.weatherapproom.data

import com.google.firebase.firestore.DocumentId

data class Note(
    @DocumentId val id: String = "",
    val text: String = "",
    val createdAt: Long = 0
)