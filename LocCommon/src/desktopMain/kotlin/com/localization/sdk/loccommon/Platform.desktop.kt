package com.localization.sdk.loccommon

public class JVMPlatform : Platform {
    override val name: String = "Java ${System.getProperty("java.version")}"
}

public actual fun getPlatform(): Platform = JVMPlatform()
