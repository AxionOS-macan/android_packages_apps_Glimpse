/*
 * SPDX-FileCopyrightText: 2025 The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.glimpse.ext

import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.bumptech.glide.signature.ObjectKey
import org.lineageos.glimpse.models.Media
import org.lineageos.glimpse.models.Thumbnail

fun ImageView.load(
    model: Any?,
    options: RequestOptions = RequestOptions(),
) = Glide.with(this)
    .load(model)
    .apply(options)
    .into(this)

/**
 * Load a [Media], keyed by its MediaStore generation so a file rewritten in place (e.g. a
 * camera replacing its quick JPEG with the processed one) isn't served from Glide's cache.
 */
fun ImageView.loadMedia(
    media: Media,
    options: RequestOptions = RequestOptions(),
) = load(media.uri, options.signature(ObjectKey(media.generationModified)))

fun ImageView.loadThumbnail(
    thumbnail: Thumbnail?,
    options: RequestOptions = RequestOptions(),
) = load(thumbnail?.bitmap ?: thumbnail?.uri, options)
