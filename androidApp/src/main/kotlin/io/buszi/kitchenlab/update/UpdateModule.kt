package io.buszi.kitchenlab.update

import io.buszi.kitchenlab.BuildConfig
import io.buszi.kitchenlab.core.model.app.AppInfo
import io.buszi.kitchenlab.core.model.update.AppUpdater
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.bind
import org.koin.dsl.module

val updateModule = module {
    single {
        val context = androidContext()
        GitHubAppUpdater(
            client = GitHubReleaseClient(),
            downloader = ApkDownloader(context),
            timeCalculator = get(),
            currentVersionCode = context.packageManager.getPackageInfo(context.packageName, 0).longVersionCode,
            // Only releases can be installed over the app, since the others have another signature or id.
            isEnabled = BuildConfig.BUILD_TYPE == "release",
        )
    } bind AppUpdater::class
    single { AppInfo(BuildConfig.VERSION_NAME) }
}
