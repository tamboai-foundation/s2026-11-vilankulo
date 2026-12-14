package ai.tambo.foundation.ngoma.bridge

import ai.tambo.foundation.ngoma.models.UserModel
import ai.tambo.tmodeler.scheduler.TGate
import ai.tambo.tmodeler.ms.ext.*
import ai.tambo.tmodeler.field.operation.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.security.SecureRandom
import java.security.MessageDigest
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class AccountBridgeTm : AccountBridge {

    private val state = MutableStateFlow<User?>(null)
    override val user: StateFlow<User?> = state

    private val all = MutableStateFlow<List<User>>(emptyList())
    override val users: StateFlow<List<User>> = all

    private fun UserModel.toUser(): User = User(
        id = _id_.toInt(),
        name = name_,
        bio = bio_,
        joinedAt = joinedAt_.toLongOrNull() ?: 0L
    )

    private fun hashPassword(
        password: String,
        salt: ByteArray
    ): ByteArray {
        val spec = PBEKeySpec(
            password.toCharArray(),
            salt,
            600000,
            256
        )
        return try {
            SecretKeyFactory
                .getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun encodePassword(password: String): String {
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)

        val encoder = Base64.getEncoder()
        val hash = hashPassword(password, salt)

        return encoder.encodeToString(salt) + ":" +
            encoder.encodeToString(hash)
    }

    private fun verifyPassword(
        password: String,
        stored: String
    ): Boolean {
        return runCatching {
            val parts = stored.split(":")
            val decoder = Base64.getDecoder()
            val salt = decoder.decode(parts[0])
            val expected = decoder.decode(parts[1])

            MessageDigest.isEqual(
                expected,
                hashPassword(password, salt)
            )
        }.getOrDefault(false)
    }

    private fun refreshUsers() {
        TGate.data {
            all.value = UserModel.tms.all()
                .map { it.toUser() }
        }
    }

    override suspend fun restoreSession(): User? {
        refreshUsers()
        return state.value
    }

    override suspend fun register(
        name: String,
        identifier: String,
        password: String
    ): User {

        require(name.isNotBlank()) {
            "Le nom est obligatoire."
        }

        require(identifier.isNotBlank()) {
            "L'identifiant est obligatoire."
        }

        require(password.length >= 8) {
            "Le mot de passe doit contenir au moins 8 caractÃ¨res."
        }

        val normalized = identifier.trim().lowercase()
        val encoded = encodePassword(password)

        val result = TGate.dataResult<User?>(null) {
            val existing = UserModel.tms.all()
                .any { it.identifier_ == normalized }

            require(!existing) {
                "Cet identifiant existe dÃ©jÃ ."
            }

            val model = UserModel().apply {
                name_ = name.trim()
                identifier_ = normalized
                passwordHash_ = encoded
                bio_ = ""
                joinedAt_ = System.currentTimeMillis().toString()
            }

            model.save()
            model.toUser()
        } ?: error("Impossible de crÃ©er le compte.")

        state.value = result
        refreshUsers()

        return result
    }

    override suspend fun login(
        identifier: String,
        password: String
    ): User {

        val normalized = identifier.trim().lowercase()

        val result = TGate.dataResult<User?>(null) {
            val model = UserModel.tms.all()
                .firstOrNull { it.identifier_ == normalized }

            if (model != null &&
                verifyPassword(password, model.passwordHash_)
            ) {
                model.toUser()
            } else {
                null
            }
        } ?: error("Identifiant ou mot de passe incorrect.")

        state.value = result
        refreshUsers()

        return result
    }

    override suspend fun logout() {
        state.value = null
    }

    override fun updateProfile(name: String, bio: String) {
        val current = state.value ?: return

        TGate.data {
            val model = UserModel.tms.all()
                .firstOrNull {
                    it._id_.toInt() == current.id
                } ?: return@data

            model.name_ = name.trim().ifBlank { model.name_ }
            model.bio_ = bio.trim()
            model.update()

            state.value = model.toUser()
            all.value = UserModel.tms.all()
                .map { it.toUser() }
        }
    }

    override suspend fun deleteAccount() {
        val current = state.value ?: return

        val deleted = TGate.dataResult(false) {
            val model = UserModel.tms.all()
                .firstOrNull {
                    it._id_.toInt() == current.id
                }

            if (model != null) {
                model.delete()
                true
            } else {
                false
            }
        }

        check(deleted) {
            "Impossible de supprimer le compte."
        }

        state.value = null
        refreshUsers()
    }
}
