package com.test.nbackgame

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Environment
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.media.MediaScannerConnection

object PocketDatabase {
    private lateinit var sharedPreferences: SharedPreferences
    private const val STATS_KEY_SUFFIX = "_stats_list"
    private const val USERS_LIST_KEY = "registered_users_list"
    private const val LAST_USER_KEY = "last_logged_in_user"

    fun init(context: Context) {
        sharedPreferences = context.getSharedPreferences("NBackDatabase", Context.MODE_PRIVATE)
    }

    fun isUserExists(name: String): Boolean = sharedPreferences.contains(name.trim().lowercase())

    fun saveUser(name: String, pass: String): Boolean {
        val cleanName = name.trim()
        if (cleanName.isEmpty() || isUserExists(cleanName)) return false

        val currentUsers = getAllUsers().toMutableList()
        if (currentUsers.none { it.equals(cleanName, ignoreCase = true) }) {
            currentUsers.add(cleanName)
        }

        sharedPreferences.edit()
            .putString(cleanName.lowercase(), pass)
            .putString(USERS_LIST_KEY, currentUsers.joinToString("##"))
            .apply()
        return true
    }

    fun checkPassword(name: String, pass: String): Boolean =
        sharedPreferences.getString(name.trim().lowercase(), null) == pass

    fun saveUserMeta(name: String, age: String, gender: String) {
        val cleanName = name.trim().lowercase()
        sharedPreferences.edit()
            .putString("${cleanName}_age", age.trim())
            .putString("${cleanName}_gender", gender)
            .apply()
    }

    fun getUserAge(name: String): String =
        sharedPreferences.getString("${name.trim().lowercase()}_age", "") ?: ""

    fun getUserGender(name: String): String =
        sharedPreferences.getString("${name.trim().lowercase()}_gender", "М") ?: "М"

    fun getAllUsers(): List<String> {
        val saved = sharedPreferences.getString(USERS_LIST_KEY, "") ?: ""
        if (saved.isEmpty()) return emptyList()
        return saved.split("##").filter { it.isNotBlank() }
    }
    fun deleteUser(name: String) {
        val cleanName = name.trim()
        val lower = cleanName.lowercase()
        val updatedUsers = getAllUsers().filterNot { it.equals(cleanName, ignoreCase = true) }

        val editor = sharedPreferences.edit()
            .remove(lower)
            .remove("${lower}_age")
            .remove("${lower}_gender")
            .remove("${lower}$STATS_KEY_SUFFIX")
            .putString(USERS_LIST_KEY, updatedUsers.joinToString("##"))

        if (getLastUser()?.equals(cleanName, ignoreCase = true) == true) {
            editor.remove(LAST_USER_KEY)
        }
        editor.apply()
    }

    fun setLastUser(name: String) {
        sharedPreferences.edit().putString(LAST_USER_KEY, name.trim()).apply()
    }

    fun getLastUser(): String? {
        val saved = sharedPreferences.getString(LAST_USER_KEY, null)
        return if (saved.isNullOrBlank()) null else saved
    }

    fun saveStat(username: String, result: BaseTestResult) {
        val dt = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date())
        val newRecord = "$dt | ${result.testTag} ${result.toReportString()}"

        val key = "${username.trim().lowercase()}$STATS_KEY_SUFFIX"
        val old = sharedPreferences.getString(key, "") ?: ""

        sharedPreferences.edit().putString(key, if (old.isEmpty()) newRecord else "$newRecord##$old").apply()
    }

    fun saveStat(username: String, testTag: String, statData: String) {
        val dt = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date())
        val newRecord = "$dt | $testTag $statData"

        val key = "${username.trim().lowercase()}$STATS_KEY_SUFFIX"
        val old = sharedPreferences.getString(key, "") ?: ""

        sharedPreferences.edit().putString(key, if (old.isEmpty()) newRecord else "$newRecord##$old").apply()
    }

    fun getStats(username: String): List<String> {
        val key = "${username.trim().lowercase()}$STATS_KEY_SUFFIX"
        val savedString = sharedPreferences.getString(key, "") ?: ""
        if (savedString.isEmpty()) return emptyList()
        return savedString.split("##")
    }

    fun exportStatsToCsv(context: Context, username: String) {
        val stats = getStats(username)
        if (stats.isEmpty()) {
            Toast.makeText(context, "Нет данных для выгрузки", Toast.LENGTH_SHORT).show()
            return
        }

        val dateStamp = SimpleDateFormat("yyyy-MM-dd_HH-mm", Locale.getDefault()).format(Date())
        val safeName = username.trim().replace(" ", "_")
        val fileName = "3DCog_${safeName}_$dateStamp.csv"

        val sb = StringBuilder()
        sb.append("\uFEFF")
        sb.append("Испытуемый;Дата и время;Тест;Уровень / Протокол;Показатели\n")

        for (record in stats) {
            val parts = record.split(" | ", limit = 2)
            val dateTime = parts.getOrElse(0) { "" }
            val body = parts.getOrElse(1) { record }

            val testName = when {
                body.contains("[NB]") || body.contains("[СН]") || body.contains("-ШАГ") -> "NB"
                body.contains("[CR-]") || (body.contains("Кэсселс:") && body.contains("Обратн")) -> "CR-"
                body.contains("[CR+]") || body.contains("[КР]") || body.contains("Кэсселс:") -> "CR+"
                body.contains("[PR]") || body.contains("[ВП]") || body.contains("Ош.связки:") -> "PR"
                else -> "Тест"
            }

            val cleanBody = body
                .replace("[NB] ", "")
                .replace("[СН] ", "")
                .replace("[CR+] ", "")
                .replace("[CR-] ", "")
                .replace("[КР] ", "")
                .replace("[PR] ", "")
                .replace("[ВП] ", "")

            val subParts = cleanBody.split(" ➔ ", limit = 2)
            val level = subParts.getOrElse(0) { "" }
            val metrics = subParts.getOrElse(1) { cleanBody }
                .split("|")
                .joinToString(";") { it.trim() }

            sb.append("$username;$dateTime;$testName;$level;$metrics\n")
        }

        val csvBytes = sb.toString().toByteArray(Charsets.UTF_8)
        var savedFile: File? = null
        var savedFolderLabel = "Download/Test3D"

        // 1. Сохраняем локально в Download/Test3D
        try {
            @Suppress("DEPRECATION")
            val publicDownload = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val targetDir = File(publicDownload, "Test3D").apply { mkdirs() }
            val outFile = File(targetDir, fileName)
            outFile.writeBytes(csvBytes)
            savedFile = outFile
        } catch (_: Exception) {
            // 2. Резерв: внешняя папка приложения Android/data/.../files/Test3D
            try {
                val appExternalDir = context.getExternalFilesDir("Test3D")?.apply { mkdirs() }
                if (appExternalDir != null) {
                    val outFile = File(appExternalDir, fileName)
                    outFile.writeBytes(csvBytes)
                    savedFile = outFile
                    savedFolderLabel = "Android/data/${context.packageName}/files/Test3D"
                }
            } catch (_: Exception) { }
        }
        if (savedFile != null) {
            MediaScannerConnection.scanFile(
                context,
                arrayOf(savedFile.absolutePath),
                arrayOf("text/csv"),
                null
            )
            Toast.makeText(context, "Сохранено в $savedFolderLabel:\n$fileName", Toast.LENGTH_LONG).show()
        }

        if (savedFile != null) {
            Toast.makeText(context, "Сохранено в $savedFolderLabel:\n$fileName", Toast.LENGTH_LONG).show()
        }

        // 3. Открываем системное окно "Поделиться" (Telegram, почта, мессенджеры)
        try {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val shareFile = File(exportDir, fileName).apply { writeBytes(csvBytes) }

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                shareFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_SUBJECT, "Результаты когнитивного тестирования: $username")
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            context.startActivity(Intent.createChooser(shareIntent, "Отправить или сохранить CSV-файл"))
        } catch (e: Exception) {
            Toast.makeText(context, "Окно отправки недоступно: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
