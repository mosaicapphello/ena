package io.mosaic.ai

import android.app.Application
import coil.Coil
import coil.ImageLoader
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class BreakoutAppHilt : Application() {

    override fun onCreate() {
        super.onCreate()
        initCoil()
    }

    private fun initCoil() {
        Coil.setImageLoader(
            ImageLoader.Builder(this)
                .components {
                    add(
                        ImageDecoderDecoder.Factory(
                            enforceMinimumFrameDelay = true,
                        )
                    )

                    add(
                        GifDecoder.Factory(
                            enforceMinimumFrameDelay = true
                        )
                    )

                }
                .build()
        )
    }
}