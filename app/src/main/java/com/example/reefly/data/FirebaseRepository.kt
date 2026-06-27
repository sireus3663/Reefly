package com.example.reefly.data

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

data class CloudUser(
    val phone: String,
    val name: String,
    val username: String = "",
    val bio: String = "",
    val avatarUrl: String = "",
    val lastSeen: Long = 0L
)

data class CloudMessage(
    val id: String = "",
    val senderPhone: String = "",
    val receiverPhone: String = "",
    val text: String = "",
    val timestamp: Long = 0L
)

data class CloudGroup(
    val id: String = "",
    val name: String = "",
    val avatarUrl: String = "",
    val createdBy: String = "",
    val createdAt: Long = 0L,
    val participants: List<String> = emptyList(),
    val lastMessageText: String = "",
    val lastMessageTime: Long = 0L,
    val lastMessageSender: String = ""
)

data class CloudGroupMessage(
    val id: String = "",
    val groupId: String = "",
    val senderPhone: String = "",
    val senderName: String = "",
    val text: String = "",
    val timestamp: Long = 0L
)

object FirebaseRepository {
    private val db = FirebaseFirestore.getInstance()
    private val users get() = db.collection("users")
    private val messages get() = db.collection("messages")
    private val groups get() = db.collection("groups")

    suspend fun saveUser(phone: String, name: String, username: String = "", bio: String = "", avatarUrl: String = "") = suspendCancellableCoroutine { cont ->
        users.document(phone).set(mapOf(
            "phone" to phone,
            "name" to name,
            "username" to username,
            "username_lower" to username.lowercase(),
            "bio" to bio,
            "avatarUrl" to avatarUrl,
            "lastSeen" to System.currentTimeMillis(),
            "contacts" to emptyList<String>(),
            "contactNames" to emptyMap<String, String>()
        )).addOnSuccessListener { cont.resume(Unit) }
            .addOnFailureListener { cont.resume(Unit) }
    }

    suspend fun updateUser(phone: String, name: String, username: String, bio: String) = suspendCancellableCoroutine { cont ->
        users.document(phone).update(
            mapOf(
                "name" to name,
                "username" to username,
                "username_lower" to username.lowercase(),
                "bio" to bio
            )
        ).addOnSuccessListener { cont.resume(Unit) }
            .addOnFailureListener { cont.resume(Unit) }
    }

    suspend fun getUser(phone: String): CloudUser? = suspendCancellableCoroutine { cont ->
        users.document(phone).get()
            .addOnSuccessListener { snap ->
                val data = snap.data
                cont.resume(if (data != null) docToUser(data, phone) else null)
            }
            .addOnFailureListener { cont.resume(null) }
    }

    suspend fun userExists(phone: String): Boolean = suspendCancellableCoroutine { cont ->
        users.document(phone).get()
            .addOnSuccessListener { cont.resume(it.exists()) }
            .addOnFailureListener { cont.resume(false) }
    }

    suspend fun isUsernameTaken(username: String, excludePhone: String? = null): Boolean = suspendCancellableCoroutine { cont ->
        val clean = username.trim().lowercase()
        if (clean.isEmpty()) { cont.resume(false); return@suspendCancellableCoroutine }
        users.whereEqualTo("username_lower", clean)
            .get()
            .addOnSuccessListener { snap ->
                val taken = snap.documents.any { it.id != excludePhone }
                cont.resume(taken)
            }
            .addOnFailureListener { cont.resume(false) }
    }

    suspend fun searchByUsername(query: String, myPhone: String): List<CloudUser> = suspendCancellableCoroutine { cont ->
        val q = query.trim().lowercase()
        if (q.isEmpty()) { cont.resume(emptyList()); return@suspendCancellableCoroutine }
        users.orderBy("username_lower")
            .startAt(q)
            .endAt(q + "\uf8ff")
            .get()
            .addOnSuccessListener { snap ->
                val result = snap.documents
                    .filter { it.id != myPhone }
                    .mapNotNull { doc ->
                        val d = doc.data ?: return@mapNotNull null
                        docToUser(d, doc.id)
                    }
                cont.resume(result)
            }
            .addOnFailureListener { cont.resume(emptyList()) }
    }

    suspend fun getAllUsers(): List<CloudUser> = suspendCancellableCoroutine { cont ->
        users.get()
            .addOnSuccessListener { snap ->
                val result = snap.documents.mapNotNull { doc ->
                    val d = doc.data ?: return@mapNotNull null
                    docToUser(d, doc.id)
                }
                cont.resume(result)
            }
            .addOnFailureListener { cont.resume(emptyList()) }
    }

    suspend fun updateLastSeen(phone: String) {
        users.document(phone).update("lastSeen", System.currentTimeMillis())
    }

    suspend fun uploadAvatar(phone: String, bytes: ByteArray): String? = suspendCancellableCoroutine { cont ->
        val base64 = android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
        val dataUrl = "data:image/jpeg;base64,$base64"
        users.document(phone).update("avatarUrl", dataUrl)
            .addOnSuccessListener { cont.resume(dataUrl) }
            .addOnFailureListener { cont.resume(null) }
    }

    // ---- CONTACTS ----

    suspend fun addContact(myPhone: String, otherPhone: String) = suspendCancellableCoroutine { cont ->
        users.document(myPhone).update("contacts", FieldValue.arrayUnion(otherPhone))
            .addOnSuccessListener { cont.resume(Unit) }
            .addOnFailureListener { cont.resume(Unit) }
    }

    suspend fun removeContact(myPhone: String, otherPhone: String) = suspendCancellableCoroutine { cont ->
        users.document(myPhone).update("contacts", FieldValue.arrayRemove(otherPhone))
            .addOnSuccessListener { cont.resume(Unit) }
            .addOnFailureListener { cont.resume(Unit) }
    }

    suspend fun setContactName(myPhone: String, otherPhone: String, name: String) = suspendCancellableCoroutine { cont ->
        users.document(myPhone).update("contactNames.${otherPhone}", name)
            .addOnSuccessListener { cont.resume(Unit) }
            .addOnFailureListener { cont.resume(Unit) }
    }

    suspend fun getContactName(myPhone: String, otherPhone: String): String? = suspendCancellableCoroutine { cont ->
        users.document(myPhone).get()
            .addOnSuccessListener { snap ->
                val names = snap.get("contactNames") as? Map<*, *>
                cont.resume(names?.get(otherPhone) as? String)
            }
            .addOnFailureListener { cont.resume(null) }
    }

    suspend fun getMyContactPhones(phone: String): List<String> = suspendCancellableCoroutine { cont ->
        users.document(phone).get()
            .addOnSuccessListener { snap ->
                val list = snap.get("contacts") as? List<*> ?: emptyList<Any>()
                cont.resume(list.filterIsInstance<String>())
            }
            .addOnFailureListener { cont.resume(emptyList()) }
    }

    suspend fun setLastReadTimestamp(myPhone: String, otherPhone: String) = suspendCancellableCoroutine { cont ->
        users.document(myPhone).update(
            "lastRead.${otherPhone}", System.currentTimeMillis()
        ).addOnSuccessListener { cont.resume(Unit) }
            .addOnFailureListener { cont.resume(Unit) }
    }

    suspend fun getLastReadTimestamp(myPhone: String, otherPhone: String): Long = suspendCancellableCoroutine { cont ->
        users.document(myPhone).get()
            .addOnSuccessListener { snap ->
                val lastRead = snap.get("lastRead.${otherPhone}") as? Long ?: 0L
                cont.resume(lastRead)
            }
            .addOnFailureListener { cont.resume(0L) }
    }

    suspend fun getUnreadCount(myPhone: String, otherPhone: String, since: Long): Int = suspendCancellableCoroutine { cont ->
        if (since == 0L) { cont.resume(0); return@suspendCancellableCoroutine }
        messages
            .whereEqualTo("participants", participants(myPhone, otherPhone))
            .whereGreaterThan("timestamp", since)
            .whereEqualTo("senderPhone", otherPhone)
            .get()
            .addOnSuccessListener { cont.resume(it.size()) }
            .addOnFailureListener { cont.resume(0) }
    }

    private fun participants(a: String, b: String): List<String> =
        listOf(a, b).sorted()

    fun sendMessage(sender: String, receiver: String, text: String) {
        val data = mapOf(
            "senderPhone" to sender,
            "receiverPhone" to receiver,
            "participants" to participants(sender, receiver),
            "text" to text,
            "timestamp" to System.currentTimeMillis()
        )
        messages.add(data)
    }

    fun deleteMessage(id: String) {
        messages.document(id).delete()
    }

    suspend fun getConversation(me: String, them: String): List<CloudMessage> = suspendCancellableCoroutine { cont ->
        messages
            .whereEqualTo("participants", participants(me, them))
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .get()
            .addOnSuccessListener { snap ->
                val result = snap.documents.map { doc ->
                    val d = doc.data ?: return@map CloudMessage()
                    CloudMessage(
                        id = doc.id,
                        senderPhone = d["senderPhone"] as? String ?: "",
                        receiverPhone = d["receiverPhone"] as? String ?: "",
                        text = d["text"] as? String ?: "",
                        timestamp = d["timestamp"] as? Long ?: 0L
                    )
                }
                cont.resume(result)
            }
            .addOnFailureListener { cont.resume(emptyList()) }
    }

    fun listenConversation(me: String, them: String, onUpdate: (List<CloudMessage>) -> Unit): ListenerRegistration {
        return messages
            .whereEqualTo("participants", participants(me, them))
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, _ ->
                if (snap != null) {
                    val result = snap.documents.map { doc ->
                        val d = doc.data ?: return@map CloudMessage()
                        CloudMessage(
                            id = doc.id,
                            senderPhone = d["senderPhone"] as? String ?: "",
                            receiverPhone = d["receiverPhone"] as? String ?: "",
                            text = d["text"] as? String ?: "",
                            timestamp = d["timestamp"] as? Long ?: 0L
                        )
                    }
                    onUpdate(result)
                }
            }
    }

    suspend fun getLastMessage(me: String, them: String): CloudMessage? = suspendCancellableCoroutine { cont ->
        messages
            .whereEqualTo("participants", participants(me, them))
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .get()
            .addOnSuccessListener { snap ->
                val docs = snap.documents
                val doc = docs.lastOrNull()
                if (doc != null) {
                    val d = doc.data ?: run { cont.resume(null); return@addOnSuccessListener }
                    cont.resume(CloudMessage(
                        id = doc.id,
                        senderPhone = d["senderPhone"] as? String ?: "",
                        receiverPhone = d["receiverPhone"] as? String ?: "",
                        text = d["text"] as? String ?: "",
                        timestamp = d["timestamp"] as? Long ?: 0L
                    ))
                } else {
                    cont.resume(null)
                }
            }
            .addOnFailureListener { cont.resume(null) }
    }

    suspend fun getContacts(phone: String): List<CloudUser> = suspendCancellableCoroutine { cont ->
        messages
            .whereArrayContains("participants", phone)
            .get()
            .addOnSuccessListener { snap ->
                val contactedPhones = mutableSetOf<String>()
                for (doc in snap.documents) {
                    val d = doc.data ?: continue
                    val s = d["senderPhone"] as? String ?: continue
                    val r = d["receiverPhone"] as? String ?: continue
                    if (s == phone) contactedPhones.add(r)
                    if (r == phone) contactedPhones.add(s)
                }
                if (contactedPhones.isEmpty()) {
                    cont.resume(emptyList())
                } else {
                    var remaining = contactedPhones.size
                    val result = mutableListOf<CloudUser>()
                    for (p in contactedPhones) {
                        users.document(p).get()
                            .addOnSuccessListener { doc ->
                                val d = doc.data
                                if (d != null) {
                                    result.add(docToUser(d, p))
                                }
                                remaining--
                                if (remaining == 0) cont.resume(result)
                            }
                            .addOnFailureListener {
                                result.add(CloudUser(phone = p, name = p))
                                remaining--
                                if (remaining == 0) cont.resume(result)
                            }
                    }
                }
            }
            .addOnFailureListener { cont.resume(emptyList()) }
    }

    fun listenContacts(phone: String, onUpdate: (List<String>) -> Unit): ListenerRegistration {
        return messages
            .whereArrayContains("participants", phone)
            .addSnapshotListener { snap, _ ->
                if (snap != null) {
                    val phones = mutableSetOf<String>()
                    for (doc in snap.documents) {
                        val d = doc.data ?: continue
                        val s = d["senderPhone"] as? String ?: continue
                        val r = d["receiverPhone"] as? String ?: continue
                        if (s == phone) phones.add(r)
                        if (r == phone) phones.add(s)
                    }
                    onUpdate(phones.toList())
                }
            }
    }

    // ---- GROUPS ----

    suspend fun createGroup(name: String, createdBy: String, participants: List<String>, avatarUrl: String): String? = suspendCancellableCoroutine { cont ->
        val id = groups.document().id
        val allParticipants = (participants + createdBy).distinct()
        groups.document(id).set(mapOf(
            "name" to name,
            "avatarUrl" to avatarUrl,
            "createdBy" to createdBy,
            "createdAt" to System.currentTimeMillis(),
            "participants" to allParticipants,
            "lastMessageText" to "",
            "lastMessageTime" to 0L,
            "lastMessageSender" to ""
        )).addOnSuccessListener { cont.resume(id) }
            .addOnFailureListener { cont.resume(null) }
    }

    suspend fun getGroup(groupId: String): CloudGroup? = suspendCancellableCoroutine { cont ->
        groups.document(groupId).get()
            .addOnSuccessListener { snap ->
                val d = snap.data
                cont.resume(if (d != null) docToGroup(d, snap.id) else null)
            }
            .addOnFailureListener { cont.resume(null) }
    }

    suspend fun getMyGroups(phone: String): List<CloudGroup> = suspendCancellableCoroutine { cont ->
        groups.whereArrayContains("participants", phone)
            .get()
            .addOnSuccessListener { snap ->
                val result = snap.documents.mapNotNull { doc ->
                    val d = doc.data ?: return@mapNotNull null
                    docToGroup(d, doc.id)
                }.sortedByDescending { it.lastMessageTime }
                cont.resume(result)
            }
            .addOnFailureListener { cont.resume(emptyList()) }
    }

    fun sendGroupMessage(groupId: String, senderPhone: String, senderName: String, text: String) {
        val now = System.currentTimeMillis()
        groups.document(groupId).collection("messages").add(mapOf(
            "senderPhone" to senderPhone,
            "senderName" to senderName,
            "text" to text,
            "timestamp" to now
        ))
        groups.document(groupId).update(mapOf(
            "lastMessageText" to text,
            "lastMessageTime" to now,
            "lastMessageSender" to senderPhone
        ))
    }

    suspend fun getGroupMessages(groupId: String): List<CloudGroupMessage> = suspendCancellableCoroutine { cont ->
        groups.document(groupId).collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .get()
            .addOnSuccessListener { snap ->
                val result = snap.documents.map { doc ->
                    val d = doc.data ?: return@map CloudGroupMessage()
                    CloudGroupMessage(
                        id = doc.id, groupId = groupId,
                        senderPhone = d["senderPhone"] as? String ?: "",
                        senderName = d["senderName"] as? String ?: "",
                        text = d["text"] as? String ?: "",
                        timestamp = d["timestamp"] as? Long ?: 0L
                    )
                }
                cont.resume(result)
            }
            .addOnFailureListener { cont.resume(emptyList()) }
    }

    fun listenGroupMessages(groupId: String, onUpdate: (List<CloudGroupMessage>) -> Unit): ListenerRegistration {
        return groups.document(groupId).collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, _ ->
                if (snap != null) {
                    val result = snap.documents.map { doc ->
                        val d = doc.data ?: return@map CloudGroupMessage()
                        CloudGroupMessage(
                            id = doc.id, groupId = groupId,
                            senderPhone = d["senderPhone"] as? String ?: "",
                            senderName = d["senderName"] as? String ?: "",
                            text = d["text"] as? String ?: "",
                            timestamp = d["timestamp"] as? Long ?: 0L
                        )
                    }
                    onUpdate(result)
                }
            }
    }

    fun listenGroups(phone: String, onUpdate: () -> Unit): ListenerRegistration {
        return groups.whereArrayContains("participants", phone)
            .addSnapshotListener { _, _ -> onUpdate() }
    }

    private fun docToGroup(d: Map<String, Any>, id: String): CloudGroup {
        return CloudGroup(
            id = id,
            name = d["name"] as? String ?: "",
            avatarUrl = d["avatarUrl"] as? String ?: "",
            createdBy = d["createdBy"] as? String ?: "",
            createdAt = d["createdAt"] as? Long ?: 0L,
            participants = (d["participants"] as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
            lastMessageText = d["lastMessageText"] as? String ?: "",
            lastMessageTime = d["lastMessageTime"] as? Long ?: 0L,
            lastMessageSender = d["lastMessageSender"] as? String ?: ""
        )
    }

    private fun docToUser(d: Map<String, Any>, phone: String): CloudUser {
        return CloudUser(
            phone = d["phone"] as? String ?: phone,
            name = d["name"] as? String ?: "",
            username = d["username"] as? String ?: "",
            bio = d["bio"] as? String ?: "",
            avatarUrl = d["avatarUrl"] as? String ?: "",
            lastSeen = d["lastSeen"] as? Long ?: 0L
        )
    }
}
