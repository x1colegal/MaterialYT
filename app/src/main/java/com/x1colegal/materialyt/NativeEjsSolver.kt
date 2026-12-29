package com.x1colegal.materialyt

internal object NativeEjsSolver {
    init {
        System.loadLibrary("ytdlp_ejs_jni")
    }

    external fun solve(inputJson: String): String
}
