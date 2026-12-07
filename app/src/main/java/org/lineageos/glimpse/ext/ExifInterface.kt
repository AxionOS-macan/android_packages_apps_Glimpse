/*
 * SPDX-FileCopyrightText: 2023 The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.glimpse.ext

import android.os.Build
import android.util.Size
import androidx.exifinterface.media.ExifInterface

private const val DEFAULT_VALUE_INT = -1
private const val DEFAULT_VALUE_DOUBLE = -1.0

fun ExifInterface.getAttributeInt(tag: String) =
    getAttributeInt(tag, DEFAULT_VALUE_INT).takeIf {
        it != DEFAULT_VALUE_INT
    }

fun ExifInterface.getAttributeDouble(tag: String): Double? =
    getAttributeDouble(tag, DEFAULT_VALUE_DOUBLE).takeIf {
        it != DEFAULT_VALUE_DOUBLE
    }

val ExifInterface.artist
    get() = getAttribute(ExifInterface.TAG_ARTIST)

val ExifInterface.apertureValue
    get() = getAttributeDouble(ExifInterface.TAG_APERTURE_VALUE)

val ExifInterface.copyright
    get() = getAttribute(ExifInterface.TAG_COPYRIGHT)

val ExifInterface.exposureTime
    get() = getAttributeDouble(ExifInterface.TAG_EXPOSURE_TIME)

val ExifInterface.isoSpeed
    get() = getAttributeInt(ExifInterface.TAG_ISO_SPEED)

val ExifInterface.focalLength
    get() = getAttributeDouble(ExifInterface.TAG_FOCAL_LENGTH)

val ExifInterface.make
    get() = getAttribute(ExifInterface.TAG_MAKE)

val ExifInterface.model
    get() = getAttribute(ExifInterface.TAG_MODEL)

/**
 * The marketing name of this device, from ro.product.brand_device_name, or null if unset.
 */
private val deviceMarketingName: String? by lazy {
    runCatching {
        Class.forName("android.os.SystemProperties")
            .getMethod("get", String::class.java)
            .invoke(null, "ro.product.brand_device_name") as String
    }.getOrNull()?.trim()?.takeIf { it.isNotEmpty() }
}

/**
 * The name of the camera that took the media: the make followed by the model, with the model
 * of media taken on this device replaced by its marketing name, and the make left out if the
 * model already starts with it.
 */
val ExifInterface.cameraName: String?
    get() {
        val make = make?.trim()?.takeIf { it.isNotEmpty() }
        val model = model?.trim()?.takeIf { it.isNotEmpty() }?.let {
            deviceMarketingName?.takeIf { _ -> it.equals(Build.MODEL, ignoreCase = true) } ?: it
        }

        return listOfNotNull(
            make?.takeUnless { model?.startsWith(it, ignoreCase = true) == true },
            model,
        ).joinToString(" ").takeIf { it.isNotEmpty() }
    }

val ExifInterface.pixelXDimension
    get() = getAttributeInt(ExifInterface.TAG_PIXEL_X_DIMENSION)

val ExifInterface.pixelYDimension
    get() = getAttributeInt(ExifInterface.TAG_PIXEL_Y_DIMENSION)

val ExifInterface.size
    get() = pixelXDimension?.let { x -> pixelYDimension?.let { y -> Size(x, y) } }

val ExifInterface.software
    get() = getAttribute(ExifInterface.TAG_SOFTWARE)

var ExifInterface.userComment
    get() = getAttribute(ExifInterface.TAG_USER_COMMENT)
    set(value) {
        setAttribute(ExifInterface.TAG_USER_COMMENT, value)
    }

val ExifInterface.isSupportedFormatForSavingAttributes: Boolean
    get() {
        val mimeType = ExifInterface::class.java.getDeclaredField("mMimeType").apply {
            isAccessible = true
        }.get(this) as Int

        val isSupportedFormatForSavingAttributes = ExifInterface::class.java.getDeclaredMethod(
            "isSupportedFormatForSavingAttributes", Int::class.java
        ).apply {
            isAccessible = true
        }

        return isSupportedFormatForSavingAttributes.invoke(null, mimeType) as Boolean
    }
