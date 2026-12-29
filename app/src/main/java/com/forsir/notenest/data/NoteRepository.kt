package com.forsir.notenest.data
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
class NoteRepository(private val dao:NoteDao){
 suspend fun register(name:String,email:String,password:CharArray):Result<UserEntity> = runCatching{
  val normalized=email.trim().lowercase()
  require(name.isNotBlank()){"Enter your name."}
  require(android.util.Patterns.EMAIL_ADDRESS.matcher(normalized).matches()){"Enter a valid email."}
  require(password.size>=8){"Password must contain at least 8 characters."}
  require(dao.findUser(normalized)==null){"An account with this email already exists."}
  val salt=ByteArray(16).also{SecureRandom().nextBytes(it)}
  val saltText=android.util.Base64.encodeToString(salt,android.util.Base64.NO_WRAP)
  val hash=hashPassword(password,salt)
  val id=dao.insertUser(UserEntity(email=normalized,passwordSalt=saltText,passwordHash=hash,displayName=name.trim()))
  dao.findUser(normalized)!!.copy(id=id)
 }
 suspend fun login(email:String,password:CharArray):Result<UserEntity> = runCatching{
  val user=dao.findUser(email.trim().lowercase())?:error("Email or password is incorrect.")
  val salt=android.util.Base64.decode(user.passwordSalt,android.util.Base64.NO_WRAP)
  val candidate=hashPassword(password,salt)
  require(MessageDigest.isEqual(candidate.toByteArray(),user.passwordHash.toByteArray())){"Email or password is incorrect."}
  user
 }
 private fun hashPassword(password:CharArray,salt:ByteArray):String{
  val spec=PBEKeySpec(password,salt,120_000,256)
  return try{android.util.Base64.encodeToString(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded,android.util.Base64.NO_WRAP)}finally{spec.clearPassword()}
 }
}