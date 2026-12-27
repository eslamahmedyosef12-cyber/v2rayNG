package com.v2ray.ang.ui.goo

import android.app.Application

/**
 * Bare application for the JVM render test.
 *
 * The real [com.v2ray.ang.AngApplication] initialises MMKV in onCreate, which calls
 * System.loadLibrary("mmkv") and dies with UnsatisfiedLinkError on the JVM (no Android .so
 * on java.library.path). The GOO screen does not touch MMKV or AppConfig, so a bare
 * Application is enough to render it.
 */
class GooTestApplication : Application()
