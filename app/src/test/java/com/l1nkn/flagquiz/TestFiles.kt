package com.l1nkn.flagquiz

import java.io.File

fun assetFile(path: String): File {
    val relative = listOf(path, "app/$path")
    val userDir = System.getProperty("user.dir") ?: error("user.dir is not set")
    var dir: File? = File(userDir).absoluteFile
    repeat(6) {
        val current = dir ?: return@repeat
        for (candidate in relative) {
            val file = File(current, candidate)
            if (file.isFile) return file
        }
        dir = current.parentFile
    }
    error("Could not find $path from ${System.getProperty("user.dir")}")
}
