/*
 * Zalith Launcher 2 — Aerix Launcher plus (reference-matched shell)
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.movtery.zalithlauncher.ui.aerix

import com.movtery.zalithlauncher.game.version.installed.Version
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Tiny read-only data adapters that feed the Aerix shell with real launcher state.
 * Everything degrades gracefully when an instance is missing.
 */
object AerixData {

    fun versionName(version: Version?): String = version?.getVersionName() ?: "Aerix Launcher plus"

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
            "${info.minecraftVersion}-vanilla"
        } else {
            "${info.minecraftVersion}-${loader.loader.name.lowercase(Locale.ROOT)}-${loader.version}"
        }
    }

    fun playtime(version: Version?): String = "—"

    fun lastPlayed(version: Version?): String = try {
        val folder = version?.getVersionPath() ?: return "Never"
        formatDate(folder.lastModified())
    } catch (throwable: Throwable) {
        "Never"
    }

    fun formatDate(millis: Long): String {
        if (millis <= 0L) return "Never"
        return SimpleDateFormat("yyyy/M/d", Locale.ROOT).format(Date(millis))
    }

    fun formatSize(bytes: Long): String {
        if (bytes <= 0L) return "0 B"
        val units = listOf("B", "KB", "MB", "GB")
        var value = bytes.toDouble()
        var unit = 0
        while (value >= 1024.0 && unit < units.lastIndex) {
            value /= 1024.0
            unit++
        }
        return if (unit == 0) "${value.toInt()} ${units[unit]}"
        else String.format(Locale.ROOT, "%.1f %s", value, units[unit])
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

    /** Installed addon archives (jar / zip), newest first. */
    fun addons(dir: File?, extension: String): List<File> {
        val files = dir?.listFiles() ?: return emptyList()
        return files
            .filter { it.isFile && it.name.endsWith(extension, ignoreCase = true) }
            .sortedByDescending { it.lastModified() }
    }

    fun addonName(file: File): String = file.name
        .removeSuffix(".jar")
        .removeSuffix(".JAR")
        .removeSuffix(".zip")
        .removeSuffix(".ZIP")

    /** World folders inside the saves directory. */
    fun worlds(version: Version?): List<File> {
        val dir = savesDir(version) ?: return emptyList()
        return dir.listFiles()
            ?.filter { it.isDirectory }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
    }

    fun screenshots(version: Version?): List<File> {
        val dir = screenshotsDir(version) ?: return emptyList()
        return dir.listFiles()
            ?.filter {
                it.isFile && (it.name.endsWith(".png", true) || it.name.endsWith(".jpg", true))
            }
            ?.sortedByDescending { it.lastModified() }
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
}
