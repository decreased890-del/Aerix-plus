/*
 * Zalith Launcher 2 — Aerix Launcher plus (radial light shell)
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.movtery.zalithlauncher.ui.radial

import com.movtery.zalithlauncher.game.version.installed.Version
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Read-only adapters that feed the radial shell with real launcher state.
 * Everything degrades gracefully when an instance or folder is missing.
 */
object RadialData {

    fun versionName(version: Version?): String = version?.getVersionName() ?: "No instance yet"

    fun minecraftVersion(version: Version?): String =
        version?.getVersionInfo()?.minecraftVersion ?: "—"

    fun loaderLabel(version: Version?): String {
        val loader = version?.getVersionInfo()?.primaryLoader?.loader ?: return "Vanilla"
        return loader.name.lowercase(Locale.ROOT).replaceFirstChar { it.uppercase(Locale.ROOT) }
    }

    fun loaderVersion(version: Version?): String =
        version?.getVersionInfo()?.primaryLoader?.version ?: "—"

    fun summary(version: Version?): String = try {
        version?.takeIf { it.isValid() }?.getVersionSummary() ?: "Ready to play"
    } catch (throwable: Throwable) {
        "Ready to play"
    }

    fun loadedText(version: Version?): String {
        val info = version?.getVersionInfo() ?: return "—"
        val loader = info.primaryLoader
        return if (loader == null) {
            "${info.minecraftVersion} · vanilla"
        } else {
            "${info.minecraftVersion} · ${loader.loader.name.lowercase(Locale.ROOT)} ${loader.version}"
        }
    }

    fun lastPlayed(version: Version?): String = try {
        val folder = version?.getVersionPath() ?: return "Never"
        formatDate(folder.lastModified())
    } catch (throwable: Throwable) {
        "Never"
    }

    fun lastPlayedMillis(version: Version?): Long = try {
        version?.getVersionPath()?.lastModified() ?: 0L
    } catch (throwable: Throwable) {
        0L
    }

    fun formatDate(millis: Long): String {
        if (millis <= 0L) return "Never"
        return SimpleDateFormat("MMM d, yyyy", Locale.ROOT).format(Date(millis))
    }

    fun formatSize(bytes: Long): String {
        if (bytes <= 0L) return "0 B"
        val units = listOf("B", "KB", "MB", "GB", "TB")
        var value = bytes.toDouble()
        var unit = 0
        while (value >= 1024.0 && unit < units.lastIndex) {
            value /= 1024.0
            unit++
        }
        return if (unit == 0) "${value.toInt()} ${units[unit]}"
        else String.format(Locale.ROOT, "%.1f %s", value, units[unit])
    }

    /** Bounded recursive size so the UI thread never walks a huge tree. */
    fun dirSize(file: File?, limit: Int = 4000): Long {
        val root = file ?: return 0L
        return try {
            root.walkTopDown()
                .take(limit)
                .filter { it.isFile }
                .sumOf { it.length() }
        } catch (throwable: Throwable) {
            0L
        }
    }

    fun gameDir(version: Version?): File? = try {
        version?.getGameDir()
    } catch (throwable: Throwable) {
        null
    }

    fun modsDir(version: Version?): File? = gameDir(version)?.let { File(it, "mods") }

    fun resourcePacksDir(version: Version?): File? = gameDir(version)?.let { File(it, "resourcepacks") }

    fun shaderPacksDir(version: Version?): File? = gameDir(version)?.let { File(it, "shaderpacks") }

    fun savesDir(version: Version?): File? = gameDir(version)?.let { File(it, "saves") }

    fun screenshotsDir(version: Version?): File? = gameDir(version)?.let { File(it, "screenshots") }

    fun logsDir(version: Version?): File? = try {
        version?.getZalithVersionPath()?.let { File(it, "logs") }
    } catch (throwable: Throwable) {
        null
    }

    fun addons(dir: File?, extension: String, limit: Int = 60): List<File> {
        val files = dir?.listFiles() ?: return emptyList()
        return files
            .filter { it.isFile && it.name.endsWith(extension, ignoreCase = true) }
            .sortedByDescending { it.lastModified() }
            .take(limit)
    }

    fun addonName(file: File): String = file.name
        .removeSuffix(".jar")
        .removeSuffix(".JAR")
        .removeSuffix(".zip")
        .removeSuffix(".ZIP")
        .removeSuffix(".disabled")

    fun worlds(version: Version?): List<File> {
        val dir = savesDir(version) ?: return emptyList()
        return dir.listFiles()
            ?.filter { it.isDirectory }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
    }

    fun screenshots(version: Version?, limit: Int = 40): List<File> {
        val dir = screenshotsDir(version) ?: return emptyList()
        return dir.listFiles()
            ?.filter { it.isFile && (it.name.endsWith(".png", true) || it.name.endsWith(".jpg", true)) }
            ?.sortedByDescending { it.lastModified() }
            ?.take(limit)
            ?: emptyList()
    }

    fun storageEntries(version: Version?): List<File> {
        val dir = gameDir(version) ?: return emptyList()
        return dir.listFiles()
            ?.sortedWith(compareBy({ !it.isDirectory }, { it.name.lowercase(Locale.ROOT) }))
            ?: emptyList()
    }

    fun countAddons(version: Version?, extension: String, dir: (Version?) -> File?): Int =
        addons(dir(version), extension).size

    fun latestLog(version: Version?): File? = try {
        version?.getLatestLog()?.takeIf { it.isFile }
    } catch (throwable: Throwable) {
        null
    }

    fun tail(file: File?, lines: Int = 220): String {
        val target = file ?: return ""
        return try {
            val all = target.readLines()
            all.takeLast(lines).joinToString("\n")
        } catch (throwable: Throwable) {
            ""
        }
    }
}
